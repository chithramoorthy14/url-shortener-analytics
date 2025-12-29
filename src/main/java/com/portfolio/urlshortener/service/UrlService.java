package com.portfolio.urlshortener.service;

import com.portfolio.urlshortener.dto.UrlRequest;
import com.portfolio.urlshortener.dto.UrlResponse;
import com.portfolio.urlshortener.dto.UrlStatsResponse;
import com.portfolio.urlshortener.entity.ClickEvent;
import com.portfolio.urlshortener.entity.Url;
import com.portfolio.urlshortener.exception.InvalidUrlException;
import com.portfolio.urlshortener.exception.UrlNotFoundException;
import com.portfolio.urlshortener.repository.ClickEventRepository;
import com.portfolio.urlshortener.repository.UrlRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.validator.routines.UrlValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UrlService {

    private static final Logger log = LoggerFactory.getLogger(UrlService.class);

    private final UrlRepository urlRepository;
    private final ClickEventRepository clickEventRepository;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.short-code-length}")
    private int shortCodeLength;

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public UrlService(UrlRepository urlRepository, ClickEventRepository clickEventRepository) {
        this.urlRepository = urlRepository;
        this.clickEventRepository = clickEventRepository;
    }

    @Transactional
    public UrlResponse createShortUrl(UrlRequest request) {
        String originalUrl = normalizeUrl(request.getUrl());
        validateUrl(originalUrl);

        String shortCode;
        if (request.getCustomCode() != null && !request.getCustomCode().isBlank()) {
            shortCode = request.getCustomCode();
            if (urlRepository.existsByShortCode(shortCode)) {
                throw new InvalidUrlException("Custom short code already exists: " + shortCode);
            }
        } else {
            shortCode = generateUniqueShortCode();
        }

        LocalDateTime expiresAt = null;
        if (request.getExpirationDays() != null && request.getExpirationDays() > 0) {
            expiresAt = LocalDateTime.now().plusDays(request.getExpirationDays());
        }

        Url url = Url.builder()
                .originalUrl(originalUrl)
                .shortCode(shortCode)
                .expiresAt(expiresAt)
                .build();

        Url savedUrl = urlRepository.save(url);
        log.info("Created short URL: {} -> {}", shortCode, originalUrl);

        return mapToResponse(savedUrl);
    }

    @Cacheable(value = "urls", key = "#shortCode")
    public String getOriginalUrl(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode, true));

        if (!url.getIsActive()) {
            throw new UrlNotFoundException("URL has been deactivated");
        }

        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UrlNotFoundException("URL has expired");
        }

        return url.getOriginalUrl();
    }

    @Transactional
    public void recordClick(String shortCode, HttpServletRequest request) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode, true));

        ClickEvent clickEvent = ClickEvent.builder()
                .url(url)
                .ipAddress(getClientIp(request))
                .userAgent(request.getHeader("User-Agent"))
                .referer(request.getHeader("Referer"))
                .deviceType(parseDeviceType(request.getHeader("User-Agent")))
                .browser(parseBrowser(request.getHeader("User-Agent")))
                .os(parseOs(request.getHeader("User-Agent")))
                .build();

        clickEventRepository.save(clickEvent);
        urlRepository.incrementClickCount(shortCode);

        log.debug("Recorded click for short code: {}", shortCode);
    }

    public UrlResponse getUrlInfo(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode, true));
        return mapToResponse(url);
    }

    public UrlStatsResponse getUrlStats(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode, true));

        List<ClickEvent> recentClicks = clickEventRepository.findTop10ByUrlOrderByClickedAtDesc(url);

        Map<String, Long> clicksByCountry = toMap(clickEventRepository.countClicksByCountry(url));
        Map<String, Long> clicksByBrowser = toMap(clickEventRepository.countClicksByBrowser(url));
        Map<String, Long> clicksByDevice = toMap(clickEventRepository.countClicksByDevice(url));
        Map<String, Long> clicksByDate = toDateMap(clickEventRepository.countClicksByDate(url));

        List<UrlStatsResponse.ClickEventDto> recentClickDtos = recentClicks.stream()
                .map(click -> UrlStatsResponse.ClickEventDto.builder()
                        .clickedAt(click.getClickedAt())
                        .ipAddress(maskIp(click.getIpAddress()))
                        .country(click.getCountry())
                        .browser(click.getBrowser())
                        .deviceType(click.getDeviceType())
                        .build())
                .collect(Collectors.toList());

        return UrlStatsResponse.builder()
                .shortCode(shortCode)
                .originalUrl(url.getOriginalUrl())
                .totalClicks(url.getClickCount())
                .createdAt(url.getCreatedAt())
                .clicksByCountry(clicksByCountry)
                .clicksByBrowser(clicksByBrowser)
                .clicksByDevice(clicksByDevice)
                .clicksByDate(clicksByDate)
                .recentClicks(recentClickDtos)
                .build();
    }

    @Transactional
    @CacheEvict(value = "urls", key = "#shortCode")
    public void deactivateUrl(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode, true));
        url.setIsActive(false);
        urlRepository.save(url);
        log.info("Deactivated URL: {}", shortCode);
    }

    private String generateUniqueShortCode() {
        String shortCode;
        do {
            shortCode = generateShortCode();
        } while (urlRepository.existsByShortCode(shortCode));
        return shortCode;
    }

    private String generateShortCode() {
        StringBuilder sb = new StringBuilder(shortCodeLength);
        for (int i = 0; i < shortCodeLength; i++) {
            sb.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }

    private void validateUrl(String url) {
        UrlValidator validator = new UrlValidator(new String[]{"http", "https"});
        if (!validator.isValid(url)) {
            throw new InvalidUrlException("Invalid URL format: " + url);
        }
    }

    private String normalizeUrl(String url) {
        if (url != null && !url.startsWith("http://") && !url.startsWith("https://")) {
            return "https://" + url;
        }
        return url;
    }

    private UrlResponse mapToResponse(Url url) {
        return UrlResponse.builder()
                .shortCode(url.getShortCode())
                .shortUrl(baseUrl + "/" + url.getShortCode())
                .originalUrl(url.getOriginalUrl())
                .createdAt(url.getCreatedAt())
                .expiresAt(url.getExpiresAt())
                .clickCount(url.getClickCount())
                .build();
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String parseDeviceType(String userAgent) {
        if (userAgent == null) return "Unknown";
        userAgent = userAgent.toLowerCase();
        if (userAgent.contains("mobile") || userAgent.contains("android") || userAgent.contains("iphone")) {
            return "Mobile";
        } else if (userAgent.contains("tablet") || userAgent.contains("ipad")) {
            return "Tablet";
        }
        return "Desktop";
    }

    private String parseBrowser(String userAgent) {
        if (userAgent == null) return "Unknown";
        if (userAgent.contains("Chrome") && !userAgent.contains("Edg")) return "Chrome";
        if (userAgent.contains("Firefox")) return "Firefox";
        if (userAgent.contains("Safari") && !userAgent.contains("Chrome")) return "Safari";
        if (userAgent.contains("Edg")) return "Edge";
        if (userAgent.contains("Opera") || userAgent.contains("OPR")) return "Opera";
        return "Other";
    }

    private String parseOs(String userAgent) {
        if (userAgent == null) return "Unknown";
        if (userAgent.contains("Windows")) return "Windows";
        if (userAgent.contains("Mac OS")) return "macOS";
        if (userAgent.contains("Linux") && !userAgent.contains("Android")) return "Linux";
        if (userAgent.contains("Android")) return "Android";
        if (userAgent.contains("iPhone") || userAgent.contains("iPad")) return "iOS";
        return "Other";
    }

    private Map<String, Long> toMap(List<Object[]> results) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Object[] row : results) {
            String key = row[0] != null ? row[0].toString() : "Unknown";
            Long value = ((Number) row[1]).longValue();
            map.put(key, value);
        }
        return map;
    }

    private Map<String, Long> toDateMap(List<Object[]> results) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Object[] row : results) {
            String key = row[0] != null ? row[0].toString() : "Unknown";
            Long value = ((Number) row[1]).longValue();
            map.put(key, value);
        }
        return map;
    }

    private String maskIp(String ip) {
        if (ip == null) return null;
        int lastDot = ip.lastIndexOf('.');
        if (lastDot > 0) {
            return ip.substring(0, lastDot) + ".xxx";
        }
        return ip;
    }
}
