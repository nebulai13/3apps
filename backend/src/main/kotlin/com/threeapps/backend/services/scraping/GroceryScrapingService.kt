package com.threeapps.backend.services.scraping

import com.threeapps.backend.models.GroceryItem
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class GroceryScrapingService(
    private val billa: BillaScraper,
    private val spar: SparScraper,
    private val hofer: HoferScraper,
    private val lidl: LidlScraper
) {
    suspend fun searchAll(
        query: String,
        stores: List<String>? = null,
        onSaleOnly: Boolean = false,
        limit: Int = 50
    ): List<GroceryItem> = coroutineScope {
        val enabledStores = stores ?: listOf("billa", "spar", "hofer", "lidl")
        
        val deferredResults = mutableListOf<kotlinx.coroutines.Deferred<List<GroceryItem>>>()
        
        if ("billa" in enabledStores) {
            deferredResults.add(async { billa.search(query, limit) })
        }
        if ("spar" in enabledStores) {
            deferredResults.add(async { spar.search(query, limit) })
        }
        if ("hofer" in enabledStores) {
            deferredResults.add(async { hofer.search(query, limit) })
        }
        if ("lidl" in enabledStores) {
            deferredResults.add(async { lidl.search(query, limit) })
        }
        
        val allItems = deferredResults.flatMap { it.await() }
        
        val filteredItems = if (onSaleOnly) {
            allItems.filter { it.isOnSale }
        } else {
            allItems
        }
        
        filteredItems.take(limit)
    }
}
