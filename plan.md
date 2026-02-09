# 3 Apps Project - Complete Implementation Plan

## Overview
Build 3 cross-platform apps (Android, iOS, Windows, Debian, Mac) using **Kotlin Multiplatform** with a **centralized backend**.

### Apps
1. **Get-my-stuff** - AI-powered product finder across Austrian/EU marketplaces
2. **Get-my-groceries** - Austrian grocery price comparison
3. **Open-now** - Location-based business hours finder for Austria

### Key Decisions
- **Language**: Kotlin Multiplatform (KMP)
- **AI Provider**: Perplexity (primary) + Google Gemini (fallback)
- **Architecture**: Centralized backend with REST API
- **UI Framework**: Compose Multiplatform
- **Build Priority**: Get-my-stuff → Get-my-groceries → Open-now

---

## System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         BACKEND (Ktor/Kotlin)                    │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────────────┐   │
│  │ Scraping │ │ API      │ │ AI/LLM   │ │ Push Notifications│   │
│  │ Service  │ │ Aggregator│ │ Service  │ │ Service          │   │
│  └──────────┘ └──────────┘ └──────────┘ └──────────────────┘   │
│                            │                                     │
│                     ┌──────┴──────┐                             │
│                     │  PostgreSQL  │                             │
│                     │  + Redis     │                             │
│                     └─────────────┘                             │
└─────────────────────────────────────────────────────────────────┘
                              │ REST API
┌─────────────────────────────┴───────────────────────────────────┐
│                    SHARED MODULE (KMP)                           │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐  │
│  │ Models  │ │ Network │ │ Repos   │ │ UseCases│ │ Utils   │  │
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘ └─────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        ▼                     ▼                     ▼
┌───────────────┐   ┌───────────────┐   ┌───────────────┐
│    Android    │   │      iOS      │   │    Desktop    │
│ Compose UI    │   │ Compose UI    │   │ Compose UI    │
└───────────────┘   └───────────────┘   │ (Win/Mac/Deb) │
                                        └───────────────┘
