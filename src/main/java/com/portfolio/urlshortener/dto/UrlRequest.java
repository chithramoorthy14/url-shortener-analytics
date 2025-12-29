package com.portfolio.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;

public class UrlRequest {

    @NotBlank(message = "URL is required")
    private String url;

    private String customCode;

    private Integer expirationDays;

    public UrlRequest() {}

    public UrlRequest(String url, String customCode, Integer expirationDays) {
        this.url = url;
        this.customCode = customCode;
        this.expirationDays = expirationDays;
    }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getCustomCode() { return customCode; }
    public void setCustomCode(String customCode) { this.customCode = customCode; }

    public Integer getExpirationDays() { return expirationDays; }
    public void setExpirationDays(Integer expirationDays) { this.expirationDays = expirationDays; }
}
