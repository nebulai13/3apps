# 3 Apps - Austrian Shopping & Discovery Platform

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-purple.svg)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose-1.6.0-blue.svg)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![Ktor](https://img.shields.io/badge/Ktor-2.3.7-orange.svg)](https://ktor.io)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

A **Kotlin Multiplatform** project containing 3 cross-platform apps (Android, iOS, Windows, macOS, Linux) with a centralized Ktor backend. Built specifically for the Austrian market.

---

## 📱 Apps Overview

### 1. 🛒 Get My Stuff
**AI-powered product finder** across Austrian & EU marketplaces

| Marketplace | Type | Features |
|-------------|------|----------|
| Willhaben.at | Used & New | Austria's largest marketplace |
| Amazon.de/at | New & Refurbished | Prime deals, certified refurbished |
| Geizhals.at | Price Comparison | Best new product prices |
| Idealo.at | Price Comparison | EU-wide price tracking |
| Refurbed.at | Refurbished | Certified refurbished devices |
| eBay.at | Used & New | Auctions and Buy Now |

**Key Features:**
- 🤖 **AI-Powered Search** - Natural language queries ("Find me a cheap iPhone under €500")
- 📊 **Price History** - Track price trends over time
- 🔔 **Price Alerts** - Get notified when prices drop
- 💬 **AI Chat Assistant** - Conversational shopping help (Perplexity + Gemini)
- ⭐ **Watchlist** - Save items to track

---

### 2. 🥦 Get My Groceries
**Austrian grocery price comparison** across major supermarkets

| Store | Coverage | Specialties |
|-------|----------|-------------|
| Billa | Nationwide | Premium selection, Billa Plus |
| Spar | Nationwide | S-Budget, Spar Natur |
| Hofer | Nationwide | Discount, weekly specials |
| Lidl | Nationwide | Discount, European brands |

**Key Features:**
- 💰 **Price per Unit** - Compare €/kg, €/l across stores
- 🏷️ **Sale Tracker** - Find current promotions
- 📝 **Shopping List** - Plan your shopping
- 🏆 **Best Value** - Automatic best deal recommendations
- 📍 **Store Locator** - Find nearest store

---

### 3. 📍 Open Now
**Location-based "what's open" finder** for Austria

**Categories:**
| Category | Examples |
|----------|----------|
| 🛒 Grocery | Billa, Spar, Hofer, Lidl |
| 🔧 Hardware | OBI, Bauhaus, Hornbach |
| 🍔 Fast Food | McDonald's, Burger King |
| 🚬 Tobacco | Trafik shops |
| 💊 Pharmacy | Apotheke |
| ⛽ Gas Station | OMV, BP, Shell |
| 🍽️ Restaurant | All restaurants |
| ☕ Cafe | Coffee shops |
| 🥐 Bakery | Bakeries |

**Key Features:**
- 🗺️ **Map View** - Visual nearby locations
- 📋 **List View** - Sortable by distance
- ⏰ **Real-time Status** - Open/Closed/Closing Soon
- 🔍 **Category Filters** - Filter by business type
- ⭐ **Favorites** - Save frequently visited places

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                     BACKEND (Ktor/Kotlin)                       │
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

## 🛠️ Tech Stack

| Layer | Technology | Version |
|-------|------------|---------|
| **Language** | Kotlin | 2.0.21 |
| **Backend** | Ktor | 2.3.7 |
| **Database** | PostgreSQL | 15 |
| **Cache** | Redis | 7.x |
| **ORM** | Exposed | 0.45.0 |
| **UI Framework** | Compose Multiplatform | 1.6.0 |
| **Network** | Ktor Client | 2.3.7 |
| **DI** | Koin | 3.5.3 |
| **Async** | Kotlin Coroutines | 1.8.0 |
| **Serialization** | Kotlinx Serialization | 1.6.2 |
| **Scraping** | Jsoup | 1.17.2 |
| **AI Primary** | Perplexity API | Latest |
| **AI Fallback** | Google Gemini | Latest |
| **Maps** | Google Places API | Latest |

---

## 📁 Project Structure

```
3apps/
├── backend/                          # Ktor Backend Server
│   ├── src/main/kotlin/
│   │   └── com/threeapps/backend/
│   │       ├── Application.kt        # Entry point
│   │       ├── config/               # Database, Koin config
│   │       ├── routes/               # API endpoints
│   │       ├── services/
│   │       │   ├── scraping/         # Web scrapers
│   │       │   ├── api/              # External API clients
│   │       │   └── ai/               # AI services
│   │       ├── models/               # Database models
│   │       └── repositories/         # Data access
│   └── Dockerfile
│
├── shared/                           # Kotlin Multiplatform Shared Module
│   └── src/
│       ├── commonMain/               # Shared code
│       │   └── kotlin/.../shared/
│       │       ├── models/           # Data models
│       │       ├── network/          # API clients
│       │       ├── repositories/     # Repositories
│       │       ├── usecases/         # Business logic
│       │       └── utils/            # Utilities
│       ├── androidMain/              # Android-specific
│       ├── iosMain/                  # iOS-specific
│       └── desktopMain/              # Desktop-specific
│
├── app-getmystuff/                   # Get My Stuff App
│   └── composeApp/src/
│       ├── commonMain/               # Shared UI
│       │   └── kotlin/.../getmystuff/
│       │       ├── App.kt
│       │       ├── navigation/
│       │       ├── screens/
│       │       ├── components/
│       │       ├── viewmodels/
│       │       └── theme/
│       ├── androidMain/              # Android entry
│       ├── iosMain/                  # iOS entry
│       └── desktopMain/              # Desktop entry
│
├── app-groceries/                    # Get My Groceries App
│   └── composeApp/src/               # Same structure as above
│
├── app-opennow/                      # Open Now App
│   └── composeApp/src/               # Same structure as above
│
├── gradle/
│   └── libs.versions.toml            # Version catalog
├── build.gradle.kts                  # Root build config
├── settings.gradle.kts               # Module settings
├── docker-compose.yml                # Docker setup
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

| Requirement | Version | Required For |
|-------------|---------|--------------|
| JDK | 17+ | All builds |
| Android Studio | Latest | Android builds |
| Xcode | 15+ | iOS builds |
| Docker | Latest | Backend |
| CocoaPods | Latest | iOS dependencies |

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/3apps.git
cd 3apps
```

### 2. Configure Environment Variables

Create a `.env` file in the root directory:

```env
# AI Services
PERPLEXITY_API_KEY=pplx-xxxxxxxxxxxxxxxxxxxx
GEMINI_API_KEY=AIzaxxxxxxxxxxxxxxxxxxxxxxx

# Google Services
GOOGLE_PLACES_API_KEY=AIzaxxxxxxxxxxxxxxxxxxxxxxx

# Database (optional - defaults provided)
DATABASE_URL=jdbc:postgresql://localhost:5432/threeapps
DATABASE_USER=postgres
DATABASE_PASSWORD=postgres
```

### 3. Start the Backend

```bash
# Start all services (PostgreSQL, Redis, Backend)
docker-compose up -d

# View logs
docker-compose logs -f backend

# Stop services
docker-compose down
```

The API will be available at `http://localhost:8080`

### 4. Build & Run Apps

#### Android
```bash
# Build debug APK
./gradlew :app-getmystuff:composeApp:assembleDebug
./gradlew :app-groceries:composeApp:assembleDebug
./gradlew :app-opennow:composeApp:assembleDebug

# Install on connected device
./gradlew :app-getmystuff:composeApp:installDebug
```

#### Desktop (Windows/macOS/Linux)
```bash
# Run directly
./gradlew :app-getmystuff:composeApp:run
./gradlew :app-groceries:composeApp:run
./gradlew :app-opennow:composeApp:run

# Create distribution
./gradlew :app-getmystuff:composeApp:packageDistributionForCurrentOS
```

#### iOS
```bash
# Generate Xcode project
./gradlew :shared:generateDummyFramework

# Then open in Xcode
open app-getmystuff/iosApp/iosApp.xcworkspace
```

---

## 📡 API Documentation

### Base URL
```
Production: https://api.threeapps.com
Development: http://localhost:8080
```

### Authentication
```http
POST /api/auth/register
POST /api/auth/login
```

### Products API (Get My Stuff)

#### Search Products
```http
POST /api/products/search
Content-Type: application/json

{
  "query": "iPhone 15",
  "maxPrice": 800,
  "minPrice": 400,
  "condition": "used",           // new, used, refurbished
  "sources": ["willhaben", "ebay"],
  "sortBy": "price_asc",         // price_asc, price_desc, relevance
  "limit": 50
}
```

#### Natural Language Search
```http
POST /api/products/search/natural
Content-Type: application/json

{
  "query": "Find me a cheap refurbished MacBook under 700 euros"
}
```

#### Get Product Details
```http
GET /api/products/{id}
```

#### Get Price History
```http
GET /api/products/{id}/price-history
```

### Groceries API (Get My Groceries)

#### Search Groceries
```http
POST /api/groceries/search
Content-Type: application/json

{
  "query": "Kartoffeln",
  "maxPricePerUnit": 2.0,
  "unit": "kg",
  "stores": ["billa", "hofer"],
  "onSaleOnly": false,
  "sortBy": "price_per_unit_asc",
  "limit": 50
}
```

#### Compare Product Across Stores
```http
GET /api/groceries/compare?product=Milch
```

#### List Stores
```http
GET /api/groceries/stores
```

### Locations API (Open Now)

#### Search Nearby Locations
```http
POST /api/locations/search
Content-Type: application/json

{
  "latitude": 48.2082,
  "longitude": 16.3738,
  "radiusMeters": 5000,
  "categories": ["grocery", "pharmacy"],
  "openNow": true,
  "limit": 50
}
```

#### Get Categories
```http
GET /api/locations/categories
```

#### Get Location Details
```http
GET /api/locations/{id}
```

### AI Chat API

#### Chat with Assistant
```http
POST /api/ai/chat
Content-Type: application/json

{
  "message": "What's the best deal on a PS5 right now?",
  "context": "getmystuff",      // getmystuff, groceries, opennow
  "conversationId": "optional-uuid"
}
```

**Response:**
```json
{
  "message": "I found several PS5 options...",
  "sources": ["willhaben.at", "geizhals.at"],
  "suggestedActions": [
    {
      "type": "search",
      "label": "Search PS5",
      "parameters": { "query": "PlayStation 5" }
    }
  ]
}
```

---

## 🧪 Testing

```bash
# Run all tests
./gradlew test

# Run backend tests
./gradlew :backend:test

# Run shared module tests
./gradlew :shared:allTests

# Run with coverage
./gradlew koverReport
```

---

## 🚢 Deployment

### Backend (Docker)

```bash
# Build image
docker build -t threeapps-backend ./backend

# Push to registry
docker tag threeapps-backend your-registry/threeapps-backend:latest
docker push your-registry/threeapps-backend:latest
```

### Android (Play Store)

```bash
# Build release APK
./gradlew :app-getmystuff:composeApp:assembleRelease

# Build App Bundle
./gradlew :app-getmystuff:composeApp:bundleRelease
```

### iOS (App Store)

Archive and upload via Xcode or fastlane.

### Desktop

```bash
# Create installers
./gradlew :app-getmystuff:composeApp:packageDmg      # macOS
./gradlew :app-getmystuff:composeApp:packageMsi      # Windows
./gradlew :app-getmystuff:composeApp:packageDeb      # Linux
```

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 📚 Documentation

| Document | Description |
|----------|-------------|
| [API Reference](docs/API.md) | Complete REST API documentation |
| [Architecture](docs/ARCHITECTURE.md) | System design & technical overview |
| [Development Guide](docs/DEVELOPMENT.md) | Setup, workflows, debugging |
| [Deployment Guide](docs/DEPLOYMENT.md) | Production deployment instructions |

---

## 🙏 Acknowledgments

- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html)
- [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/)
- [Ktor](https://ktor.io/)
- [Perplexity AI](https://www.perplexity.ai/)
- [Google Gemini](https://ai.google.dev/)

---

**Made with ❤️ for Austria 🇦🇹**
