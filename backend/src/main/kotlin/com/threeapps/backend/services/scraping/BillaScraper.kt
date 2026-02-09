package com.threeapps.backend.services.scraping

import org.jsoup.Jsoup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.threeapps.backend.models.GroceryItem
import java.util.UUID

class BillaScraper : GroceryScraper {
    private val baseUrl = "https://shop.billa.at"

    override suspend fun search(query: String, maxResults: Int): List<GroceryItem> {
        return withContext(Dispatchers.IO) {
            try {
                val searchUrl = "$baseUrl/search/results?q=${query.encodeURL()}"
                val document = Jsoup.connect(searchUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(15000)
                    .get()

                document.select(".ws-product-tile").mapNotNull { element ->
                    try {
                        val priceText = element.select(".ws-product-price__price").text()
                        val unitPriceText = element.select(".ws-product-price__unit-price").text()
                        
                        GroceryItem(
                            id = UUID.randomUUID().toString(),
                            name = element.select(".ws-product-tile__name").text(),
                            brand = element.select(".ws-product-tile__brand").text().takeIf { it.isNotBlank() },
                            price = parsePrice(priceText),
                            pricePerUnit = parseUnitPrice(unitPriceText),
                            unit = extractUnit(unitPriceText),
                            quantity = extractQuantity(element.select(".ws-product-tile__quantity").text()),
                            imageUrl = element.select("img").attr("src"),
                            url = baseUrl + element.select("a").attr("href"),
                            store = "billa",
                            isOnSale = element.select(".ws-product-price__was-price").isNotEmpty(),
                            originalPrice = parsePrice(element.select(".ws-product-price__was-price").text())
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
