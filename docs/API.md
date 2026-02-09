# Backend API Reference

Complete API documentation for the 3 Apps backend server.

## Base Information

| Property | Value |
|----------|-------|
| Base URL (Production) | `https://api.threeapps.com` |
| Base URL (Development) | `http://localhost:8080` |
| Content-Type | `application/json` |
| Authentication | JWT Bearer Token |

---

## Authentication

### Register User

```http
POST /api/auth/register
```

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "securepassword123",
  "name": "John Doe"
}
```

**Response (201 Created):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "user@example.com"
}
```

**Errors:**
- `400 Bad Request` - Invalid email format or password too short
- `409 Conflict` - Email already registered

---

### Login

```http
POST /api/auth/login
```

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "securepassword123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "email": "user@example.com"
}
```

**Errors:**
- `401 Unauthorized` - Invalid credentials

---

## Products API

### Search Products

Search for products across all supported marketplaces.

```http
POST /api/products/search
```

**Request Body:**
```json
{
  "query": "iPhone 15 Pro",
  "maxPrice": 1000.00,
  "minPrice": 500.00,
  "condition": "used",
  "sources": ["willhaben", "amazon", "ebay"],
  "sortBy": "price_asc",
  "limit": 50
}
```

**Parameters:**

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `query` | string | Yes | Search query |
| `maxPrice` | number | No | Maximum price filter |
| `minPrice` | number | No | Minimum price filter |
| `condition` | string | No | `new`, `used`, or `refurbished` |
| `sources` | array | No | Filter by marketplace |
| `sortBy` | string | No | `price_asc`, `price_desc`, `relevance` |
| `limit` | integer | No | Max results (default: 50) |

**Available Sources:**
- `willhaben` - Willhaben.at
- `amazon` - Amazon.de/at
- `geizhals` - Geizhals.at
- `idealo` - Idealo.at
- `refurbed` - Refurbed.at
- `ebay` - eBay.at

**Response (200 OK):**
```json
{
  "query": "iPhone 15 Pro",
  "totalResults": 127,
  "products": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "title": "iPhone 15 Pro 256GB - Excellent Condition",
      "description": "Used for 3 months, like new condition",
      "price": 899.99,
      "currency": "EUR",
      "imageUrl": "https://example.com/image.jpg",
      "url": "https://willhaben.at/ad/12345",
      "source": "willhaben",
      "condition": "used",
      "location": "Vienna, Austria"
    }
  ]
}
```

---

### Natural Language Search

AI-powered search using natural language queries.

```http
POST /api/products/search/natural
```

**Request Body:**
```json
{
  "query": "Find me a cheap refurbished MacBook under 700 euros"
}
```

**Response (200 OK):**
Same as regular search response. The AI extracts:
- Product name: "MacBook"
- Max price: 700
- Condition: "refurbished"

---

### Get Product Details

```http
GET /api/products/{id}
```

**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "title": "iPhone 15 Pro 256GB",
  "description": "Full description...",
  "price": 899.99,
  "currency": "EUR",
  "imageUrl": "https://example.com/image.jpg",
  "url": "https://willhaben.at/ad/12345",
  "source": "willhaben",
  "condition": "used",
  "location": "Vienna, Austria"
}
```

**Errors:**
- `404 Not Found` - Product not found

---

### Get Price History

```http
GET /api/products/{id}/price-history
```

**Response (200 OK):**
```json
[
  {
    "price": 999.99,
    "timestamp": 1704067200000
  },
  {
    "price": 949.99,
    "timestamp": 1704672000000
  },
  {
    "price": 899.99,
    "timestamp": 1705276800000
  }
]
```

---

## Groceries API

### Search Groceries

```http
POST /api/groceries/search
```

**Request Body:**
```json
{
  "query": "Kartoffeln",
  "maxPricePerUnit": 2.00,
  "minQuantity": 1.0,
  "maxQuantity": 5.0,
  "unit": "kg",
  "stores": ["billa", "hofer"],
  "onSaleOnly": false,
  "sortBy": "price_per_unit_asc",
  "limit": 50
}
```

**Parameters:**

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `query` | string | Yes | Search query |
| `maxPricePerUnit` | number | No | Max €/kg or €/l |
| `minQuantity` | number | No | Minimum quantity |
| `maxQuantity` | number | No | Maximum quantity |
| `unit` | string | No | `kg`, `l`, or `piece` |
| `stores` | array | No | Filter by store |
| `onSaleOnly` | boolean | No | Only show sale items |
| `sortBy` | string | No | `price_asc`, `price_desc`, `price_per_unit_asc` |
| `limit` | integer | No | Max results (default: 50) |

**Available Stores:**
- `billa` - Billa / Billa Plus
- `spar` - Spar / Interspar
- `hofer` - Hofer (Aldi Süd)
- `lidl` - Lidl

**Response (200 OK):**
```json
{
  "query": "Kartoffeln",
  "totalResults": 24,
  "items": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "name": "Kartoffeln festkochend 2.5kg",
      "brand": "Eigenmarke",
      "price": 2.99,
      "pricePerUnit": 1.20,
      "unit": "kg",
      "quantity": 2.5,
      "imageUrl": "https://example.com/image.jpg",
      "url": "https://shop.billa.at/item/12345",
      "store": "billa",
      "isOnSale": true,
      "originalPrice": 3.49
    }
  ],
  "bestPricePerUnit": { /* item with lowest €/kg */ },
  "cheapestOverall": { /* item with lowest total price */ }
}
```

---

### Compare Product Across Stores

```http
GET /api/groceries/compare?product=Milch
```

