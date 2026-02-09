package com.threeapps.backend.services.scraping

import com.threeapps.backend.models.Product

interface Scraper {
    suspend fun search(query: String, maxResults: Int = 50): List<Product>
}
