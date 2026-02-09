package com.threeapps.shared.network

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import com.threeapps.shared.models.*

class GroceryApi(
    private val client: HttpClient,
    private val baseUrl: String
) {
    suspend fun search(
        query: String,
        maxPricePerUnit: Double? = null,
        minQuantity: Double? = null,
        maxQuantity: Double? = null,
        unit: String? = null,
        stores: List<String>? = null,
        onSaleOnly: Boolean = false,
        sortBy: String? = null,
        limit: Int = 50
    ): GrocerySearchResponse {
        return client.post("$baseUrl/api/groceries/search") {
            contentType(ContentType.Application.Json)
            setBody(mapOf(
                "query" to query,
                "maxPricePerUnit" to maxPricePerUnit,
                "minQuantity" to minQuantity,
                "maxQuantity" to maxQuantity,
                "unit" to unit,
                "stores" to stores,
                "onSaleOnly" to onSaleOnly,
                "sortBy" to sortBy,
                "limit" to limit
            ))
        }.body()
    }
    
    suspend fun compare(product: String): Map<String, List<GroceryItem>> {
        return client.get("$baseUrl/api/groceries/compare") {
            parameter("product", product)
        }.body()
    }
    
    suspend fun getStores(): List<Map<String, String>> {
        return client.get("$baseUrl/api/groceries/stores").body()
    }
}
