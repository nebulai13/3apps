package com.threeapps.backend.routes

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import io.ktor.http.*
import org.koin.ktor.ext.inject
import kotlinx.serialization.Serializable
import com.threeapps.backend.services.scraping.GroceryScrapingService
import com.threeapps.backend.repositories.GroceryRepository

@Serializable
data class GrocerySearchRequest(
    val query: String,
    val maxPricePerUnit: Double? = null,
    val minQuantity: Double? = null,
    val maxQuantity: Double? = null,
    val unit: String? = null, // kg, l, piece
    val stores: List<String>? = null, // billa, spar, hofer, lidl
    val onSaleOnly: Boolean = false,
    val sortBy: String? = null, // price_asc, price_desc, price_per_unit_asc
    val limit: Int = 50
)

@Serializable
data class GroceryResponse(
    val id: String,
    val name: String,
    val brand: String?,
    val price: Double,
    val pricePerUnit: Double?,
    val unit: String?,
    val quantity: Double?,
    val imageUrl: String?,
    val url: String,
    val store: String,
    val isOnSale: Boolean,
    val originalPrice: Double?
)

@Serializable
data class GrocerySearchResponse(
    val query: String,
    val totalResults: Int,
    val items: List<GroceryResponse>,
    val bestPricePerUnit: GroceryResponse?,
    val cheapestOverall: GroceryResponse?
)

fun Application.groceryRoutes() {
    val groceryScrapingService by inject<GroceryScrapingService>()
    val groceryRepository by inject<GroceryRepository>()

    routing {
        route("/api/groceries") {
            post("/search") {
                val request = call.receive<GrocerySearchRequest>()
                
                val items = groceryScrapingService.searchAll(
                    query = request.query,
                    stores = request.stores,
                    onSaleOnly = request.onSaleOnly,
                    limit = request.limit
                )

                val filteredItems = items.filter { item ->
                    (request.maxPricePerUnit == null || (item.pricePerUnit ?: Double.MAX_VALUE) <= request.maxPricePerUnit) &&
                    (request.minQuantity == null || (item.quantity ?: 0.0) >= request.minQuantity) &&
                    (request.maxQuantity == null || (item.quantity ?: Double.MAX_VALUE) <= request.maxQuantity) &&
                    (request.unit == null || item.unit == request.unit)
                }

                val sortedItems = when (request.sortBy) {
                    "price_asc" -> filteredItems.sortedBy { it.price }
                    "price_desc" -> filteredItems.sortedByDescending { it.price }
                    "price_per_unit_asc" -> filteredItems.sortedBy { it.pricePerUnit ?: Double.MAX_VALUE }
                    else -> filteredItems
                }

                val responses = sortedItems.map { it.toResponse() }

                call.respond(GrocerySearchResponse(
                    query = request.query,
                    totalResults = responses.size,
                    items = responses,
                    bestPricePerUnit = responses.minByOrNull { it.pricePerUnit ?: Double.MAX_VALUE },
                    cheapestOverall = responses.minByOrNull { it.price }
                ))
            }

            get("/compare") {
                val product = call.parameters["product"] ?: return@get call.respond(
                    HttpStatusCode.BadRequest, mapOf("error" to "Missing product parameter")
                )
                
                val items = groceryScrapingService.searchAll(query = product, limit = 20)
                val responses = items.map { it.toResponse() }
                
                call.respond(mapOf(
                    "product" to product,
                    "comparisons" to responses.groupBy { it.store }
                ))
            }

            get("/stores") {
                call.respond(listOf(
                    mapOf("id" to "billa", "name" to "Billa", "logo" to "https://www.billa.at/logo.png"),
                    mapOf("id" to "spar", "name" to "Spar", "logo" to "https://www.spar.at/logo.png"),
                    mapOf("id" to "hofer", "name" to "Hofer", "logo" to "https://www.hofer.at/logo.png"),
                    mapOf("id" to "lidl", "name" to "Lidl", "logo" to "https://www.lidl.at/logo.png")
                ))
            }
        }
    }
}

private fun com.threeapps.backend.models.GroceryItem.toResponse() = GroceryResponse(
    id = id,
    name = name,
    brand = brand,
    price = price,
    pricePerUnit = pricePerUnit,
    unit = unit,
    quantity = quantity,
    imageUrl = imageUrl,
    url = url,
    store = store,
    isOnSale = isOnSale,
    originalPrice = originalPrice
)
