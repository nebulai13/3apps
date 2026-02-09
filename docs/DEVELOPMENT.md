# Development Guide

Complete guide for setting up and developing the 3 Apps project.

## Prerequisites

| Tool | Version | Installation |
|------|---------|--------------|
| JDK | 17+ | [Adoptium](https://adoptium.net/) |
| Kotlin | 2.0.21 | Bundled with Gradle |
| Android Studio | 2024.1+ | [Download](https://developer.android.com/studio) |
| Xcode | 15+ (macOS only) | App Store |
| Docker | 24+ | [Download](https://www.docker.com/) |

---

## Environment Setup

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/3apps.git
cd 3apps
```

### 2. Configure Environment Variables

Create a `.env` file in the project root:

```bash
# Required API Keys
PERPLEXITY_API_KEY=pplx-xxxxxxxxxxxx
GEMINI_API_KEY=AIzaSyxxxxxxxxxxxx
GOOGLE_PLACES_API_KEY=AIzaSyxxxxxxxxxxxx

# Database (optional - uses defaults if not set)
DATABASE_URL=jdbc:postgresql://localhost:5432/threeapps
DATABASE_USER=threeapps
DATABASE_PASSWORD=your_secure_password

# Redis Cache (optional)
REDIS_URL=redis://localhost:6379
```

### 3. Install Dependencies

```bash
./gradlew build
```

---

## Project Structure

```
3apps/
├── backend/                    # Ktor server
│   └── src/main/kotlin/
│       └── com/threeapps/backend/
│           ├── Application.kt      # Entry point
│           ├── config/             # DI, Database configs
│           ├── models/             # Database models
│           ├── routes/             # API endpoints
│           ├── services/           # Business logic
│           │   ├── ai/             # AI integrations
│           │   └── scraping/       # Web scrapers
│           └── repositories/       # Data access
│
├── shared/                     # KMP shared module
│   └── src/
│       ├── commonMain/kotlin/      # Cross-platform code
│       │   └── com/threeapps/shared/
│       │       ├── models/         # Data models
│       │       ├── network/        # HTTP client
│       │       ├── repositories/   # Repository interfaces
│       │       └── usecases/       # Business logic
│       ├── androidMain/kotlin/     # Android-specific
│       ├── iosMain/kotlin/         # iOS-specific
│       └── desktopMain/kotlin/     # Desktop-specific
│
├── app-getmystuff/             # Product finder app
│   └── composeApp/src/
│       ├── commonMain/kotlin/      # Shared UI
│       ├── androidMain/kotlin/     # Android entry
│       ├── iosMain/kotlin/         # iOS entry
│       └── desktopMain/kotlin/     # Desktop entry
│
├── app-groceries/              # Grocery comparison app
│   └── composeApp/...              # Same structure
│
├── app-opennow/                # Business finder app
│   └── composeApp/...              # Same structure
│
├── gradle/libs.versions.toml   # Version catalog
├── docker-compose.yml          # Backend services
└── settings.gradle.kts         # Module configuration
```

---

## Running the Backend

### Development Mode

```bash
# Start PostgreSQL and Redis
docker-compose up -d postgres redis

# Run the backend
./gradlew :backend:run
```

The server starts at `http://localhost:8080`.

### Production Mode

```bash
# Build and start all services
docker-compose up -d --build
```

### Verify Backend

```bash
curl http://localhost:8080/api/health
# Expected: {"status":"healthy"}
```

---

## Running the Apps

### Desktop (macOS/Windows/Linux)

```bash
# Get-my-stuff
./gradlew :app-getmystuff:composeApp:run

# Get-my-groceries
./gradlew :app-groceries:composeApp:run

# Open-now
./gradlew :app-opennow:composeApp:run
```

### Android

1. Open the project in Android Studio
2. Select app module (e.g., `app-getmystuff.composeApp`)
3. Select device/emulator
4. Click Run ▶️

Or via command line:

```bash
./gradlew :app-getmystuff:composeApp:assembleDebug
adb install app-getmystuff/composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

### iOS (macOS only)

```bash
cd app-getmystuff/iosApp
open .
```

Then build and run from Xcode.

---

## Development Workflow

### Adding a New Feature

1. **Create a branch:**
   ```bash
   git checkout -b feature/my-feature
   ```

2. **Implement in shared module** (if cross-platform):
   ```
   shared/src/commonMain/kotlin/com/threeapps/shared/
   ```

3. **Add UI in app modules:**
   ```
   app-*/composeApp/src/commonMain/kotlin/
   ```

4. **Test locally:**
   ```bash
   ./gradlew test
   ./gradlew :app-getmystuff:composeApp:run
   ```

5. **Create PR:**
   ```bash
   git push origin feature/my-feature
   ```

### Code Style

- Use [ktlint](https://ktlint.github.io/) for formatting
- Run before committing:
  ```bash
  ./gradlew ktlintFormat
  ```

---

## Adding New Scrapers

### Product Scraper

1. Create scraper class in `backend/src/main/kotlin/com/threeapps/backend/services/scraping/`:

```kotlin
class MyMarketplaceScraper : Scraper {
    override val name: String = "mymarketplace"
    
    override suspend fun search(query: String, options: SearchOptions): List<Product> {
        val url = "https://mymarketplace.at/search?q=${query.encodeURLPath()}"
        val doc = Jsoup.connect(url).get()
        
        return doc.select(".product-card").map { element ->
            Product(
                id = UUID.randomUUID().toString(),
                title = element.select(".title").text(),
                price = element.select(".price").text().extractPrice(),
                url = element.select("a").attr("href"),
                source = name,
                // ... other fields
            )
        }
    }
}
```

2. Register in `KoinConfig.kt`:

```kotlin
single { MyMarketplaceScraper() } bind Scraper::class
```

3. Add to `ScrapingService.kt`:

```kotlin
class ScrapingService(
    // ... existing scrapers
    private val myMarketplace: MyMarketplaceScraper
)
```

### Grocery Scraper

Same pattern, implement `GroceryScraper` interface.

---

## Testing

### Unit Tests

```bash
# All tests
./gradlew test

# Specific module
./gradlew :shared:test
./gradlew :backend:test
```

### Integration Tests

```bash
# Start backend first
docker-compose up -d

# Run integration tests
./gradlew integrationTest
```

### UI Tests

```bash
# Android UI tests
./gradlew :app-getmystuff:composeApp:connectedAndroidTest
```

---

## Debugging

### Backend

1. Start in debug mode:
   ```bash
   ./gradlew :backend:run --debug-jvm
   ```

2. Attach IntelliJ debugger to port 5005

### Android

Use Android Studio debugger directly.

### Desktop

1. Add to `build.gradle.kts`:
   ```kotlin
   application {
       applicationDefaultJvmArgs = listOf("-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5006")
   }
   ```

2. Attach debugger to port 5006

---

## Logging

### Backend Logs

```bash
# View all logs
docker-compose logs -f backend

# Filter by level
docker-compose logs -f backend | grep -E "(ERROR|WARN)"
```

### App Logs

```kotlin
// Use Napier for cross-platform logging
import io.github.aakira.napier.Napier

Napier.d("Debug message")
Napier.e("Error message", throwable)
```

---

## Common Issues

### Gradle Sync Failed

```bash
./gradlew --stop
./gradlew clean build
```

### iOS Build Fails

```bash
cd app-getmystuff/iosApp
pod install --repo-update
```

### Database Connection Error

Ensure PostgreSQL is running:
```bash
docker-compose ps
docker-compose up -d postgres
```

### API Keys Not Working

1. Verify `.env` file exists
2. Check key format (no quotes needed)
3. Restart backend after changes

---

## Performance Tips

### Backend

- Enable Redis caching for repeated queries
- Use connection pooling (HikariCP is configured)
- Add indexes for frequently queried columns

### Apps

- Use `remember` and `derivedStateOf` for expensive computations
- Implement pagination for large lists
- Use Coil for image loading with caching

---

## Deployment Checklist

- [ ] All tests passing
- [ ] API keys configured in production
- [ ] Database migrations applied
- [ ] SSL certificates configured
- [ ] Rate limiting enabled
- [ ] Monitoring/logging setup
- [ ] Backup strategy implemented
