package com.threeapps.backend.services.scraping

import org.jsoup.Jsoup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.threeapps.backend.models.Product
import java.util.UUID

class IdealoScraper : Scraper {
    private val baseUrl = "https://www.idealo.at"

    override suspend fun search(query: String, maxResults: Int): List<Product> {
        return withContext(Dispatchers.IO) {
            try {
                val searchUrl = "$baseUrl/preisvergleich/MainSearchProductCategory.html?q=${query.encodeURL()}"
                val document = Jsoup.connect(searchUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(15000)
                    .get()

                document.select("[data-testid='productCard']").mapNotNull { element ->
                    try {
                        Product(
                            id = UUID.randomUUID().toString(),
                            externalId = element.attr("data-product-id"),
                            title = element.select("[data-testid='productTitle']").text(),
                            price = parsePrice(element.select("[data-testid='price']").text()),
                            imageUrl = element.select("img").attr("src"),
                            url = baseUrl + element.select("a").attr("href"),
                            source = "idealo",
                            condition = "new"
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
