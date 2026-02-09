package com.threeapps.backend.models

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: String,
    val externalId: String = "",
    val title: String,
    val description: String? = null,
    val price: Double,
    val currency: String = "EUR",
    val imageUrl: String? = null,
    val url: String,
    val source: String,
    val condition: String? = null,
    val category: String? = null,
    val location: String? = null,
    val available: Boolean = true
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
    val category: String? = null,
    val available: Boolean = true,
    val isOnSale: Boolean = false,
    val originalPrice: Double? = null
)

@Serializable
data class Location(
    val id: String,
    val placeId: String? = null,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val category: String,
    val phone: String? = null,
    val website: String? = null,
    val mondayOpen: String? = null,
    val mondayClose: String? = null,
    val tuesdayOpen: String? = null,
    val tuesdayClose: String? = null,
    val wednesdayOpen: String? = null,
    val wednesdayClose: String? = null,
    val thursdayOpen: String? = null,
    val thursdayClose: String? = null,
    val fridayOpen: String? = null,
    val fridayClose: String? = null,
    val saturdayOpen: String? = null,
    val saturdayClose: String? = null,
    val sundayOpen: String? = null,
    val sundayClose: String? = null
)

@Serializable
data class User(
    val id: String,
    val email: String,
    val passwordHash: String,
    val name: String? = null
)

@Serializable
data class PricePoint(
    val price: Double,
    val timestamp: Long
)
