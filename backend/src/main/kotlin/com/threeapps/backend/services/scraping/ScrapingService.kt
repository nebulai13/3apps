package com.threeapps.backend.services.scraping

import com.threeapps.backend.models.Product
import com.threeapps.backend.services.api.AmazonApiService
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class ScrapingService(
    private val willhaben: WillhabenScraper,
    private val geizhals: GeizhalsScaper,
    private val idealo: IdealoScraper,
    private val refurbed: RefurbedScraper,
    private val ebay: EbayScraper,
    private val amazon: AmazonApiService
) {
    suspend fun searchAll(
        query: String,
        maxPrice: Double? = null,
        minPrice: Double? = null,
        condition: String? = null,
        sources: List<String>? = null,
        limit: Int = 50
    ): List<Product> = coroutineScope {
        val enabledSources = sources ?: listOf("willhaben", "geizhals", "idealo", "refurbed", "ebay", "amazon")
        
        val deferredResults = mutableListOf<kotlinx.coroutines.Deferred<List<Product>>>()
        
        if ("willhaben" in enabledSources) {
            deferredResults.add(async { willhaben.search(query, limit) })
        }
        if ("geizhals" in enabledSources) {
            deferredResults.add(async { geizhals.search(query, limit) })
        }
        if ("idealo" in enabledSources) {
            deferredResults.add(async { idealo.search(query, limit) })
        }
        if ("refurbed" in enabledSources) {
            deferredResults.add(async { refurbed.search(query, limit) })
        }
        if ("ebay" in enabledSources) {
            deferredResults.add(async { ebay.search(query, limit) })
        }
        if ("amazon" in enabledSources) {
            deferredResults.add(async { amazon.search(query, limit) })
        }
        
        val allProducts = deferredResults.flatMap { it.await() }
        
        allProducts.filter { product ->
            (maxPrice == null || product.price <= maxPrice) &&
            (minPrice == null || product.price >= minPrice) &&
            (condition == null || product.condition == condition || product.condition == "unknown")
        }.take(limit)
    }
}
