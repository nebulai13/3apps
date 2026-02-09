package com.threeapps.shared.network

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import com.threeapps.shared.models.*

class LocationApi(
    private val client: HttpClient,
    private val baseUrl: String
) {
    suspend fun search(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int = 5000,
        categories: List<String>? = null,
        openNow: Boolean = true,
        limit: Int = 50
    ): LocationSearchResponse {
        return client.post("$baseUrl/api/locations/search") {
            contentType(ContentType.Application.Json)
            setBody(mapOf(
                "latitude" to latitude,
                "longitude" to longitude,
                "radiusMeters" to radiusMeters,
                "categories" to categories,
                "openNow" to openNow,
                "limit" to limit
            ))
        }.body()
    }
    
    suspend fun getCategories(): List<Map<String, String>> {
        return client.get("$baseUrl/api/locations/categories").body()
    }
    
    suspend fun getLocation(id: String): Location {
        return client.get("$baseUrl/api/locations/$id").body()
    }
}