```

---

## Complete Project Structure

```
3apps/
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── gradlew
├── gradlew.bat
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
│
├── backend/
│   ├── build.gradle.kts
│   ├── src/
│   │   └── main/
│   │       ├── kotlin/
│   │       │   └── com/threeapps/backend/
│   │       │       ├── Application.kt
│   │       │       ├── config/
│   │       │       │   ├── DatabaseConfig.kt
│   │       │       │   ├── RedisConfig.kt
│   │       │       │   └── SecurityConfig.kt
│   │       │       ├── routes/
│   │       │       │   ├── AuthRoutes.kt
│   │       │       │   ├── ProductRoutes.kt
│   │       │       │   ├── GroceryRoutes.kt
│   │       │       │   ├── LocationRoutes.kt
│   │       │       │   └── AIRoutes.kt
│   │       │       ├── services/
│   │       │       │   ├── scraping/
│   │       │       │   │   ├── ScrapingService.kt
│   │       │       │   │   ├── WillhabenScraper.kt
│   │       │       │   │   ├── GeizhalsScaper.kt
│   │       │       │   │   ├── IdealoScraper.kt
│   │       │       │   │   ├── RefurbedScraper.kt
│   │       │       │   │   ├── BillaScraper.kt
│   │       │       │   │   ├── SparScraper.kt
│   │       │       │   │   ├── HoferScraper.kt
│   │       │       │   │   └── LidlScraper.kt
│   │       │       │   ├── api/
│   │       │       │   │   ├── AmazonApiService.kt
│   │       │       │   │   ├── EbayApiService.kt
│   │       │       │   │   └── GooglePlacesService.kt
│   │       │       │   ├── ai/
│   │       │       │   │   ├── AIService.kt
│   │       │       │   │   ├── PerplexityClient.kt
│   │       │       │   │   ├── GeminiClient.kt
│   │       │       │   │   ├── QueryProcessor.kt
│   │       │       │   │   └── PricePredictionService.kt
│   │       │       │   └── notifications/
│   │       │       │       ├── NotificationService.kt
│   │       │       │       ├── FirebaseService.kt
│   │       │       │       └── APNsService.kt
│   │       │       ├── models/
│   │       │       │   ├── User.kt
│   │       │       │   ├── Product.kt
│   │       │       │   ├── GroceryItem.kt
│   │       │       │   ├── Location.kt
│   │       │       │   ├── PriceHistory.kt
│   │       │       │   └── SearchQuery.kt
│   │       │       ├── repositories/
│   │       │       │   ├── UserRepository.kt
│   │       │       │   ├── ProductRepository.kt
│   │       │       │   ├── GroceryRepository.kt
│   │       │       │   └── LocationRepository.kt
│   │       │       └── utils/
│   │       │           ├── JwtUtils.kt
│   │       │           └── Extensions.kt
│   │       └── resources/
│   │           ├── application.conf
│   │           ├── logback.xml
│   │           └── db/
│   │               └── migration/
│   │                   ├── V1__create_users_table.sql
│   │                   ├── V2__create_products_table.sql
│   │                   ├── V3__create_groceries_table.sql
│   │                   └── V4__create_locations_table.sql
│   └── Dockerfile
│
├── shared/
│   ├── build.gradle.kts
│   └── src/
│       ├── commonMain/
│       │   └── kotlin/
│       │       └── com/threeapps/shared/
│       │           ├── models/
│       │           │   ├── Product.kt
│       │           │   ├── GroceryItem.kt
│       │           │   ├── Location.kt
│       │           │   ├── User.kt
│       │           │   ├── SearchResult.kt
│       │           │   └── APIResponse.kt
│       │           ├── network/
│       │           │   ├── ApiClient.kt
│       │           │   ├── ProductApi.kt
│       │           │   ├── GroceryApi.kt
│       │           │   ├── LocationApi.kt
│       │           │   └── AuthApi.kt
│       │           ├── repositories/
│       │           │   ├── ProductRepository.kt
│       │           │   ├── GroceryRepository.kt
│       │           │   ├── LocationRepository.kt
│       │           │   └── UserRepository.kt
│       │           ├── usecases/
│       │           │   ├── SearchProductsUseCase.kt
│       │           │   ├── SearchGroceriesUseCase.kt
│       │           │   ├── FindOpenPlacesUseCase.kt
│       │           │   ├── GetPriceHistoryUseCase.kt
│       │           │   └── ChatWithAIUseCase.kt
│       │           └── utils/
│       │               ├── DateTimeUtils.kt
│       │               ├── CurrencyUtils.kt
│       │               └── LocationUtils.kt
│       ├── androidMain/
│       │   └── kotlin/
│       │       └── com/threeapps/shared/
│       │           └── Platform.android.kt
│       ├── iosMain/
│       │   └── kotlin/
│       │       └── com/threeapps/shared/
│       │           └── Platform.ios.kt
│       └── desktopMain/
│           └── kotlin/
│               └── com/threeapps/shared/
│                   └── Platform.desktop.kt
│
├── app-getmystuff/
│   ├── build.gradle.kts
│   ├── composeApp/
│   │   ├── build.gradle.kts
│   │   └── src/
│   │       ├── commonMain/
│   │       │   └── kotlin/
│   │       │       └── com/threeapps/getmystuff/
│   │       │           ├── App.kt
│   │       │           ├── navigation/
│   │       │           │   └── NavGraph.kt
│   │       │           ├── screens/
│   │       │           │   ├── HomeScreen.kt
│   │       │           │   ├── SearchResultsScreen.kt
│   │       │           │   ├── ProductDetailScreen.kt
│   │       │           │   ├── ChatScreen.kt
│   │       │           │   ├── WatchlistScreen.kt
│   │       │           │   └── SettingsScreen.kt
│   │       │           ├── components/
│   │       │           │   ├── SearchBar.kt
│   │       │           │   ├── ProductCard.kt
│   │       │           │   ├── PriceHistoryChart.kt
│   │       │           │   ├── AIMessageBubble.kt
│   │       │           │   └── SourceBadge.kt
│   │       │           ├── viewmodels/
│   │       │           │   ├── HomeViewModel.kt
│   │       │           │   ├── SearchViewModel.kt
│   │       │           │   ├── ProductViewModel.kt
│   │       │           │   ├── ChatViewModel.kt
│   │       │           │   └── WatchlistViewModel.kt
│   │       │           └── theme/
│   │       │               ├── Theme.kt
│   │       │               ├── Colors.kt
│   │       │               └── Typography.kt
│   │       ├── androidMain/
│   │       │   ├── AndroidManifest.xml
│   │       │   └── kotlin/
│   │       │       └── com/threeapps/getmystuff/
│   │       │           └── MainActivity.kt
│   │       ├── iosMain/
│   │       │   └── kotlin/
│   │       │       └── com/threeapps/getmystuff/
│   │       │           └── MainViewController.kt
│   │       └── desktopMain/
│   │           └── kotlin/
│   │               └── com/threeapps/getmystuff/
│   │                   └── Main.kt
│   └── iosApp/
│       ├── iosApp.xcodeproj/
│       └── iosApp/
│           ├── AppDelegate.swift
│           ├── ContentView.swift
│           └── Info.plist
│
├── app-groceries/
│   ├── build.gradle.kts
│   ├── composeApp/
│   │   ├── build.gradle.kts
│   │   └── src/
│   │       ├── commonMain/
│   │       │   └── kotlin/
│   │       │       └── com/threeapps/groceries/
│   │       │           ├── App.kt
│   │       │           ├── navigation/
│   │       │           │   └── NavGraph.kt
│   │       │           ├── screens/
│   │       │           │   ├── HomeScreen.kt
│   │       │           │   ├── SearchResultsScreen.kt
│   │       │           │   ├── ProductComparisonScreen.kt
│   │       │           │   ├── ShoppingListScreen.kt
│   │       │           │   ├── StoreLocatorScreen.kt
│   │       │           │   └── SettingsScreen.kt
│   │       │           ├── components/
│   │       │           │   ├── SearchBar.kt
│   │       │           │   ├── GroceryCard.kt
│   │       │           │   ├── UnitPriceDisplay.kt
│   │       │           │   ├── StoreLogo.kt
│   │       │           │   └── ShoppingListItem.kt
│   │       │           ├── viewmodels/
│   │       │           │   ├── HomeViewModel.kt
│   │       │           │   ├── SearchViewModel.kt
│   │       │           │   ├── ComparisonViewModel.kt
│   │       │           │   └── ShoppingListViewModel.kt
│   │       │           └── theme/
│   │       │               ├── Theme.kt
│   │       │               ├── Colors.kt
│   │       │               └── Typography.kt
│   │       ├── androidMain/
│   │       ├── iosMain/
│   │       └── desktopMain/
│   └── iosApp/
│
├── app-opennow/
│   ├── build.gradle.kts
│   ├── composeApp/
│   │   ├── build.gradle.kts
│   │   └── src/
│   │       ├── commonMain/
│   │       │   └── kotlin/
│   │       │       └── com/threeapps/opennow/
│   │       │           ├── App.kt
│   │       │           ├── navigation/
│   │       │           │   └── NavGraph.kt
│   │       │           ├── screens/
│   │       │           │   ├── MapScreen.kt
│   │       │           │   ├── ListScreen.kt
│   │       │           │   ├── StoreDetailScreen.kt
│   │       │           │   ├── FiltersScreen.kt
│   │       │           │   ├── FavoritesScreen.kt
│   │       │           │   └── SettingsScreen.kt
│   │       │           ├── components/
│   │       │           │   ├── MapView.kt
│   │       │           │   ├── StoreCard.kt
│   │       │           │   ├── OpenStatusBadge.kt
│   │       │           │   ├── CategoryChip.kt
│   │       │           │   └── HoursDisplay.kt
│   │       │           ├── viewmodels/
│   │       │           │   ├── MapViewModel.kt
│   │       │           │   ├── ListViewModel.kt
│   │       │           │   ├── StoreDetailViewModel.kt
│   │       │           │   └── FavoritesViewModel.kt
│   │       │           └── theme/
│   │       │               ├── Theme.kt
│   │       │               ├── Colors.kt
│   │       │               └── Typography.kt
│   │       ├── androidMain/
│   │       ├── iosMain/
│   │       └── desktopMain/
│   └── iosApp/
│
└── docker-compose.yml
```

---

## Technology Stack

| Component | Technology | Version |
|-----------|------------|---------|
| Language | Kotlin | 2.0.21 |
| Backend Framework | Ktor | 2.3.7 |
| Database | PostgreSQL | 15 |
| Cache | Redis | 7.x |
| ORM | Exposed | 0.45.0 |
| Mobile/Desktop UI | Compose Multiplatform | 1.6.0 |
| Network Client | Ktor Client | 2.3.7 |
| DI | Koin | 3.5.3 |
| Async | Kotlin Coroutines | 1.8.0 |
| Serialization | Kotlinx Serialization | 1.6.2 |
| Scraping | Jsoup | 1.17.2 |
| AI/LLM | Perplexity API + Gemini API | Latest |
| Maps | Google Maps SDK / Apple MapKit | - |
| Auth | JWT | 0.12.5 |
| Push | Firebase / APNs | - |
| Build | Gradle | 8.5 |

---

## Detailed Implementation

### File 1: settings.gradle.kts
```kotlin
rootProject.name = "3apps"

pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

include(":backend")
include(":shared")
include(":app-getmystuff:composeApp")
include(":app-groceries:composeApp")
include(":app-opennow:composeApp")
```

### File 2: build.gradle.kts (root)
```kotlin
plugins {
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.jetbrainsCompose) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlinSerialization) apply false
}

allprojects {
    group = "com.threeapps"
    version = "1.0.0"
}
```

### File 3: gradle.properties
```properties
kotlin.code.style=official
android.useAndroidX=true
android.nonTransitiveRClass=true

# Compose
org.jetbrains.compose.experimental.jscanvas.enabled=true
org.jetbrains.compose.experimental.macos.enabled=true
org.jetbrains.compose.experimental.uikit.enabled=true

# Kotlin
kotlin.mpp.stability.nowarn=true
kotlin.native.cacheKind=none

# Memory
org.gradle.jvmargs=-Xmx4096m -Dfile.encoding=UTF-8
```

### File 4: gradle/libs.versions.toml
```toml
[versions]
kotlin = "2.0.21"
compose = "1.6.0"
ktor = "2.3.7"
coroutines = "1.8.0"
serialization = "1.6.2"
koin = "3.5.3"
exposed = "0.45.0"
logback = "1.4.14"
jsoup = "1.17.2"
android-compileSdk = "34"
android-minSdk = "24"
android-targetSdk = "34"

