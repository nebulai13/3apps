package com.threeapps.shared.models

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: String,
    val title: String,
    val description: String? = null,
    val price: Double,
    val currency: String = "EUR",
    val imageUrl: String? = null,
    val url: String,
    val source: String,
    val condition: String? = null,
    val location: String? = null
)

@Serializable
data class GroceryItem(
    val id: String,
    val name: String,
    val brand: String? = null,
    val price: Double,
    val pricePerUnit: Double? = null,
    val unit: String? = null,
    val quantity: Double? = null,
    val imageUrl: String? = null,
    val url: String,
    val store: String,
    val isOnSale: Boolean = false,
    val originalPrice: Double? = null
)

@Serializable
data class Location(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val category: String,
    val distanceMeters: Int? = null,
    val isOpen: Boolean = false,
    val opensAt: String? = null,
    val closesAt: String? = null,
    val phone: String? = null,
    val website: String? = null
)

@Serializable
data class User(
    val id: String,
    val email: String,
    val name: String? = null
)

@Serializable
data class SearchResult<T>(
    val query: String,
    val totalResults: Int,
    val items: List<T>
)

@Serializable
data class PriceHistory(
    val productId: String,
    val prices: List<PricePoint>
)

@Serializable
data class PricePoint(
    val price: Double,
    val timestamp: Long
)

@Serializable
data class ChatMessage(
    val id: String,
    val content: String,
    val isUser: Boolean,
    val timestamp: Long,
    val sources: List<String> = emptyList()
)
