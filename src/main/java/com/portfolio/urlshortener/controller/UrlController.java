package com.portfolio.urlshortener.controller;

import com.portfolio.urlshortener.dto.UrlRequest;
import com.portfolio.urlshortener.dto.UrlResponse;
import com.portfolio.urlshortener.dto.UrlStatsResponse;
import com.portfolio.urlshortener.service.UrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@Tag(name = "URL Shortener", description = "API for shortening URLs and tracking analytics")
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping("/api/urls")
    @Operation(summary = "Create a short URL", description = "Creates a shortened URL from a long URL")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Short URL created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid URL provided")
    })
    public ResponseEntity<UrlResponse> createShortUrl(
            @Valid @RequestBody UrlRequest request) {
        UrlResponse response = urlService.createShortUrl(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{shortCode}")
    @Operation(summary = "Redirect to original URL", description = "Redirects to the original URL and tracks the click")
    @ApiResponses({
            @ApiResponse(responseCode = "302", description = "Redirect to original URL"),
            @ApiResponse(responseCode = "404", description = "Short URL not found")
    })
    public ResponseEntity<Void> redirect(
            @Parameter(description = "The short code") @PathVariable String shortCode,
            HttpServletRequest request) {
        String originalUrl = urlService.getOriginalUrl(shortCode);
        urlService.recordClick(shortCode, request);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }

    @GetMapping("/api/urls/{shortCode}")
    @Operation(summary = "Get URL info", description = "Returns information about a shortened URL")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "URL info retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Short URL not found")
    })
    public ResponseEntity<UrlResponse> getUrlInfo(
            @Parameter(description = "The short code") @PathVariable String shortCode) {
        UrlResponse response = urlService.getUrlInfo(shortCode);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/urls/{shortCode}/stats")
    @Operation(summary = "Get URL statistics", description = "Returns click analytics for a shortened URL")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Short URL not found")
    })
    public ResponseEntity<UrlStatsResponse> getUrlStats(
            @Parameter(description = "The short code") @PathVariable String shortCode) {
        UrlStatsResponse stats = urlService.getUrlStats(shortCode);
        return ResponseEntity.ok(stats);
    }

    @DeleteMapping("/api/urls/{shortCode}")
    @Operation(summary = "Deactivate URL", description = "Deactivates a shortened URL")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "URL deactivated successfully"),
            @ApiResponse(responseCode = "404", description = "Short URL not found")
    })
    public ResponseEntity<Void> deactivateUrl(
            @Parameter(description = "The short code") @PathVariable String shortCode) {
        urlService.deactivateUrl(shortCode);
        return ResponseEntity.noContent().build();
    }
}