[libraries]
# Ktor Server
ktor-server-core = { module = "io.ktor:ktor-server-core-jvm", version.ref = "ktor" }
ktor-server-netty = { module = "io.ktor:ktor-server-netty-jvm", version.ref = "ktor" }
ktor-server-content-negotiation = { module = "io.ktor:ktor-server-content-negotiation-jvm", version.ref = "ktor" }
ktor-server-auth = { module = "io.ktor:ktor-server-auth-jvm", version.ref = "ktor" }
ktor-server-auth-jwt = { module = "io.ktor:ktor-server-auth-jwt-jvm", version.ref = "ktor" }
ktor-serialization-json = { module = "io.ktor:ktor-serialization-kotlinx-json-jvm", version.ref = "ktor" }

# Ktor Client
ktor-client-core = { module = "io.ktor:ktor-client-core", version.ref = "ktor" }
ktor-client-cio = { module = "io.ktor:ktor-client-cio", version.ref = "ktor" }
ktor-client-content-negotiation = { module = "io.ktor:ktor-client-content-negotiation", version.ref = "ktor" }
ktor-client-darwin = { module = "io.ktor:ktor-client-darwin", version.ref = "ktor" }
ktor-client-android = { module = "io.ktor:ktor-client-android", version.ref = "ktor" }

# Database
exposed-core = { module = "org.jetbrains.exposed:exposed-core", version.ref = "exposed" }
exposed-dao = { module = "org.jetbrains.exposed:exposed-dao", version.ref = "exposed" }
exposed-jdbc = { module = "org.jetbrains.exposed:exposed-jdbc", version.ref = "exposed" }
postgresql = { module = "org.postgresql:postgresql", version = "42.7.1" }
hikari = { module = "com.zaxxer:HikariCP", version = "5.1.0" }

# Kotlin
kotlinx-coroutines-core = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-core", version.ref = "coroutines" }
kotlinx-serialization-json = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "serialization" }
kotlinx-datetime = { module = "org.jetbrains.kotlinx:kotlinx-datetime", version = "0.5.0" }

# DI
koin-core = { module = "io.insert-koin:koin-core", version.ref = "koin" }
koin-ktor = { module = "io.insert-koin:koin-ktor", version.ref = "koin" }
koin-compose = { module = "io.insert-koin:koin-compose", version.ref = "koin" }

# Scraping
jsoup = { module = "org.jsoup:jsoup", version.ref = "jsoup" }

# Logging
logback = { module = "ch.qos.logback:logback-classic", version.ref = "logback" }

[plugins]
kotlinJvm = { id = "org.jetbrains.kotlin.jvm", version.ref = "kotlin" }
kotlinMultiplatform = { id = "org.jetbrains.kotlin.multiplatform", version.ref = "kotlin" }
kotlinSerialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
jetbrainsCompose = { id = "org.jetbrains.compose", version.ref = "compose" }
compose-compiler = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
androidApplication = { id = "com.android.application", version = "8.2.2" }
androidLibrary = { id = "com.android.library", version = "8.2.2" }
```

### File 5: backend/build.gradle.kts
```kotlin
plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinSerialization)
    application
}

application {
    mainClass.set("com.threeapps.backend.ApplicationKt")
}

dependencies {
    // Ktor Server
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.auth)
    implementation(libs.ktor.server.auth.jwt)
    implementation(libs.ktor.serialization.json)

    // Ktor Client (for scraping and API calls)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.content.negotiation)

    // Database
    implementation(libs.exposed.core)
    implementation(libs.exposed.dao)
    implementation(libs.exposed.jdbc)
    implementation(libs.postgresql)
    implementation(libs.hikari)

    // Kotlin
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.datetime)

    // DI
    implementation(libs.koin.core)
    implementation(libs.koin.ktor)

    // Scraping
    implementation(libs.jsoup)

    // Logging
    implementation(libs.logback)
}
```

### File 6: backend/src/main/kotlin/com/threeapps/backend/Application.kt
```kotlin
package com.threeapps.backend

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import org.koin.ktor.plugin.Koin
import com.threeapps.backend.config.configureDatabase
import com.threeapps.backend.config.configureKoin
import com.threeapps.backend.routes.*

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        configurePlugins()
        configureRoutes()
    }.start(wait = true)
}

