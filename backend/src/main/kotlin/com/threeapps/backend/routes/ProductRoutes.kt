package com.threeapps.backend.routes

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import io.ktor.http.*
import org.koin.ktor.ext.inject
import kotlinx.serialization.Serializable
import com.threeapps.backend.services.scraping.ScrapingService
import com.threeapps.backend.services.ai.AIService
import com.threeapps.backend.services.ai.QueryContext
import com.threeapps.backend.repositories.ProductRepository

@Serializable
data class ProductSearchRequest(
    val query: String,
    val maxPrice: Double? = null,
    val minPrice: Double? = null,
    val condition: String? = null, // new, used, refurbished
    val sources: List<String>? = null, // willhaben, amazon, geizhals, idealo, refurbed, ebay
    val sortBy: String? = null, // price_asc, price_desc, relevance
    val limit: Int = 50
)

@Serializable
data class ProductResponse(
    val id: String,
    val title: String,
    val description: String?,
    val price: Double,
    val currency: String,
    val imageUrl: String?,
    val url: String,
    val source: String,
    val condition: String?,
    val location: String?
)

@Serializable
data class ProductSearchResponse(
    val query: String,
    val totalResults: Int,
    val products: List<ProductResponse>
)

fun Application.productRoutes() {
    val scrapingService by inject<ScrapingService>()
    val aiService by inject<AIService>()
    val productRepository by inject<ProductRepository>()

    routing {
        route("/api/products") {
            post("/search") {
                val request = call.receive<ProductSearchRequest>()
                
                val products = scrapingService.searchAll(
                    query = request.query,
                    maxPrice = request.maxPrice,
                    minPrice = request.minPrice,
                    condition = request.condition,
                    sources = request.sources,
                    limit = request.limit
                )

                val sortedProducts = when (request.sortBy) {
                    "price_asc" -> products.sortedBy { it.price }
                    "price_desc" -> products.sortedByDescending { it.price }
                    else -> products
                }

                call.respond(ProductSearchResponse(
                    query = request.query,
                    totalResults = sortedProducts.size,
                    products = sortedProducts.map { it.toResponse() }
                ))
            }

            post("/search/natural") {
                val query = call.receive<Map<String, String>>()["query"] ?: ""
                
                // Use AI to process natural language query
                val intent = aiService.extractProductIntent(query)
                
                val products = scrapingService.searchAll(
                    query = intent.productName,
                    maxPrice = intent.maxPrice,
                    condition = intent.condition
                )

                call.respond(ProductSearchResponse(
                    query = query,
                    totalResults = products.size,
                    products = products.map { it.toResponse() }
                ))
            }

            get("/{id}") {
                val id = call.parameters["id"] ?: return@get call.respond(
                    HttpStatusCode.BadRequest, mapOf("error" to "Missing product ID")
                )
                
                val product = productRepository.findById(id)
                if (product != null) {
                    call.respond(product.toResponse())
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Product not found"))
                }
            }

            get("/{id}/price-history") {
                val id = call.parameters["id"] ?: return@get call.respond(
                    HttpStatusCode.BadRequest, mapOf("error" to "Missing product ID")
                )
                
                val history = productRepository.getPriceHistory(id)
                call.respond(history)
            }
        }
    }
}

private fun com.threeapps.backend.models.Product.toResponse() = ProductResponse(
    id = id,
    title = title,
    description = description,
    price = price,
    currency = currency,
    imageUrl = imageUrl,
    url = url,
    source = source,
    condition = condition,
    location = location
)
