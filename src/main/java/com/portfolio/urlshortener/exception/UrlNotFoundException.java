package com.portfolio.urlshortener.exception;

public class UrlNotFoundException extends RuntimeException {

    public UrlNotFoundException(String message) {
        super(message);
    }

    public UrlNotFoundException(String shortCode, boolean isShortCode) {
        super("URL not found with short code: " + shortCode);
    }
}