fun Application.configurePlugins() {
    install(ContentNegotiation) {
        json()
    }
    install(Koin) {
        modules(configureKoin())
    }
    configureDatabase()
}

fun Application.configureRoutes() {
    authRoutes()
    productRoutes()
    groceryRoutes()
    locationRoutes()
    aiRoutes()
}
```

### File 7: backend/src/main/kotlin/com/threeapps/backend/services/ai/AIService.kt
```kotlin
package com.threeapps.backend.services.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AIService(
    private val perplexityClient: PerplexityClient,
    private val geminiClient: GeminiClient
) {
    suspend fun processQuery(query: String, context: QueryContext): AIResponse {
        return withContext(Dispatchers.IO) {
            try {
                // Primary: Perplexity for search-augmented responses
                perplexityClient.chat(query, context)
            } catch (e: Exception) {
                // Fallback: Gemini
                geminiClient.generate(query, context)
            }
        }
    }

    suspend fun extractProductIntent(naturalLanguageQuery: String): ProductSearchIntent {
        val prompt = """
            Extract product search parameters from this query: "$naturalLanguageQuery"
            Return JSON with: productName, maxPrice, condition (new/used/refurbished), category
        """.trimIndent()

        val response = processQuery(prompt, QueryContext.PRODUCT_EXTRACTION)
        return parseProductIntent(response)
    }

    suspend fun predictPrice(productId: String, priceHistory: List<PricePoint>): PricePrediction {
        // ML-based price prediction logic
        // Uses historical data to predict future prices
    }
}

data class AIResponse(
    val text: String,
    val sources: List<String> = emptyList(),
    val confidence: Float = 0f
)

data class ProductSearchIntent(
    val productName: String,
    val maxPrice: Double?,
    val condition: String?,
    val category: String?
)
```

### File 8: backend/src/main/kotlin/com/threeapps/backend/services/scraping/WillhabenScraper.kt
```kotlin
package com.threeapps.backend.services.scraping

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.threeapps.backend.models.Product

class WillhabenScraper : Scraper {
    private val baseUrl = "https://www.willhaben.at"

    override suspend fun search(query: String, maxResults: Int): List<Product> {
        return withContext(Dispatchers.IO) {
            val searchUrl = "$baseUrl/iad/kaufen-und-verkaufen/marktplatz?keyword=$query"
            val document = Jsoup.connect(searchUrl)
                .userAgent("Mozilla/5.0")
                .timeout(10000)
                .get()

            parseSearchResults(document).take(maxResults)
        }
    }

    private fun parseSearchResults(document: Document): List<Product> {
        return document.select("[data-testid='ad-list-item']").map { element ->
            Product(
                id = element.attr("id"),
                title = element.select("[data-testid='ad-title']").text(),
                price = parsePrice(element.select("[data-testid='ad-price']").text()),
                imageUrl = element.select("img").attr("src"),
                url = baseUrl + element.select("a").attr("href"),
                source = "willhaben",
                condition = detectCondition(element.text())
            )
        }
    }

    private fun parsePrice(priceText: String): Double {
        return priceText.replace("[^0-9,.]".toRegex(), "")
            .replace(",", ".")
            .toDoubleOrNull() ?: 0.0
    }

    private fun detectCondition(text: String): String {
        return when {
            text.contains("neu", ignoreCase = true) -> "new"
            text.contains("gebraucht", ignoreCase = true) -> "used"
            else -> "unknown"
        }
    }
}
```

### File 9: shared/build.gradle.kts
```kotlin
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.androidLibrary)
}

kotlin {
    androidTarget {
        compilations.all {
            kotlinOptions {
                jvmTarget = "17"
            }
        }
    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach {
        it.binaries.framework {
            baseName = "shared"
            isStatic = true
        }
    }

    jvm("desktop")

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.content.negotiation)
                implementation(libs.ktor.serialization.json)
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.serialization.json)
                implementation(libs.kotlinx.datetime)
                implementation(libs.koin.core)
            }
        }

        val androidMain by getting {
            dependencies {
                implementation(libs.ktor.client.android)
            }
        }

        val iosMain by creating {
            dependsOn(commonMain)
            dependencies {
                implementation(libs.ktor.client.darwin)
            }
        }

        val desktopMain by getting {
            dependencies {
                implementation(libs.ktor.client.cio)
            }
        }
    }
}

