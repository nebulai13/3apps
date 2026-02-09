package com.threeapps.backend.services.scraping

import com.threeapps.backend.models.GroceryItem

interface GroceryScraper {
    suspend fun search(query: String, maxResults: Int = 50): List<GroceryItem>
}
