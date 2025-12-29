package com.portfolio.urlshortener.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HomeController {

    @Value("${app.base-url}")
    private String baseUrl;

    @GetMapping("/")
    public Map<String, Object> home() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("application", "URL Shortener with Analytics");
        response.put("version", "1.0.0");
        response.put("status", "running");

        Map<String, String> endpoints = new LinkedHashMap<>();
        endpoints.put("createShortUrl", "POST /api/urls");
        endpoints.put("redirect", "GET /{shortCode}");
        endpoints.put("getUrlInfo", "GET /api/urls/{shortCode}");
        endpoints.put("getUrlStats", "GET /api/urls/{shortCode}/stats");
        endpoints.put("deactivateUrl", "DELETE /api/urls/{shortCode}");
        response.put("endpoints", endpoints);

        Map<String, String> links = new LinkedHashMap<>();
        links.put("swagger", baseUrl + "/swagger-ui/index.html");
        links.put("apiDocs", baseUrl + "/api-docs");
        links.put("h2Console", baseUrl + "/h2-console/");
        response.put("links", links);

        return response;
    }
}
