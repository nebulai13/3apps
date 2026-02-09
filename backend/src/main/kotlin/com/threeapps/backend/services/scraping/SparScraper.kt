package com.threeapps.backend.services.scraping

import org.jsoup.Jsoup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.threeapps.backend.models.GroceryItem
import java.util.UUID

class SparScraper : GroceryScraper {
    private val baseUrl = "https://www.interspar.at"

    override suspend fun search(query: String, maxResults: Int): List<GroceryItem> {
        return withContext(Dispatchers.IO) {
            try {
                val searchUrl = "$baseUrl/search/?q=${query.encodeURL()}"
                val document = Jsoup.connect(searchUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(15000)
                    .get()

                document.select(".productBox").mapNotNull { element ->
                    try {
                        GroceryItem(
                            id = UUID.randomUUID().toString(),
                            name = element.select(".productTitle").text(),
                            brand = element.select(".productBrand").text().takeIf { it.isNotBlank() },
                            price = parsePrice(element.select(".productPrice").text()),
                            pricePerUnit = parseUnitPrice(element.select(".productUnitPrice").text()),
                            unit = extractUnit(element.select(".productUnitPrice").text()),
                            quantity = extractQuantity(element.select(".productQuantity").text()),
                            imageUrl = element.select("img").attr("data-src"),
                            url = baseUrl + element.select("a.productLink").attr("href"),
                            store = "spar",
                            isOnSale = element.hasClass("actionProduct"),
                            originalPrice = parsePrice(element.select(".oldPrice").text())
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

    private fun parseUnitPrice(text: String): Double? {
        val match = "([0-9,.]+)\\s*€".toRegex().find(text)
        return match?.groupValues?.get(1)?.replace(",", ".")?.toDoubleOrNull()
    }

    private fun extractUnit(text: String): String? {
        return when {
            text.contains("/kg", ignoreCase = true) -> "kg"
            text.contains("/l", ignoreCase = true) -> "l"
            text.contains("/stk", ignoreCase = true) -> "piece"
            else -> null
        }
    }

    private fun extractQuantity(text: String): Double? {
        val match = "([0-9,.]+)".toRegex().find(text)
        return match?.groupValues?.get(1)?.replace(",", ".")?.toDoubleOrNull()
    }

    private fun String.encodeURL(): String = java.net.URLEncoder.encode(this, "UTF-8")
}
