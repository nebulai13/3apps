package com.threeapps.backend.services.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import com.threeapps.backend.models.PricePoint

class AIService(
    private val perplexityClient: PerplexityClient,
    private val geminiClient: GeminiClient
) {
    suspend fun processQuery(query: String, context: QueryContext): AIResponse {
        return withContext(Dispatchers.IO) {
            try {
                perplexityClient.chat(query, context)
            } catch (e: Exception) {
                geminiClient.generate(query, context)
            }
        }
    }

    suspend fun extractProductIntent(naturalLanguageQuery: String): ProductSearchIntent {
        val prompt = """
            Extract product search parameters from this query: "$naturalLanguageQuery"
            Return only a valid JSON object with these fields:
            - productName: the main product being searched for
            - maxPrice: maximum price as a number, or null if not specified
            - condition: "new", "used", "refurbished", or null if not specified
            - category: product category or null if not specified
        """.trimIndent()

        val response = processQuery(prompt, QueryContext.PRODUCT_EXTRACTION)
        return parseProductIntent(response.text, naturalLanguageQuery)
    }

    private fun parseProductIntent(responseText: String, fallbackQuery: String): ProductSearchIntent {
        return try {
            val jsonMatch = "\\{[^}]+\\}".toRegex().find(responseText)
            if (jsonMatch != null) {
                val json = Json.parseToJsonElement(jsonMatch.value).jsonObject
                ProductSearchIntent(
                    productName = json["productName"]?.jsonPrimitive?.content ?: fallbackQuery,
                    maxPrice = json["maxPrice"]?.jsonPrimitive?.doubleOrNull,
                    condition = json["condition"]?.jsonPrimitive?.contentOrNull,
                    category = json["category"]?.jsonPrimitive?.contentOrNull
                )
            } else {
                ProductSearchIntent(productName = fallbackQuery)
            }
        } catch (e: Exception) {
            ProductSearchIntent(productName = fallbackQuery)
        }
    }

    suspend fun predictPrice(productId: String, priceHistory: List<PricePoint>): PricePrediction {
        if (priceHistory.size < 2) {
            return PricePrediction(
                currentPrice = priceHistory.lastOrNull()?.price ?: 0.0,
                predictedPrice = priceHistory.lastOrNull()?.price ?: 0.0,
                confidence = 0.1f,
                trend = "stable"
            )
        }
        
        val prices = priceHistory.map { it.price }
        val avgPrice = prices.average()
        val lastPrice = prices.last()
        val priceChange = if (prices.size >= 2) prices.last() - prices.first() else 0.0
        
        val trend = when {
            priceChange > avgPrice * 0.05 -> "increasing"
            priceChange < -avgPrice * 0.05 -> "decreasing"
            else -> "stable"
        }
        
        val predictedPrice = when (trend) {
            "increasing" -> lastPrice * 1.05
            "decreasing" -> lastPrice * 0.95
            else -> lastPrice
        }
        
        return PricePrediction(
            currentPrice = lastPrice,
            predictedPrice = predictedPrice,
            confidence = minOf(0.7f, priceHistory.size / 30f),
            trend = trend
        )
    }
}

data class AIResponse(
    val text: String,
    val sources: List<String> = emptyList(),
    val confidence: Float = 0f
)

data class ProductSearchIntent(
    val productName: String,
    val maxPrice: Double? = null,
    val condition: String? = null,
    val category: String? = null
)

data class PricePrediction(
    val currentPrice: Double,
    val predictedPrice: Double,
    val confidence: Float,
    val trend: String
)
