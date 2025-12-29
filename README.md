# URL Shortener with Analytics

A production-ready URL shortening service built with Spring Boot, featuring click analytics, rate limiting, and caching.

## Features

- **URL Shortening**: Convert long URLs to short, shareable links
- **Custom Short Codes**: Optionally specify your own short code
- **Click Analytics**: Track clicks with detailed statistics
  - Total click count
  - Clicks by country, browser, device type
  - Click timeline by date
  - Recent click events
- **Rate Limiting**: Protect against abuse with Bucket4j
- **Caching**: Redis-ready caching for improved performance
- **API Documentation**: Interactive Swagger UI

## Tech Stack

- **Java 17**
- **Spring Boot 3.2**
- **Spring Data JPA** - Database operations
- **H2 / PostgreSQL** - Database
- **Redis** - Caching (optional)
- **Bucket4j** - Rate limiting
- **Lombok** - Reduce boilerplate
- **SpringDoc OpenAPI** - API documentation

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- (Optional) Redis for caching
- (Optional) PostgreSQL for production

### Running the Application

```bash
# Clone the repository
git clone <your-repo-url>
cd url-shortener-analytics

# Run with Maven
./mvnw spring-boot:run

# Or build and run JAR
./mvnw clean package
java -jar target/url-shortener-1.0.0.jar
```

The application will start at `http://localhost:8080`

### API Documentation

Access Swagger UI at: `http://localhost:8080/swagger-ui.html`

## API Endpoints

### Create Short URL
```bash
POST /api/urls
Content-Type: application/json

{
  "url": "https://www.example.com/very/long/url",
  "customCode": "mylink",     # optional
  "expirationDays": 30        # optional
}
```

Response:
```json
{
  "shortCode": "mylink",
  "shortUrl": "http://localhost:8080/mylink",
  "originalUrl": "https://www.example.com/very/long/url",
  "createdAt": "2024-01-15T10:30:00",
  "expiresAt": "2024-02-14T10:30:00",
  "clickCount": 0
}
```

### Redirect (Use Short URL)
```bash
GET /{shortCode}

# Returns 302 redirect to original URL
```

### Get URL Info
```bash
GET /api/urls/{shortCode}
```

### Get Analytics
```bash
GET /api/urls/{shortCode}/stats
```

Response:
```json
{
  "shortCode": "mylink",
  "originalUrl": "https://www.example.com/very/long/url",
  "totalClicks": 150,
  "createdAt": "2024-01-15T10:30:00",
  "clicksByCountry": {"US": 80, "UK": 40, "IN": 30},
  "clicksByBrowser": {"Chrome": 100, "Firefox": 30, "Safari": 20},
  "clicksByDevice": {"Desktop": 90, "Mobile": 50, "Tablet": 10},
  "clicksByDate": {"2024-01-15": 50, "2024-01-16": 100}
}
```

### Deactivate URL
```bash
DELETE /api/urls/{shortCode}
```

## Configuration

Key configuration in `application.yml`:

```yaml
app:
  base-url: http://localhost:8080
  short-code-length: 7
  rate-limit:
    requests-per-minute: 100
```

## Project Structure

```
src/main/java/com/portfolio/urlshortener/
├── UrlShortenerApplication.java    # Main application
├── controller/
│   └── UrlController.java          # REST endpoints
├── service/
│   └── UrlService.java             # Business logic
├── repository/
│   ├── UrlRepository.java          # URL data access
│   └── ClickEventRepository.java   # Click analytics data access
├── entity/
│   ├── Url.java                    # URL entity
│   └── ClickEvent.java             # Click tracking entity
├── dto/
│   ├── UrlRequest.java             # Create URL request
│   ├── UrlResponse.java            # URL response
│   └── UrlStatsResponse.java       # Analytics response
├── config/
│   ├── RateLimitConfig.java        # Rate limiting
│   └── OpenApiConfig.java          # Swagger config
└── exception/
    ├── GlobalExceptionHandler.java # Error handling
    ├── UrlNotFoundException.java
    ├── InvalidUrlException.java
    └── RateLimitExceededException.java
```

## Running Tests

```bash
./mvnw test
```

## Database

### H2 (Development)
H2 console available at: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:urlshortener`
- Username: `sa`
- Password: (empty)

### PostgreSQL (Production)
Update `application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/urlshortener
    username: your_username
    password: your_password
  jpa:
    hibernate:
      ddl-auto: update
```

## Future Enhancements

- [ ] User authentication and URL ownership
- [ ] QR code generation for short URLs
- [ ] Bulk URL shortening
- [ ] URL expiration notifications
- [ ] Dashboard UI with charts
- [ ] Docker containerization
- [ ] CI/CD pipeline

## License

MIT License
