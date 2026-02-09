# Architecture Overview

Technical architecture documentation for the 3 Apps project.

## System Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                           Client Layer                               │
├─────────────────┬─────────────────┬─────────────────────────────────┤
│    Android      │      iOS        │           Desktop               │
│  (Compose MP)   │  (Compose MP)   │  (Compose MP: Win/Mac/Linux)   │
├─────────────────┴─────────────────┴─────────────────────────────────┤
│                      Shared Module (KMP)                            │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐   │
│  │   Models    │ │  Network    │ │ Repositories│ │  Use Cases  │   │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘   │
├─────────────────────────────────────────────────────────────────────┤
│                         HTTP/REST API                               │
├─────────────────────────────────────────────────────────────────────┤
│                      Backend (Ktor Server)                          │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐   │
│  │   Routes    │ │  Services   │ │  Scrapers   │ │ AI Services │   │
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘   │
├─────────────────────────────────────────────────────────────────────┤
│                        Data Layer                                   │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐     │
│  │   PostgreSQL    │  │     Redis       │  │   External APIs │     │
│  │   (Primary DB)  │  │    (Cache)      │  │  (AI/Scrapers)  │     │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Technology Stack

### Frontend (Kotlin Multiplatform)

| Component | Technology | Purpose |
|-----------|------------|---------|
| UI Framework | Compose Multiplatform 1.6.0 | Cross-platform declarative UI |
| Navigation | Compose Navigation | Screen routing |
| State Management | ViewModel + StateFlow | Reactive state |
| DI | Koin 3.5.3 | Dependency injection |
| HTTP Client | Ktor Client 2.3.7 | API communication |
| Image Loading | Coil | Async image loading with cache |
| Serialization | Kotlinx.serialization | JSON parsing |

### Backend (Ktor)

| Component | Technology | Purpose |
|-----------|------------|---------|
| Framework | Ktor 2.3.7 | HTTP server |
| Server | Netty | High-performance async |
| ORM | Exposed 0.45.0 | Type-safe SQL |
| Database | PostgreSQL 15 | Primary data store |
| Cache | Redis 7 | Response caching |
| DI | Koin 3.5.3 | Service injection |
| Auth | JWT | Token authentication |
| Scraping | Jsoup 1.17.2 | HTML parsing |
| AI | Perplexity + Gemini | Natural language |

---

## Module Dependencies

```
settings.gradle.kts
├── :backend
├── :shared
├── :app-getmystuff:composeApp
│   └── depends on :shared
├── :app-groceries:composeApp
│   └── depends on :shared
└── :app-opennow:composeApp
    └── depends on :shared
```

---

## Data Flow

### Product Search Flow

```
┌──────────┐    ┌──────────┐    ┌──────────┐    ┌──────────┐
│   User   │───▶│  App UI  │───▶│ ViewModel│───▶│Repository│
└──────────┘    └──────────┘    └──────────┘    └──────────┘
                                                      │
                                                      ▼
┌──────────┐    ┌──────────┐    ┌──────────┐    ┌──────────┐
│ Scrapers │◀───│ Service  │◀───│  Routes  │◀───│API Client│
└──────────┘    └──────────┘    └──────────┘    └──────────┘
      │
      ▼
┌──────────────────────────────────────────────────────────┐
│                    External Sites                         │
│  Willhaben  │  Geizhals  │  Idealo  │  Refurbed  │  eBay │
└──────────────────────────────────────────────────────────┘
```

### AI Chat Flow

```
┌──────────┐    ┌──────────┐    ┌──────────┐
│   User   │───▶│ Chat UI  │───▶│AI Service│
│  Query   │    │          │    │          │
└──────────┘    └──────────┘    └──────────┘
                                      │
                    ┌─────────────────┴─────────────────┐
                    ▼                                   ▼
              ┌──────────┐                        ┌──────────┐
              │Perplexity│ ◀─── Primary          │  Gemini  │ ◀─── Fallback
              │   API    │      (has search)      │   API    │
              └──────────┘                        └──────────┘
```

---

## Platform-Specific Code

### Expect/Actual Pattern

```kotlin
// commonMain - Interface declaration
expect class HttpClientFactory() {
    fun create(): HttpClient
}

// androidMain - Android implementation
actual class HttpClientFactory {
    actual fun create(): HttpClient = HttpClient(Android) {
        // Android-specific config
    }
}

// iosMain - iOS implementation
actual class HttpClientFactory {
    actual fun create(): HttpClient = HttpClient(Darwin) {
        // iOS-specific config
    }
}

// desktopMain - Desktop implementation
actual class HttpClientFactory {
    actual fun create(): HttpClient = HttpClient(CIO) {
        // Desktop-specific config
    }
}
```

---

## Database Schema

### Entity Relationship Diagram

```
┌─────────────────┐       ┌─────────────────┐
│     Users       │       │    Products     │
├─────────────────┤       ├─────────────────┤
│ id (PK)         │       │ id (PK)         │
│ email           │       │ title           │
│ passwordHash    │       │ description     │
│ name            │       │ price           │
│ createdAt       │       │ currency        │
└────────┬────────┘       │ imageUrl        │
         │                │ url             │
         │                │ source          │
         │                │ condition       │
         │                │ location        │
         │                │ createdAt       │
         │                └────────┬────────┘
         │                         │
         ▼                         ▼
┌─────────────────┐       ┌─────────────────┐
│    Watchlist    │       │  PriceHistory   │
├─────────────────┤       ├─────────────────┤
│ id (PK)         │       │ id (PK)         │
│ userId (FK)     │───┐   │ productId (FK)  │───┐
│ productId (FK)  │───┤   │ price           │   │
│ alertPrice      │   │   │ timestamp       │   │
│ createdAt       │   │   └─────────────────┘   │
└─────────────────┘   │                         │
                      └─────────────────────────┘

┌─────────────────┐       ┌─────────────────┐
│  GroceryItems   │       │   Locations     │
├─────────────────┤       ├─────────────────┤
│ id (PK)         │       │ id (PK)         │
│ name            │       │ name            │
│ brand           │       │ address         │
│ price           │       │ latitude        │
│ pricePerUnit    │       │ longitude       │
│ unit            │       │ category        │
│ quantity        │       │ opensAt         │
│ imageUrl        │       │ closesAt        │
│ url             │       │ phone           │
│ store           │       │ website         │
│ isOnSale        │       │ createdAt       │
│ originalPrice   │       └─────────────────┘
│ createdAt       │
└─────────────────┘
```