android {
    namespace = "com.threeapps.shared"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
}
```

### File 10: shared/src/commonMain/kotlin/com/threeapps/shared/models/Product.kt
```kotlin
package com.threeapps.shared.models

import kotlinx.serialization.Serializable
import kotlinx.datetime.Instant

@Serializable
data class Product(
    val id: String,
    val title: String,
    val description: String? = null,
    val price: Double,
    val currency: String = "EUR",
    val imageUrl: String? = null,
    val url: String,
    val source: ProductSource,
    val condition: ProductCondition,
    val seller: String? = null,
    val location: String? = null,
    val lastUpdated: Instant,
    val priceHistory: List<PricePoint> = emptyList()
)

@Serializable
enum class ProductSource {
    WILLHABEN, AMAZON, GEIZHALS, IDEALO, REFURBED, EBAY
}

@Serializable
enum class ProductCondition {
    NEW, USED, REFURBISHED, UNKNOWN
}

@Serializable
data class PricePoint(
    val price: Double,
    val timestamp: Instant
)
```

### File 11: shared/src/commonMain/kotlin/com/threeapps/shared/models/GroceryItem.kt
```kotlin
package com.threeapps.shared.models

import kotlinx.serialization.Serializable

@Serializable
data class GroceryItem(
    val id: String,
    val name: String,
    val brand: String? = null,
    val price: Double,
    val currency: String = "EUR",
    val quantity: Double,
    val unit: GroceryUnit,
    val pricePerUnit: Double, // Calculated: price per kg/liter
    val imageUrl: String? = null,
    val store: GroceryStore,
    val category: String,
    val isOrganic: Boolean = false,
    val isOnSale: Boolean = false,
    val originalPrice: Double? = null
)

@Serializable
enum class GroceryUnit {
    KG, G, L, ML, PIECE, PACK
}

@Serializable
enum class GroceryStore {
    BILLA, BILLA_PLUS, SPAR, INTERSPAR, HOFER, LIDL, PENNY, UNIMARKT, MPREIS
}

fun GroceryItem.calculatePricePerKg(): Double {
    return when (unit) {
        GroceryUnit.KG -> price / quantity
        GroceryUnit.G -> (price / quantity) * 1000
        else -> pricePerUnit
    }
}
```

### File 12: app-getmystuff/composeApp/src/commonMain/kotlin/com/threeapps/getmystuff/screens/HomeScreen.kt
```kotlin
package com.threeapps.getmystuff.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.threeapps.getmystuff.components.SearchBar
import com.threeapps.getmystuff.components.ProductCard
import com.threeapps.getmystuff.viewmodels.HomeViewModel
import org.koin.compose.koinInject

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinInject(),
    onProductClick: (String) -> Unit,
    onChatClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onChatClick) {
                Icon(Icons.Default.Chat, "AI Chat")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Get My Stuff",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            SearchBar(
                query = uiState.searchQuery,
                onQueryChange = viewModel::updateSearchQuery,
                onSearch = viewModel::search,
                placeholder = "Search products across all stores..."
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            if (uiState.recentSearches.isNotEmpty()) {
                Text(
                    text = "Recent Searches",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn {
                    items(uiState.recentSearches) { search ->
                        RecentSearchItem(
                            search = search,
                            onClick = { viewModel.search(search) }
                        )
                    }
                }
            }

            if (uiState.watchlistItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Watchlist Updates",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn {
                    items(uiState.watchlistItems) { product ->
                        ProductCard(
                            product = product,
                            onClick = { onProductClick(product.id) }
                        )
                    }
                }
            }
        }
    }
}
```

### File 13: app-getmystuff/composeApp/src/commonMain/kotlin/com/threeapps/getmystuff/screens/ChatScreen.kt
```kotlin
package com.threeapps.getmystuff.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.threeapps.getmystuff.components.AIMessageBubble
import com.threeapps.getmystuff.components.UserMessageBubble
import com.threeapps.getmystuff.components.ProductSuggestionCard
import com.threeapps.getmystuff.viewmodels.ChatViewModel
import org.koin.compose.koinInject

@Composable
fun ChatScreen(
    viewModel: ChatViewModel = koinInject(),
    onProductClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Shopping Assistant") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Chat messages
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.messages) { message ->
                    when (message) {
                        is ChatMessage.User -> UserMessageBubble(message.text)
                        is ChatMessage.AI -> AIMessageBubble(
                            text = message.text,
                            products = message.suggestedProducts,
                            onProductClick = onProductClick
                        )
                    }
                }

                if (uiState.isTyping) {
                    item {
                        TypingIndicator()
                    }
                }
            }

            // Input field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ask me to find products...") },
                    maxLines = 3
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            viewModel.sendMessage(inputText)
                            inputText = ""
                        }
                    }
                ) {
                    Icon(Icons.Default.Send, "Send")
                }
            }
        }
    }
}

