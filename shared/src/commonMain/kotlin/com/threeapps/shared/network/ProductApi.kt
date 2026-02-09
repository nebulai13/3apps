package com.threeapps.shared.network

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import com.threeapps.shared.models.*

class ProductApi(
    private val client: HttpClient,
    private val baseUrl: String
) {
    suspend fun search(
        query: String,
        maxPrice: Double? = null,
        minPrice: Double? = null,
        condition: String? = null,
        sources: List<String>? = null,
        sortBy: String? = null,
        limit: Int = 50
    ): ProductSearchResponse {
        return client.post("$baseUrl/api/products/search") {
            contentType(ContentType.Application.Json)
            setBody(mapOf(
                "query" to query,
                "maxPrice" to maxPrice,
                "minPrice" to minPrice,
                "condition" to condition,
                "sources" to sources,
                "sortBy" to sortBy,
                "limit" to limit
            ))
        }.body()
    }
    
    suspend fun searchNatural(query: String): ProductSearchResponse {
        return client.post("$baseUrl/api/products/search/natural") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("query" to query))
        }.body()
    }
    
    suspend fun getProduct(id: String): Product {
        return client.get("$baseUrl/api/products/$id").body()
    }
    
    suspend fun getPriceHistory(productId: String): List<PricePoint> {
        return client.get("$baseUrl/api/products/$productId/price-history").body()
    }
}
