package com.portfolio.urlshortener;

import com.portfolio.urlshortener.dto.UrlRequest;
import com.portfolio.urlshortener.dto.UrlResponse;
import com.portfolio.urlshortener.service.UrlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UrlShortenerApplicationTests {

    @Autowired
    private UrlService urlService;

    @Test
    void contextLoads() {
    }

    @Test
    void shouldCreateShortUrl() {
        UrlRequest request = new UrlRequest();
        request.setUrl("https://www.google.com");

        UrlResponse response = urlService.createShortUrl(request);

        assertNotNull(response);
        assertNotNull(response.getShortCode());
        assertEquals(7, response.getShortCode().length());
        assertEquals("https://www.google.com", response.getOriginalUrl());
    }

    @Test
    void shouldCreateShortUrlWithCustomCode() {
        UrlRequest request = new UrlRequest();
        request.setUrl("https://www.github.com");
        request.setCustomCode("github");

        UrlResponse response = urlService.createShortUrl(request);

        assertNotNull(response);
        assertEquals("github", response.getShortCode());
    }

    @Test
    void shouldRetrieveOriginalUrl() {
        UrlRequest request = new UrlRequest();
        request.setUrl("https://www.example.com");
        request.setCustomCode("example");

        urlService.createShortUrl(request);
        String originalUrl = urlService.getOriginalUrl("example");

        assertEquals("https://www.example.com", originalUrl);
    }

    @Test
    void shouldGetUrlStats() {
        UrlRequest request = new UrlRequest();
        request.setUrl("https://www.test.com");
        request.setCustomCode("teststats");

        urlService.createShortUrl(request);
        var stats = urlService.getUrlStats("teststats");

        assertNotNull(stats);
        assertEquals("teststats", stats.getShortCode());
        assertEquals(0L, stats.getTotalClicks());
    }
}
