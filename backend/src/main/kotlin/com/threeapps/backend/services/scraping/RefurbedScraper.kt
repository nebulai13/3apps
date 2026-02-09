package com.threeapps.backend.services.scraping

import org.jsoup.Jsoup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.threeapps.backend.models.Product
import java.util.UUID

class RefurbedScraper : Scraper {
    private val baseUrl = "https://www.refurbed.at"

    override suspend fun search(query: String, maxResults: Int): List<Product> {
        return withContext(Dispatchers.IO) {
            try {
                val searchUrl = "$baseUrl/search?q=${query.encodeURL()}"
                val document = Jsoup.connect(searchUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(15000)
                    .get()

                document.select(".product-card").mapNotNull { element ->
                    try {
                        Product(
                            id = UUID.randomUUID().toString(),
                            externalId = element.attr("data-product-id"),
                            title = element.select(".product-card__title").text(),
                            price = parsePrice(element.select(".product-card__price").text()),
                            imageUrl = element.select("img").attr("src"),
                            url = baseUrl + element.select("a").attr("href"),
                            source = "refurbed",
                            condition = "refurbished"
                        )
                    } catch (e: Exception) {
                        null
                    }
                }.take(maxResults)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    private fun parsePrice(priceText: String): Double {
        return priceText.replace("[^0-9,.]".toRegex(), "")
            .replace(",", ".")
            .toDoubleOrNull() ?: 0.0
    }

    private fun String.encodeURL(): String = java.net.URLEncoder.encode(this, "UTF-8")
}
