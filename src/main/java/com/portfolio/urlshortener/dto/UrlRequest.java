package com.portfolio.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Objects;

public class UrlRequest {

    @NotBlank(message = "URL is required")
    private String url;

    private String customCode;

    private Integer expirationDays;

    public UrlRequest() {
    }

    public UrlRequest(String url, String customCode, Integer expirationDays) {
        this.url = url;
        this.customCode = customCode;
        this.expirationDays = expirationDays;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getCustomCode() {
        return customCode;
    }

    public void setCustomCode(String customCode) {
        this.customCode = customCode;
    }

    public Integer getExpirationDays() {
        return expirationDays;
    }

    public void setExpirationDays(Integer expirationDays) {
        this.expirationDays = expirationDays;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UrlRequest that = (UrlRequest) o;
        return Objects.equals(url, that.url) &&
                Objects.equals(customCode, that.customCode) &&
                Objects.equals(expirationDays, that.expirationDays);
    }

    @Override
    public int hashCode() {
        return Objects.hash(url, customCode, expirationDays);
    }

    @Override
    public String toString() {
        return "UrlRequest{" +
                "url='" + url + '\'' +
                ", customCode='" + customCode + '\'' +
                ", expirationDays=" + expirationDays +
                '}';
    }
}
