package com.portfolio.urlshortener.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class UrlStatsResponse {

    private String shortCode;
    private String originalUrl;
    private Long totalClicks;
    private LocalDateTime createdAt;

    private Map<String, Long> clicksByCountry;
    private Map<String, Long> clicksByBrowser;
    private Map<String, Long> clicksByDevice;
    private Map<String, Long> clicksByDate;

    private List<ClickEventDto> recentClicks;

    public UrlStatsResponse() {
    }

    public UrlStatsResponse(String shortCode, String originalUrl, Long totalClicks,
                            LocalDateTime createdAt, Map<String, Long> clicksByCountry,
                            Map<String, Long> clicksByBrowser, Map<String, Long> clicksByDevice,
                            Map<String, Long> clicksByDate, List<ClickEventDto> recentClicks) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.totalClicks = totalClicks;
        this.createdAt = createdAt;
        this.clicksByCountry = clicksByCountry;
        this.clicksByBrowser = clicksByBrowser;
        this.clicksByDevice = clicksByDevice;
        this.clicksByDate = clicksByDate;
        this.recentClicks = recentClicks;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public Long getTotalClicks() {
        return totalClicks;
    }

    public void setTotalClicks(Long totalClicks) {
        this.totalClicks = totalClicks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Map<String, Long> getClicksByCountry() {
        return clicksByCountry;
    }

    public void setClicksByCountry(Map<String, Long> clicksByCountry) {
        this.clicksByCountry = clicksByCountry;
    }

    public Map<String, Long> getClicksByBrowser() {
        return clicksByBrowser;
    }

    public void setClicksByBrowser(Map<String, Long> clicksByBrowser) {
        this.clicksByBrowser = clicksByBrowser;
    }

    public Map<String, Long> getClicksByDevice() {
        return clicksByDevice;
    }

    public void setClicksByDevice(Map<String, Long> clicksByDevice) {
        this.clicksByDevice = clicksByDevice;
    }

    public Map<String, Long> getClicksByDate() {
        return clicksByDate;
    }

    public void setClicksByDate(Map<String, Long> clicksByDate) {
        this.clicksByDate = clicksByDate;
    }

    public List<ClickEventDto> getRecentClicks() {
        return recentClicks;
    }

    public void setRecentClicks(List<ClickEventDto> recentClicks) {
        this.recentClicks = recentClicks;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UrlStatsResponse that = (UrlStatsResponse) o;
        return Objects.equals(shortCode, that.shortCode) &&
                Objects.equals(originalUrl, that.originalUrl) &&
                Objects.equals(totalClicks, that.totalClicks) &&
                Objects.equals(createdAt, that.createdAt) &&
                Objects.equals(clicksByCountry, that.clicksByCountry) &&
                Objects.equals(clicksByBrowser, that.clicksByBrowser) &&
                Objects.equals(clicksByDevice, that.clicksByDevice) &&
                Objects.equals(clicksByDate, that.clicksByDate) &&
                Objects.equals(recentClicks, that.recentClicks);
    }

    @Override
    public int hashCode() {
        return Objects.hash(shortCode, originalUrl, totalClicks, createdAt,
                clicksByCountry, clicksByBrowser, clicksByDevice, clicksByDate, recentClicks);
    }

    @Override
    public String toString() {
        return "UrlStatsResponse{" +
                "shortCode='" + shortCode + '\'' +
                ", originalUrl='" + originalUrl + '\'' +
                ", totalClicks=" + totalClicks +
                ", createdAt=" + createdAt +
                ", clicksByCountry=" + clicksByCountry +
                ", clicksByBrowser=" + clicksByBrowser +
                ", clicksByDevice=" + clicksByDevice +
                ", clicksByDate=" + clicksByDate +
                ", recentClicks=" + recentClicks +
                '}';
    }

    public static class Builder {
        private String shortCode;
        private String originalUrl;
        private Long totalClicks;
        private LocalDateTime createdAt;
        private Map<String, Long> clicksByCountry;
        private Map<String, Long> clicksByBrowser;
        private Map<String, Long> clicksByDevice;
        private Map<String, Long> clicksByDate;
        private List<ClickEventDto> recentClicks;

        public Builder shortCode(String shortCode) {
            this.shortCode = shortCode;
            return this;
        }

        public Builder originalUrl(String originalUrl) {
            this.originalUrl = originalUrl;
            return this;
        }

        public Builder totalClicks(Long totalClicks) {
            this.totalClicks = totalClicks;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder clicksByCountry(Map<String, Long> clicksByCountry) {
            this.clicksByCountry = clicksByCountry;
            return this;
        }

        public Builder clicksByBrowser(Map<String, Long> clicksByBrowser) {
            this.clicksByBrowser = clicksByBrowser;
            return this;
        }

        public Builder clicksByDevice(Map<String, Long> clicksByDevice) {
            this.clicksByDevice = clicksByDevice;
            return this;
        }

        public Builder clicksByDate(Map<String, Long> clicksByDate) {
            this.clicksByDate = clicksByDate;
            return this;
        }

        public Builder recentClicks(List<ClickEventDto> recentClicks) {
            this.recentClicks = recentClicks;
            return this;
        }

        public UrlStatsResponse build() {
            return new UrlStatsResponse(shortCode, originalUrl, totalClicks, createdAt,
                    clicksByCountry, clicksByBrowser, clicksByDevice, clicksByDate, recentClicks);
        }
    }

    public static class ClickEventDto {
        private LocalDateTime clickedAt;
        private String ipAddress;
        private String country;
        private String browser;
        private String deviceType;

        public ClickEventDto() {
        }

        public ClickEventDto(LocalDateTime clickedAt, String ipAddress, String country,
                             String browser, String deviceType) {
            this.clickedAt = clickedAt;
            this.ipAddress = ipAddress;
            this.country = country;
            this.browser = browser;
            this.deviceType = deviceType;
        }

        public static ClickEventDtoBuilder builder() {
            return new ClickEventDtoBuilder();
        }

        public LocalDateTime getClickedAt() {
            return clickedAt;
        }

        public void setClickedAt(LocalDateTime clickedAt) {
            this.clickedAt = clickedAt;
        }

        public String getIpAddress() {
            return ipAddress;
        }

        public void setIpAddress(String ipAddress) {
            this.ipAddress = ipAddress;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public String getBrowser() {
            return browser;
        }

        public void setBrowser(String browser) {
            this.browser = browser;
        }

        public String getDeviceType() {
            return deviceType;
        }

        public void setDeviceType(String deviceType) {
            this.deviceType = deviceType;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ClickEventDto that = (ClickEventDto) o;
            return Objects.equals(clickedAt, that.clickedAt) &&
                    Objects.equals(ipAddress, that.ipAddress) &&
                    Objects.equals(country, that.country) &&
                    Objects.equals(browser, that.browser) &&
                    Objects.equals(deviceType, that.deviceType);
        }

        @Override
        public int hashCode() {
            return Objects.hash(clickedAt, ipAddress, country, browser, deviceType);
        }

        @Override
        public String toString() {
            return "ClickEventDto{" +
                    "clickedAt=" + clickedAt +
                    ", ipAddress='" + ipAddress + '\'' +
                    ", country='" + country + '\'' +
                    ", browser='" + browser + '\'' +
                    ", deviceType='" + deviceType + '\'' +
                    '}';
        }

        public static class ClickEventDtoBuilder {
            private LocalDateTime clickedAt;
            private String ipAddress;
            private String country;
            private String browser;
            private String deviceType;

            public ClickEventDtoBuilder clickedAt(LocalDateTime clickedAt) {
                this.clickedAt = clickedAt;
                return this;
            }

            public ClickEventDtoBuilder ipAddress(String ipAddress) {
                this.ipAddress = ipAddress;
                return this;
            }

            public ClickEventDtoBuilder country(String country) {
                this.country = country;
                return this;
            }

            public ClickEventDtoBuilder browser(String browser) {
                this.browser = browser;
                return this;
            }

            public ClickEventDtoBuilder deviceType(String deviceType) {
                this.deviceType = deviceType;
                return this;
            }

            public ClickEventDto build() {
                return new ClickEventDto(clickedAt, ipAddress, country, browser, deviceType);
            }
        }
    }
}
