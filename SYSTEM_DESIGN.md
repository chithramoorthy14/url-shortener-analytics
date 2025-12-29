# System Design: URL Shortener with Analytics

## Table of Contents
1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Database Design](#database-design)
4. [API Design](#api-design)
5. [Core Components](#core-components)
6. [Data Flow](#data-flow)
7. [Caching Strategy](#caching-strategy)
8. [Rate Limiting](#rate-limiting)
9. [Analytics System](#analytics-system)
10. [Configuration](#configuration)
11. [Tech Stack](#tech-stack)
12. [Scaling Considerations](#scaling-considerations)

---

## Overview

A URL shortening service that converts long URLs into short, shareable links while providing comprehensive click analytics. The system tracks user interactions including device type, browser, geographic location, and temporal patterns.

### Key Features
- URL shortening with auto-generated or custom codes
- Click tracking and analytics
- URL expiration support
- Rate limiting per IP address
- Caching for high-performance redirects
- RESTful API with OpenAPI documentation

---

## Architecture

### High-Level Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────────┐
│                              CLIENTS                                     │
│                    (Browser, Mobile, API Consumers)                      │
└─────────────────────────────────┬───────────────────────────────────────┘
                                  │
                                  ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                           RATE LIMITER                                   │
│                    (Bucket4j - 100 req/min per IP)                       │
└─────────────────────────────────┬───────────────────────────────────────┘
                                  │
                                  ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                         REST CONTROLLERS                                 │
│              ┌──────────────────┬──────────────────┐                    │
│              │  UrlController   │  HomeController  │                    │
│              └──────────────────┴──────────────────┘                    │
└─────────────────────────────────┬───────────────────────────────────────┘
                                  │
                                  ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                          SERVICE LAYER                                   │
│                         ┌─────────────┐                                 │
│                         │ UrlService  │                                 │
│                         └─────────────┘                                 │
│    • URL shortening      • Click tracking      • Analytics aggregation  │
└────────────────┬────────────────────────────────────┬───────────────────┘
                 │                                    │
                 ▼                                    ▼
┌────────────────────────────┐          ┌─────────────────────────────────┐
│          CACHE             │          │        REPOSITORIES             │
│   (Spring Cache/Redis)     │          │  ┌─────────────────────────┐   │
│                            │          │  │    UrlRepository        │   │
│   Key: shortCode           │          │  │    ClickEventRepository │   │
│   Value: originalUrl       │          │  └─────────────────────────┘   │
└────────────────────────────┘          └───────────────┬─────────────────┘
                                                        │
                                                        ▼
                                        ┌───────────────────────────────┐
                                        │          DATABASE             │
                                        │   H2 (Dev) / PostgreSQL (Prod)│
                                        │  ┌─────────┐  ┌────────────┐ │
                                        │  │  urls   │  │click_events│ │
                                        │  └─────────┘  └────────────┘ │
                                        └───────────────────────────────┘
```

### Layered Architecture

```
┌────────────────────────────────────────┐
│         Presentation Layer             │
│   (Controllers, DTOs, Exception        │
│    Handlers, OpenAPI Documentation)    │
├────────────────────────────────────────┤
│          Business Layer                │
│   (Services, Validation, Analytics     │
│    Processing, URL Generation)         │
├────────────────────────────────────────┤
│        Persistence Layer               │
│   (Repositories, Entities, Caching)    │
├────────────────────────────────────────┤
│          Database Layer                │
│   (H2/PostgreSQL, Redis Cache)         │
└────────────────────────────────────────┘
```

---

## Database Design

### Entity Relationship Diagram

```
┌─────────────────────────────┐       ┌─────────────────────────────────┐
│           urls              │       │         click_events            │
├─────────────────────────────┤       ├─────────────────────────────────┤
│ id          BIGINT PK       │       │ id           BIGINT PK          │
│ original_url VARCHAR(2048)  │──────<│ url_id       BIGINT FK          │
│ short_code  VARCHAR(10) UQ  │       │ clicked_at   TIMESTAMP          │
│ created_at  TIMESTAMP       │       │ ip_address   VARCHAR(45)        │
│ expires_at  TIMESTAMP       │       │ user_agent   VARCHAR(512)       │
│ click_count BIGINT          │       │ referer      VARCHAR(2048)      │
│ is_active   BOOLEAN         │       │ country      VARCHAR(100)       │
└─────────────────────────────┘       │ city         VARCHAR(100)       │
                                      │ device_type  VARCHAR(50)        │
                                      │ browser      VARCHAR(100)       │
                                      │ os           VARCHAR(100)       │
                                      └─────────────────────────────────┘
```

### Table: `urls`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier |
| `original_url` | VARCHAR(2048) | NOT NULL | The original long URL |
| `short_code` | VARCHAR(10) | NOT NULL, UNIQUE | Generated short code |
| `created_at` | TIMESTAMP | NOT NULL | Creation timestamp |
| `expires_at` | TIMESTAMP | NULLABLE | Optional expiration |
| `click_count` | BIGINT | DEFAULT 0 | Total click count |
| `is_active` | BOOLEAN | DEFAULT TRUE | Active status |

### Table: `click_events`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier |
| `url_id` | BIGINT | FOREIGN KEY | Reference to urls table |
| `clicked_at` | TIMESTAMP | NOT NULL | Click timestamp |
| `ip_address` | VARCHAR(45) | NULLABLE | Client IP (IPv4/IPv6) |
| `user_agent` | VARCHAR(512) | NULLABLE | Browser user agent |
| `referer` | VARCHAR(2048) | NULLABLE | HTTP referrer |
| `country` | VARCHAR(100) | NULLABLE | Geographic country |
| `city` | VARCHAR(100) | NULLABLE | Geographic city |
| `device_type` | VARCHAR(50) | NULLABLE | Mobile/Tablet/Desktop |
| `browser` | VARCHAR(100) | NULLABLE | Browser name |
| `os` | VARCHAR(100) | NULLABLE | Operating system |

### Indexes

```sql
-- Primary indexes (auto-created)
CREATE INDEX idx_urls_short_code ON urls(short_code);

-- Analytics query optimization
CREATE INDEX idx_click_events_url_id ON click_events(url_id);
CREATE INDEX idx_click_events_clicked_at ON click_events(clicked_at);
CREATE INDEX idx_click_events_country ON click_events(country);
CREATE INDEX idx_click_events_browser ON click_events(browser);
CREATE INDEX idx_click_events_device_type ON click_events(device_type);
```

---

## API Design

### Base URL
```
http://localhost:8080
```

### Endpoints

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| `GET` | `/` | API information and links | None |
| `POST` | `/api/urls` | Create a short URL | None |
| `GET` | `/{shortCode}` | Redirect to original URL | None |
| `GET` | `/api/urls/{shortCode}` | Get URL information | None |
| `GET` | `/api/urls/{shortCode}/stats` | Get URL analytics | None |
| `DELETE` | `/api/urls/{shortCode}` | Deactivate a URL | None |

### Request/Response Examples

#### Create Short URL

**Request:**
```http
POST /api/urls
Content-Type: application/json

{
  "url": "https://example.com/very/long/path/to/resource",
  "customCode": "mylink",
  "expirationDays": 30
}
```

**Response (201 Created):**
```json
{
  "shortCode": "mylink",
  "shortUrl": "http://localhost:8080/mylink",
  "originalUrl": "https://example.com/very/long/path/to/resource",
  "createdAt": "2025-12-29T14:45:33.745577",
  "expiresAt": "2025-01-28T14:45:33.745577",
  "clickCount": 0
}
```

#### Get URL Statistics

**Request:**
```http
GET /api/urls/mylink/stats
```

**Response (200 OK):**
```json
{
  "shortCode": "mylink",
  "originalUrl": "https://example.com/very/long/path/to/resource",
  "totalClicks": 1542,
  "createdAt": "2025-12-29T14:45:33.745577",
  "clicksByCountry": {
    "United States": 820,
    "United Kingdom": 312,
    "Germany": 210,
    "Unknown": 200
  },
  "clicksByBrowser": {
    "Chrome": 892,
    "Safari": 341,
    "Firefox": 203,
    "Edge": 106
  },
  "clicksByDevice": {
    "Desktop": 987,
    "Mobile": 498,
    "Tablet": 57
  },
  "clicksByDate": {
    "2025-12-29": 156,
    "2025-12-28": 203,
    "2025-12-27": 189
  },
  "recentClicks": [
    {
      "clickedAt": "2025-12-29T14:30:00",
      "ipAddress": "192.168.1.xxx",
      "country": "United States",
      "browser": "Chrome",
      "deviceType": "Desktop"
    }
  ]
}
```

### Error Responses

```json
{
  "status": 404,
  "message": "URL not found with short code: xyz123",
  "timestamp": "2025-12-29T10:30:45"
}
```

| Status Code | Description |
|-------------|-------------|
| 400 | Invalid URL or custom code already exists |
| 404 | Short code not found |
| 405 | HTTP method not supported |
| 429 | Rate limit exceeded |
| 500 | Internal server error |

---

## Core Components

### Project Structure

```
src/main/java/com/portfolio/urlshortener/
├── UrlShortenerApplication.java      # Entry point
├── controller/
│   ├── UrlController.java            # REST API endpoints
│   └── HomeController.java           # Root endpoint
├── service/
│   └── UrlService.java               # Business logic
├── entity/
│   ├── Url.java                      # URL entity
│   └── ClickEvent.java               # Click tracking entity
├── repository/
│   ├── UrlRepository.java            # URL data access
│   └── ClickEventRepository.java     # Click event data access
├── dto/
│   ├── UrlRequest.java               # Input DTO
│   ├── UrlResponse.java              # Output DTO
│   └── UrlStatsResponse.java         # Analytics DTO
├── exception/
│   ├── GlobalExceptionHandler.java   # Centralized error handling
│   ├── UrlNotFoundException.java
│   ├── InvalidUrlException.java
│   └── RateLimitExceededException.java
└── config/
    ├── RateLimitConfig.java          # Rate limiting filter
    └── OpenApiConfig.java            # Swagger configuration
```

### Short Code Generation

```
Algorithm: Random Alphanumeric Generation
Characters: A-Z, a-z, 0-9 (62 characters)
Length: 7 characters (configurable)
Capacity: 62^7 = 3,521,614,606,208 (~3.5 trillion unique codes)

Process:
1. Generate random 7-character string
2. Check database for collision
3. If collision, regenerate
4. If custom code provided, validate uniqueness
```

### URL Validation

```
Validator: Apache Commons UrlValidator
Allowed Schemes: HTTP, HTTPS
Auto-prefix: Adds "https://" if no scheme provided
```

---

## Data Flow

### URL Creation Flow

```
┌──────────┐     ┌──────────────┐     ┌────────────┐     ┌──────────┐
│  Client  │────>│  Controller  │────>│  Service   │────>│ Database │
└──────────┘     └──────────────┘     └────────────┘     └──────────┘
     │                  │                   │                  │
     │ POST /api/urls   │                   │                  │
     │ {url, custom}    │                   │                  │
     │─────────────────>│                   │                  │
     │                  │ validate(request) │                  │
     │                  │──────────────────>│                  │
     │                  │                   │ normalizeUrl()   │
     │                  │                   │ validateUrl()    │
     │                  │                   │ generateCode()   │
     │                  │                   │                  │
     │                  │                   │ save(url)        │
     │                  │                   │─────────────────>│
     │                  │                   │<─────────────────│
     │                  │<──────────────────│                  │
     │<─────────────────│ UrlResponse       │                  │
     │ 201 Created      │                   │                  │
```

### Redirect Flow

```
┌──────────┐     ┌───────┐     ┌─────────┐     ┌──────────┐     ┌──────────┐
│  Client  │────>│ Filter│────>│ Service │────>│  Cache   │────>│ Database │
└──────────┘     └───────┘     └─────────┘     └──────────┘     └──────────┘
     │               │              │               │                │
     │ GET /{code}   │              │               │                │
     │──────────────>│              │               │                │
     │               │ checkRate()  │               │                │
     │               │──────────────│               │                │
     │               │              │ getUrl(code)  │                │
     │               │              │──────────────>│                │
     │               │              │               │ cache miss     │
     │               │              │               │───────────────>│
     │               │              │               │<───────────────│
     │               │              │<──────────────│ (cached)       │
     │               │              │               │                │
     │               │              │ recordClick() │                │
     │               │              │───────────────────────────────>│
     │               │              │                                │
     │<──────────────│──────────────│                                │
     │ 302 Redirect  │              │                                │
```

---

## Caching Strategy

### Configuration

```yaml
spring:
  cache:
    type: simple  # Options: simple, redis
```

### Cache Implementation

```
┌─────────────────────────────────────────┐
│            URL Cache                    │
├─────────────────────────────────────────┤
│ Cache Name: "urls"                      │
│ Key: shortCode (String)                 │
│ Value: originalUrl (String)             │
│                                         │
│ Operations:                             │
│ ├── @Cacheable: getOriginalUrl()        │
│ └── @CacheEvict: deactivateUrl()        │
│                                         │
│ Eviction: On URL deactivation           │
└─────────────────────────────────────────┘
```

### Cache Benefits

| Scenario | Without Cache | With Cache |
|----------|---------------|------------|
| URL Lookup | ~5-10ms (DB) | ~0.1ms (memory) |
| Throughput | ~1000 req/s | ~50000 req/s |
| DB Load | High | Low (reads) |

---

## Rate Limiting

### Configuration

```yaml
app:
  rate-limit:
    requests-per-minute: 100
```

### Implementation

```
┌─────────────────────────────────────────┐
│      Bucket4j Rate Limiter              │
├─────────────────────────────────────────┤
│ Algorithm: Token Bucket                 │
│ Capacity: 100 tokens                    │
│ Refill: 100 tokens per minute           │
│ Scope: Per client IP address            │
│                                         │
│ IP Detection:                           │
│ ├── X-Forwarded-For header (proxied)    │
│ └── Remote address (direct)             │
│                                         │
│ On Exceed: 429 Too Many Requests        │
└─────────────────────────────────────────┘
```

### Token Bucket Algorithm

```
Initial State:
┌────────────────────────────┐
│ Bucket: [100 tokens]       │
└────────────────────────────┘

After 50 requests:
┌────────────────────────────┐
│ Bucket: [50 tokens]        │
└────────────────────────────┘

After 1 minute (refill):
┌────────────────────────────┐
│ Bucket: [100 tokens]       │
└────────────────────────────┘
```

---

## Analytics System

### Data Captured Per Click

```
┌─────────────────────────────────────────┐
│           Click Event Data              │
├─────────────────────────────────────────┤
│ Timestamp     │ When click occurred     │
│ IP Address    │ Client IP (masked)      │
│ User Agent    │ Raw browser string      │
│ Referer       │ Source page             │
│ Device Type   │ Mobile/Tablet/Desktop   │
│ Browser       │ Chrome/Firefox/Safari   │
│ OS            │ Windows/macOS/Linux     │
│ Country       │ Geographic location     │
│ City          │ Geographic location     │
└─────────────────────────────────────────┘
```

### User Agent Parsing

```
Device Detection:
├── "mobile" or "android" or "iphone" → Mobile
├── "tablet" or "ipad" → Tablet
└── default → Desktop

Browser Detection:
├── "Chrome" (not "Edg") → Chrome
├── "Firefox" → Firefox
├── "Safari" (not "Chrome") → Safari
├── "Edg" → Edge
├── "Opera" or "OPR" → Opera
└── default → Other

OS Detection:
├── "Windows" → Windows
├── "Mac OS" → macOS
├── "Linux" (not "Android") → Linux
├── "Android" → Android
├── "iPhone" or "iPad" → iOS
└── default → Other
```

### Analytics Aggregations

```sql
-- Clicks by Country
SELECT country, COUNT(*) FROM click_events
WHERE url_id = ? GROUP BY country;

-- Clicks by Browser
SELECT browser, COUNT(*) FROM click_events
WHERE url_id = ? GROUP BY browser;

-- Clicks by Device
SELECT device_type, COUNT(*) FROM click_events
WHERE url_id = ? GROUP BY device_type;

-- Clicks by Date
SELECT DATE(clicked_at), COUNT(*) FROM click_events
WHERE url_id = ? GROUP BY DATE(clicked_at);
```

### Privacy Considerations

```
IP Masking: Last octet replaced with "xxx"
Example: 192.168.1.100 → 192.168.1.xxx
```

---

## Configuration

### Application Properties

```yaml
spring:
  application:
    name: url-shortener

  # Database
  datasource:
    url: jdbc:h2:mem:urlshortener      # Dev: H2 in-memory
    # url: jdbc:postgresql://host:5432/urlshortener  # Prod
    driver-class-name: org.h2.Driver
    username: sa
    password:

  # H2 Console (Dev only)
  h2:
    console:
      enabled: true
      path: /h2-console

  # JPA
  jpa:
    hibernate:
      ddl-auto: create-drop            # Dev: recreate schema
      # ddl-auto: validate             # Prod: validate only
    show-sql: true

  # Cache
  cache:
    type: simple                       # Options: simple, redis

  # Redis (Optional)
  data:
    redis:
      host: localhost
      port: 6379

server:
  port: 8080

# Application Settings
app:
  base-url: http://localhost:8080
  short-code-length: 7
  rate-limit:
    requests-per-minute: 100

# API Documentation
springdoc:
  api-docs:
    path: /api-docs
  swagger-ui:
    path: /swagger-ui.html
```

---

## Tech Stack

| Component | Technology | Version |
|-----------|------------|---------|
| Framework | Spring Boot | 3.4.1 |
| Language | Java | 21 |
| Database (Dev) | H2 | Latest |
| Database (Prod) | PostgreSQL | Latest |
| ORM | Hibernate/JPA | 6.6.4 |
| Cache | Spring Cache / Redis | - |
| Rate Limiting | Bucket4j | 8.7.0 |
| URL Validation | Commons Validator | 1.7 |
| API Docs | SpringDoc OpenAPI | 2.7.0 |
| Build Tool | Maven | 3.9.6 |

---

## Scaling Considerations

### Current Limitations

| Component | Limitation | Impact |
|-----------|------------|--------|
| Rate Limiting | In-memory per instance | Not shared across instances |
| Cache | In-memory | Lost on restart |
| Database | Single instance | Bottleneck at scale |
| Analytics | Synchronous writes | Latency on redirect |

### Recommended Improvements for Production

#### 1. Distributed Caching
```
Current:  In-memory (Simple Cache)
Improved: Redis Cluster

Benefits:
- Shared cache across instances
- Persistence across restarts
- Higher throughput
```

#### 2. Distributed Rate Limiting
```
Current:  Per-instance ConcurrentHashMap
Improved: Redis-backed Bucket4j

Benefits:
- Consistent limits across instances
- Accurate rate enforcement
```

#### 3. Database Scaling
```
Read Replicas:
┌─────────────┐     ┌─────────────┐
│   Primary   │────>│  Replica 1  │
│   (Writes)  │────>│  Replica 2  │
└─────────────┘     └─────────────┘

Benefits:
- Read scalability
- High availability
```

#### 4. Async Analytics
```
Current:  Synchronous DB write on redirect
Improved: Message queue (Kafka/RabbitMQ)

┌────────┐     ┌───────┐     ┌──────────┐     ┌────────┐
│Redirect│────>│ Queue │────>│ Consumer │────>│   DB   │
└────────┘     └───────┘     └──────────┘     └────────┘

Benefits:
- Lower redirect latency
- Batch processing
- Resilience to DB issues
```

#### 5. Pre-generated Short Codes
```
Current:  Generate on demand, check collision
Improved: Pre-generate pool of codes

┌─────────────────────────────────────┐
│         Code Pool Service           │
│  ┌─────────────────────────────┐   │
│  │ Available: [abc123, xyz789] │   │
│  └─────────────────────────────┘   │
│  Background: Generate + Validate   │
└─────────────────────────────────────┘

Benefits:
- Faster URL creation
- No collision checks on hot path
```

### Horizontal Scaling Architecture

```
                    ┌─────────────────┐
                    │  Load Balancer  │
                    └────────┬────────┘
                             │
         ┌───────────────────┼───────────────────┐
         │                   │                   │
         ▼                   ▼                   ▼
┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
│   App Server 1  │ │   App Server 2  │ │   App Server 3  │
└────────┬────────┘ └────────┬────────┘ └────────┬────────┘
         │                   │                   │
         └───────────────────┼───────────────────┘
                             │
              ┌──────────────┴──────────────┐
              │                             │
              ▼                             ▼
     ┌─────────────────┐          ┌─────────────────┐
     │  Redis Cluster  │          │   PostgreSQL    │
     │  (Cache + Rate) │          │    Primary +    │
     └─────────────────┘          │    Replicas     │
                                  └─────────────────┘
```

---

## Monitoring & Observability (Future)

### Recommended Metrics

```
URL Metrics:
- urls.created.count
- urls.redirects.count
- urls.not_found.count

Performance Metrics:
- redirect.latency.p99
- cache.hit.ratio
- db.query.latency

Rate Limiting Metrics:
- rate_limit.exceeded.count
- rate_limit.remaining.avg
```

### Health Endpoints

```
/actuator/health     - Application health
/actuator/metrics    - Metrics endpoint
/actuator/info       - Application info
```

---

## Security Considerations

### Current Implementation
- Rate limiting per IP
- Input validation on URLs
- IP masking in analytics responses

### Recommended Additions
- API key authentication for management endpoints
- HTTPS enforcement
- SQL injection prevention (JPA parameterized queries)
- XSS prevention in responses
- CORS configuration

---

## Quick Reference

### URLs

| Resource | URL |
|----------|-----|
| API Base | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI Spec | http://localhost:8080/api-docs |
| H2 Console | http://localhost:8080/h2-console |

### H2 Database Connection

```
JDBC URL: jdbc:h2:mem:urlshortener
Username: sa
Password: (empty)
```

### Sample cURL Commands

```bash
# Create short URL
curl -X POST http://localhost:8080/api/urls \
  -H "Content-Type: application/json" \
  -d '{"url":"https://example.com"}'

# Create with custom code
curl -X POST http://localhost:8080/api/urls \
  -H "Content-Type: application/json" \
  -d '{"url":"https://example.com","customCode":"mylink"}'

# Get URL info
curl http://localhost:8080/api/urls/mylink

# Get statistics
curl http://localhost:8080/api/urls/mylink/stats

# Deactivate URL
curl -X DELETE http://localhost:8080/api/urls/mylink
```

---

*Document Version: 1.0.0*
*Last Updated: December 2025*
