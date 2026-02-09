package com.threeapps.backend.services.scraping

import org.jsoup.Jsoup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.threeapps.backend.models.Product
import java.util.UUID

class EbayScraper : Scraper {
    private val baseUrl = "https://www.ebay.at"

    override suspend fun search(query: String, maxResults: Int): List<Product> {
        return withContext(Dispatchers.IO) {
            try {
                val searchUrl = "$baseUrl/sch/i.html?_nkw=${query.encodeURL()}"
                val document = Jsoup.connect(searchUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(15000)
                    .get()

                document.select(".s-item").mapNotNull { element ->
                    try {
                        val title = element.select(".s-item__title").text()
                        if (title.isBlank() || title == "Shop on eBay") return@mapNotNull null
                        
                        Product(
                            id = UUID.randomUUID().toString(),
                            externalId = element.attr("data-view"),
                            title = title,
                            price = parsePrice(element.select(".s-item__price").text()),
                            imageUrl = element.select(".s-item__image-img").attr("src"),
                            url = element.select(".s-item__link").attr("href"),
                            source = "ebay",
                            condition = detectCondition(element.select(".SECONDARY_INFO").text()),
                            location = element.select(".s-item__location").text()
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
        val cleanedText = priceText.split(" ").firstOrNull()
            ?.replace("[^0-9,.]".toRegex(), "")
            ?.replace(",", ".")
        return cleanedText?.toDoubleOrNull() ?: 0.0
    }

    private fun detectCondition(text: String): String {
        return when {
            text.contains("neu", ignoreCase = true) || text.contains("new", ignoreCase = true) -> "new"
            text.contains("gebraucht", ignoreCase = true) || text.contains("used", ignoreCase = true) -> "used"
            text.contains("refurbished", ignoreCase = true) -> "refurbished"
            else -> "unknown"
        }
    }

    private fun String.encodeURL(): String = java.net.URLEncoder.encode(this, "UTF-8")
}