@Composable
private fun TypingIndicator() {
    Row(
        modifier = Modifier.padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(3) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                modifier = Modifier.size(8.dp)
            ) {}
        }
    }
}
```

### File 14: docker-compose.yml
```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    container_name: threeapps-postgres
    environment:
      POSTGRES_USER: threeapps
      POSTGRES_PASSWORD: ${DB_PASSWORD:-devpassword}
      POSTGRES_DB: threeapps
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U threeapps"]
      interval: 10s
      timeout: 5s
      retries: 5

  redis:
    image: redis:7-alpine
    container_name: threeapps-redis
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5

  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    container_name: threeapps-backend
    environment:
      DB_HOST: postgres
      DB_PORT: 5432
      DB_NAME: threeapps
      DB_USER: threeapps
      DB_PASSWORD: ${DB_PASSWORD:-devpassword}
      REDIS_HOST: redis
      REDIS_PORT: 6379
      PERPLEXITY_API_KEY: ${PERPLEXITY_API_KEY}
      GEMINI_API_KEY: ${GEMINI_API_KEY}
      JWT_SECRET: ${JWT_SECRET:-devsecret}
    ports:
      - "8080:8080"
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy

volumes:
  postgres_data:
  redis_data:
```

---

## App 1: Get-my-stuff - Complete Feature Specification

### Data Sources
| Source | Method | API Available | Rate Limits |
|--------|--------|---------------|-------------|
| willhaben.at | Scraping | No public API | ~100 req/min |
| amazon.at/de | Amazon PA-API | Yes (paid) | 8,640/day |
| geizhals.at | Scraping | No public API | ~60 req/min |
| idealo.at | Scraping/API | Partner API | Varies |
| refurbed.at/de | Scraping | No public API | ~60 req/min |
| ebay.at | eBay Browse API | Yes (free tier) | 5,000/day |

### AI Features (Perplexity + Gemini)
1. **Natural Language Search**: "Find me a MacBook Pro under €800 in good condition"
2. **Smart Matching**: Filters out accessories, finds exact products
3. **Price Prediction**: Historical analysis to predict future prices
4. **Conversational Agent**: Full chat interface for complex queries
5. **Deal Alerts**: Push notifications for price drops

### Screens
1. **Home**: Search bar, recent searches, watchlist updates
2. **Search Results**: Unified list from all sources, filters, sorting
3. **Product Detail**: Price history chart, predictions, similar items
4. **Chat**: AI conversation interface with product suggestions
5. **Watchlist**: Tracked items with price alerts
6. **Settings**: Notification preferences, source selection

---

## App 2: Get-my-groceries - Complete Feature Specification

### Data Sources (Austrian Grocers)
| Store | Method | Update Frequency |
|-------|--------|------------------|
| Billa/Billa Plus | API/Scraping | Daily |
| Spar/Interspar | API/Scraping | Daily |
| Hofer (Aldi) | Scraping | Weekly |
| Lidl | Scraping | Weekly |
| Penny | Scraping | Weekly |
| Unimarkt | Scraping | Daily |
| MPreis | Scraping | Daily |

### Core Features
1. **Product Search**: "Kartoffeln" → all potato products from all stores
2. **Unit Price Calculator**: Price per kg, per liter, per piece
3. **Smart Filters**: Weight range (<5kg), organic only, specific brands
4. **Price Comparison**: Side-by-side store comparison
5. **Shopping List**: Aggregate list, optimize for single or multiple stores

### Screens
1. **Home**: Categories grid, search, current deals
2. **Search Results**: Sortable by unit price, distance, store
3. **Product Comparison**: Side-by-side view
4. **Shopping List**: Editable list with total, store optimization
5. **Store Locator**: Nearby stores with prices
6. **Settings**: Preferred stores, dietary preferences

---

## App 3: Open-now - Complete Feature Specification

### Data Sources
| Source | Use Case |
|--------|----------|
| Google Places API | Primary business hours, location |
| Apple MapKit | iOS-specific enhancements |
| Store Websites | Direct scraping for accuracy |
| OpenStreetMap | Backup/verification |

### Categories
- Supermärkte (Groceries)
- Baumärkte (Hardware)
- Fast Food
- Trafiken (Tobacco)
- Apotheken (Pharmacies)
- Tankstellen (Gas Stations)
- Restaurants
- Cafés

### Features
1. **Real-time Status**: Open/Closed/Closing Soon (within 30 min)
2. **Map View**: Pins colored by status
3. **List View**: Sortable by distance, closing time
4. **Filters**: Category, distance radius, rating
5. **Favorites**: Quick access
6. **Special Hours**: Holiday schedules, Sunday openings

### Screens
1. **Map View**: Default, shows all nearby businesses
2. **List View**: Alternative scrollable list
3. **Store Detail**: Hours, contact, directions
4. **Filters**: Category and radius selection
5. **Favorites**: Saved locations
6. **Settings**: Default view, notification preferences

---

## Implementation Phases (Detailed)

### Phase 1: Foundation (~Files: 25)
- [x] Project structure and Gradle configuration
- [ ] Backend skeleton with Ktor
- [ ] Database setup (PostgreSQL + migrations)
- [ ] Redis caching layer
- [ ] Shared KMP module with data models
- [ ] Network client configuration
- [ ] Basic authentication (JWT)

### Phase 2: Get-my-stuff MVP (~Files: 40)
- [ ] Willhaben scraper
- [ ] Geizhals scraper
- [ ] Amazon API integration
- [ ] Search aggregation service
- [ ] Android app with basic UI
- [ ] iOS app configuration
- [ ] Desktop app configuration

### Phase 3: AI Integration (~Files: 15)
- [ ] Perplexity client
- [ ] Gemini client (fallback)
- [ ] Natural language query processor
- [ ] Chat interface
- [ ] Price prediction model

### Phase 4: Get-my-groceries (~Files: 35)
- [ ] Billa scraper
- [ ] Spar scraper
- [ ] Hofer scraper
- [ ] Lidl scraper
- [ ] Unit price calculation
- [ ] Shopping list feature
- [ ] App UI

### Phase 5: Open-now (~Files: 30)
- [ ] Google Places integration
- [ ] Location services
- [ ] Map component
- [ ] Real-time status calculation
- [ ] App UI

### Phase 6: Polish & Launch (~Files: 20)
- [ ] Push notifications (Firebase + APNs)
- [ ] Price alerts
- [ ] Performance optimization
- [ ] App Store assets
- [ ] Play Store assets
- [ ] Desktop distributions

---

## API Endpoints (Backend)

### Authentication
```
POST /api/v1/auth/register
POST /api/v1/auth/login
POST /api/v1/auth/refresh
```

### Products (Get-my-stuff)
```
GET  /api/v1/products/search?q={query}&source={source}&maxPrice={price}
GET  /api/v1/products/{id}
GET  /api/v1/products/{id}/history
POST /api/v1/products/watchlist
GET  /api/v1/products/watchlist
DELETE /api/v1/products/watchlist/{id}
```

### AI
```
POST /api/v1/ai/chat
POST /api/v1/ai/extract-intent
GET  /api/v1/ai/price-prediction/{productId}
```

### Groceries (Get-my-groceries)
```
GET  /api/v1/groceries/search?q={query}&store={store}&maxPricePerKg={price}
GET  /api/v1/groceries/{id}
GET  /api/v1/groceries/categories
POST /api/v1/groceries/shopping-list
GET  /api/v1/groceries/shopping-list
PUT  /api/v1/groceries/shopping-list
```

### Locations (Open-now)
```
GET  /api/v1/locations/nearby?lat={lat}&lng={lng}&radius={meters}&category={cat}
GET  /api/v1/locations/{id}
GET  /api/v1/locations/categories
POST /api/v1/locations/favorites
GET  /api/v1/locations/favorites
```

---

## Required API Keys & Services

| Service | Purpose | Cost |
|---------|---------|------|
| Perplexity API | AI primary | Pay per use |
| Google Gemini API | AI fallback | Free tier available |
| Amazon PA-API | Product data | Free with Associates |
| eBay Browse API | Product data | Free tier |
| Google Places API | Location data | $17/1000 requests |
| Firebase | Push (Android) | Free tier |
| Apple Developer | iOS + APNs | $99/year |

---

## Verification Plan

1. **Backend**:
   - `./gradlew :backend:run`
   - Test with Postman/curl
   - Verify scraping accuracy

2. **Android**:
   - Run on emulator (API 34)
   - Test search flow end-to-end

3. **iOS**:
   - Build with Xcode
   - Run on simulator (iPhone 15)

4. **Desktop**:
   - `./gradlew :app-getmystuff:composeApp:run`
   - Test on macOS, Windows, Linux

5. **Integration**:
   - Full flow: search → results → detail → watchlist
   - AI chat: natural query → products

---

## Notes & Considerations

- **Scraping**: May require proxy rotation for willhaben/geizhals
- **Amazon API**: Requires Amazon Associates account
- **Rate Limiting**: Implement caching and request queuing
- **GDPR**: User data storage must comply with EU regulations
- **Austrian Market**: Consider German language support throughout
- **Offline**: Online-only as per requirements, but cache recent results

---

**Status: Ready for implementation on your go.**