---

## Caching Strategy

### Redis Cache Layers

```
┌─────────────────────────────────────────────────────────┐
│                    Cache Hierarchy                       │
├─────────────────────────────────────────────────────────┤
│                                                          │
│  L1: In-Memory (Ktor)     TTL: 60s    │ Hot data       │
│  ├── AI responses                      │                │
│  └── Active search results             │                │
│                                                          │
│  L2: Redis                 TTL: 5min  │ Warm data      │
│  ├── Product searches                  │                │
│  ├── Grocery comparisons               │                │
│  └── Location queries                  │                │
│                                                          │
│  L3: PostgreSQL           Persistent  │ Cold data      │
│  ├── User data                         │                │
│  ├── Price history                     │                │
│  └── Watchlist items                   │                │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

### Cache Keys

```
products:search:{hash(query+options)}
groceries:search:{hash(query+options)}
groceries:compare:{product}
locations:nearby:{lat}:{lng}:{radius}
ai:chat:{conversationId}:{messageHash}
```

---

## Security

### Authentication Flow

```
┌────────┐                    ┌────────┐                    ┌────────┐
│ Client │                    │ Server │                    │   DB   │
└───┬────┘                    └───┬────┘                    └───┬────┘
    │                             │                             │
    │ POST /auth/login            │                             │
    │ {email, password}           │                             │
    │────────────────────────────▶│                             │
    │                             │                             │
    │                             │ SELECT user WHERE email     │
    │                             │─────────────────────────────▶
    │                             │                             │
    │                             │ {user record}               │
    │                             │◀─────────────────────────────
    │                             │                             │
    │                             │ bcrypt.verify(password)     │
    │                             │                             │
    │ 200 {token: "jwt..."}       │                             │
    │◀────────────────────────────│                             │
    │                             │                             │
    │ GET /api/products           │                             │
    │ Authorization: Bearer jwt   │                             │
    │────────────────────────────▶│                             │
    │                             │                             │
    │                             │ JWT.verify(token)           │
    │                             │                             │
    │ 200 {products: [...]}       │                             │
    │◀────────────────────────────│                             │
```

### Security Measures

| Layer | Protection |
|-------|------------|
| Transport | TLS 1.3 |
| Authentication | JWT (HS256) |
| Passwords | bcrypt (12 rounds) |
| SQL Injection | Exposed parameterized queries |
| XSS | Content-Type headers |
| Rate Limiting | Per-endpoint limits |

---

## Scalability

### Horizontal Scaling

```
                    ┌─────────────┐
                    │Load Balancer│
                    └──────┬──────┘
                           │
        ┌──────────────────┼──────────────────┐
        ▼                  ▼                  ▼
┌───────────────┐  ┌───────────────┐  ┌───────────────┐
│   Backend 1   │  │   Backend 2   │  │   Backend 3   │
│   (Ktor)      │  │   (Ktor)      │  │   (Ktor)      │
└───────┬───────┘  └───────┬───────┘  └───────┬───────┘
        │                  │                  │
        └──────────────────┼──────────────────┘
                           │
                    ┌──────┴──────┐
                    ▼             ▼
              ┌──────────┐ ┌──────────┐
              │PostgreSQL│ │  Redis   │
              │ Primary  │ │ Cluster  │
              └────┬─────┘ └──────────┘
                   │
              ┌────┴─────┐
              │PostgreSQL│
              │ Replica  │
              └──────────┘
```

### Performance Considerations

- **Async I/O**: All scrapers run concurrently
- **Connection Pooling**: HikariCP for database
- **Response Compression**: gzip enabled
- **Lazy Loading**: Images loaded on-demand
- **Pagination**: All list endpoints paginated

---

## Monitoring

### Health Check Endpoint

```http
GET /api/health
```

```json
{
  "status": "healthy",
  "version": "1.0.0",
  "database": "connected",
  "redis": "connected",
  "scrapers": {
    "willhaben": "available",
    "geizhals": "available"
  }
}
```

### Metrics

| Metric | Type | Description |
|--------|------|-------------|
| `http_requests_total` | Counter | Total HTTP requests |
| `http_request_duration` | Histogram | Request latency |
| `scraper_success_rate` | Gauge | Scraper health |
| `cache_hit_rate` | Gauge | Redis hit ratio |
| `db_pool_active` | Gauge | Active DB connections |

---

## Error Handling

### Error Response Format

```json
{
  "error": "Product not found",
  "code": "PRODUCT_NOT_FOUND",
  "details": {
    "productId": "invalid-id"
  }
}
```

### Error Codes

| Code | HTTP Status | Description |
|------|-------------|-------------|
| `VALIDATION_ERROR` | 400 | Invalid input |
| `UNAUTHORIZED` | 401 | Missing/invalid token |
| `NOT_FOUND` | 404 | Resource not found |
| `RATE_LIMITED` | 429 | Too many requests |
| `SCRAPER_ERROR` | 503 | Scraping failed |
| `AI_ERROR` | 503 | AI service failed |
