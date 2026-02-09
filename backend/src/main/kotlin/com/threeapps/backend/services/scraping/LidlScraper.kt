package com.threeapps.backend.services.scraping

import org.jsoup.Jsoup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.threeapps.backend.models.GroceryItem
import java.util.UUID

class LidlScraper : GroceryScraper {
    private val baseUrl = "https://www.lidl.at"

    override suspend fun search(query: String, maxResults: Int): List<GroceryItem> {
        return withContext(Dispatchers.IO) {
            try {
                val searchUrl = "$baseUrl/q/query/${query.encodeURL()}"
                val document = Jsoup.connect(searchUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(15000)
                    .get()

                document.select(".product-grid-box").mapNotNull { element ->
                    try {
                        GroceryItem(
                            id = UUID.randomUUID().toString(),
                            name = element.select(".product-grid-box__title").text(),
                            brand = null,
                            price = parsePrice(element.select(".pricebox__price").text()),
                            pricePerUnit = parseUnitPrice(element.select(".pricebox__basic-quantity").text()),
                            unit = extractUnit(element.select(".pricebox__basic-quantity").text()),
                            quantity = null,
                            imageUrl = element.select("img").attr("src"),
                            url = baseUrl + element.select("a").attr("href"),
                            store = "lidl",
                            isOnSale = element.select(".pricebox__strikethrough-price").isNotEmpty(),
                            originalPrice = parsePrice(element.select(".pricebox__strikethrough-price").text())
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
        val match = "([0-9,.]+)".toRegex().find(text)
        return match?.groupValues?.get(1)?.replace(",", ".")?.toDoubleOrNull()
    }

    private fun extractUnit(text: String): String? {
        return when {
            text.contains("kg", ignoreCase = true) -> "kg"
            text.contains("l", ignoreCase = true) -> "l"
            text.contains("stk", ignoreCase = true) -> "piece"
            else -> null
        }
    }

    private fun String.encodeURL(): String = java.net.URLEncoder.encode(this, "UTF-8")
}
