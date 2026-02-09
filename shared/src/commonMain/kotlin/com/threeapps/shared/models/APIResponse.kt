package com.threeapps.shared.models

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val error: String? = null
)

@Serializable
data class AuthResponse(
    val token: String,
    val userId: String,
    val email: String
)

@Serializable
data class ProductSearchResponse(
    val query: String,
    val totalResults: Int,
    val products: List<Product>
)

@Serializable
data class GrocerySearchResponse(
    val query: String,
    val totalResults: Int,
    val items: List<GroceryItem>,
    val bestPricePerUnit: GroceryItem? = null,
    val cheapestOverall: GroceryItem? = null
)

@Serializable
data class LocationSearchResponse(
    val latitude: Double,
    val longitude: Double,
    val radius: Int,
    val totalResults: Int,
    val locations: List<Location>
)

@Serializable
data class ChatResponse(
    val message: String,
    val sources: List<String>,
    val suggestedActions: List<SuggestedAction>
)

@Serializable
data class SuggestedAction(
    val type: String,
    val label: String,
    val parameters: Map<String, String> = emptyMap()
)