**Response (200 OK):**
```json
{
  "product": "Milch",
  "comparisons": {
    "billa": [
      {
        "id": "...",
        "name": "Vollmilch 1L",
        "price": 1.29,
        "pricePerUnit": 1.29
      }
    ],
    "spar": [
      {
        "id": "...",
        "name": "S-Budget Milch 1L",
        "price": 0.99,
        "pricePerUnit": 0.99
      }
    ]
  }
}
```

---

### List Stores

```http
GET /api/groceries/stores
```

**Response (200 OK):**
```json
[
  {
    "id": "billa",
    "name": "Billa",
    "logo": "https://www.billa.at/logo.png"
  },
  {
    "id": "spar",
    "name": "Spar",
    "logo": "https://www.spar.at/logo.png"
  },
  {
    "id": "hofer",
    "name": "Hofer",
    "logo": "https://www.hofer.at/logo.png"
  },
  {
    "id": "lidl",
    "name": "Lidl",
    "logo": "https://www.lidl.at/logo.png"
  }
]
```

---

## Locations API

### Search Nearby Locations

```http
POST /api/locations/search
```

**Request Body:**
```json
{
  "latitude": 48.2082,
  "longitude": 16.3738,
  "radiusMeters": 5000,
  "categories": ["grocery", "pharmacy"],
  "openNow": true,
  "limit": 50
}
```

**Parameters:**

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `latitude` | number | Yes | User latitude |
| `longitude` | number | Yes | User longitude |
| `radiusMeters` | integer | No | Search radius (default: 5000) |
| `categories` | array | No | Filter by category |
| `openNow` | boolean | No | Only show open places (default: true) |
| `limit` | integer | No | Max results (default: 50) |

**Available Categories:**
- `grocery` - Supermarkets
- `hardware` - Hardware stores
- `fastfood` - Fast food restaurants
- `tobacco` - Trafik/Tobacco shops
- `pharmacy` - Pharmacies
- `gas_station` - Gas stations
- `restaurant` - Restaurants
- `cafe` - Cafes
- `bakery` - Bakeries

**Response (200 OK):**
```json
{
  "latitude": 48.2082,
  "longitude": 16.3738,
  "radius": 5000,
  "totalResults": 15,
  "locations": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "name": "Billa Hauptstraße",
      "address": "Hauptstraße 1, 1010 Wien",
      "latitude": 48.2090,
      "longitude": 16.3745,
      "category": "grocery",
      "distanceMeters": 250,
      "isOpen": true,
      "opensAt": "07:00",
      "closesAt": "20:00",
      "phone": "+43 1 234 5678",
      "website": "https://www.billa.at"
    }
  ]
}
```

---

### Get Categories

```http
GET /api/locations/categories
```

**Response (200 OK):**
```json
[
  {
    "id": "grocery",
    "name": "Supermarkets",
    "icon": "shopping_cart"
  },
  {
    "id": "hardware",
    "name": "Hardware Stores",
    "icon": "build"
  },
  {
    "id": "fastfood",
    "name": "Fast Food",
    "icon": "fastfood"
  }
]
```

---

### Get Location Details

```http
GET /api/locations/{id}
```

**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Billa Hauptstraße",
  "address": "Hauptstraße 1, 1010 Wien",
  "latitude": 48.2090,
  "longitude": 16.3745,
  "category": "grocery",
  "distanceMeters": null,
  "isOpen": true,
  "opensAt": "07:00",
  "closesAt": "20:00",
  "phone": "+43 1 234 5678",
  "website": "https://www.billa.at"
}
```

---

## AI Chat API

### Chat with Assistant

```http
POST /api/ai/chat
```

**Request Body:**
```json
{
  "message": "What's the best deal on a PS5 right now?",
  "conversationId": "optional-uuid-for-context",
  "context": "getmystuff"
}
```

**Parameters:**

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `message` | string | Yes | User message |
| `conversationId` | string | No | Continue conversation |
| `context` | string | No | `getmystuff`, `groceries`, `opennow` |

**Response (200 OK):**
```json
{
  "message": "I found several PlayStation 5 options for you:\n\n• Willhaben: PS5 Disc Edition used - €449\n• Geizhals: PS5 Digital new - €399\n\nThe best deal appears to be the PS5 Digital at €399 on Geizhals.",
  "sources": ["willhaben.at", "geizhals.at"],
  "suggestedActions": [
    {
      "type": "search",
      "label": "Search PS5",
      "parameters": {
        "query": "PlayStation 5"
      }
    },
    {
      "type": "watchlist",
      "label": "Add to Watchlist",
      "parameters": {}
    }
  ]
}
```

---

### Extract Search Intent

Parse natural language into structured search parameters.

```http
POST /api/ai/extract-intent
```

**Request Body:**
```json
{
  "query": "cheap refurbished iPhone under 500 euros"
}
```

**Response (200 OK):**
```json
{
  "productName": "iPhone",
  "maxPrice": 500,
  "condition": "refurbished",
  "category": "electronics"
}
```

---

## Error Responses

All errors follow this format:

```json
{
  "error": "Error message description"
}
```

**Common HTTP Status Codes:**

| Code | Description |
|------|-------------|
| `200` | Success |
| `201` | Created |
| `400` | Bad Request - Invalid parameters |
| `401` | Unauthorized - Invalid or missing token |
| `404` | Not Found - Resource doesn't exist |
| `429` | Too Many Requests - Rate limit exceeded |
| `500` | Internal Server Error |

---

## Rate Limiting

| Endpoint | Limit |
|----------|-------|
| `/api/auth/*` | 10 requests/minute |
| `/api/products/search` | 60 requests/minute |
| `/api/ai/chat` | 20 requests/minute |
| All others | 120 requests/minute |

Exceeded limits return `429 Too Many Requests`.
