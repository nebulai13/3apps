package com.threeapps.backend.services.scraping

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.threeapps.backend.models.Product
import java.util.UUID

class WillhabenScraper : Scraper {
    private val baseUrl = "https://www.willhaben.at"

    override suspend fun search(query: String, maxResults: Int): List<Product> {
        return withContext(Dispatchers.IO) {
            try {
                val searchUrl = "$baseUrl/iad/kaufen-und-verkaufen/marktplatz?keyword=${query.encodeURL()}"
                val document = Jsoup.connect(searchUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(15000)
                    .get()

                parseSearchResults(document).take(maxResults)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    private fun parseSearchResults(document: Document): List<Product> {
        return document.select("[data-testid='search-result-entry']").mapNotNull { element ->
            try {
                Product(
                    id = UUID.randomUUID().toString(),
                    externalId = element.attr("id"),
                    title = element.select("[data-testid='ad-title']").text(),
                    price = parsePrice(element.select("[data-testid='ad-price']").text()),
                    imageUrl = element.select("img").attr("src"),
                    url = baseUrl + element.select("a").attr("href"),
                    source = "willhaben",
                    condition = detectCondition(element.text()),
                    location = element.select("[data-testid='ad-location']").text()
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun parsePrice(priceText: String): Double {
        return priceText.replace("[^0-9,.]".toRegex(), "")
            .replace(",", ".")
            .toDoubleOrNull() ?: 0.0
    }

    private fun detectCondition(text: String): String {
        return when {
            text.contains("neu", ignoreCase = true) -> "new"
            text.contains("gebraucht", ignoreCase = true) -> "used"
            else -> "unknown"
        }
    }

    private fun String.encodeURL(): String = java.net.URLEncoder.encode(this, "UTF-8")
}
