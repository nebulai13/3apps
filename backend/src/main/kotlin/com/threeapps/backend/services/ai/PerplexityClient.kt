package com.threeapps.backend.services.ai

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*

class PerplexityClient {
    private val client = HttpClient(CIO) {
        engine {
            requestTimeout = 30000
        }
    }
    
    private val apiKey = System.getenv("PERPLEXITY_API_KEY") ?: ""
    private val baseUrl = "https://api.perplexity.ai"

    suspend fun chat(query: String, context: QueryContext): AIResponse {
        return withContext(Dispatchers.IO) {
            try {
                if (apiKey.isBlank()) {
                    return@withContext AIResponse(
                        text = generateMockResponse(query, context),
                        sources = emptyList(),
                        confidence = 0.8f
                    )
                }
                
                val systemPrompt = getSystemPrompt(context)
                
                val requestBody = buildJsonObject {
                    put("model", "llama-3.1-sonar-small-128k-online")
                    putJsonArray("messages") {
                        addJsonObject {
                            put("role", "system")
                            put("content", systemPrompt)
                        }
                        addJsonObject {
                            put("role", "user")
                            put("content", query)
                        }
                    }
                }
                
                val response: HttpResponse = client.post("$baseUrl/chat/completions") {
                    contentType(ContentType.Application.Json)
                    header("Authorization", "Bearer $apiKey")
                    setBody(requestBody.toString())
                }
                
                val json = Json.parseToJsonElement(response.bodyAsText())
                val message = json.jsonObject["choices"]
                    ?.jsonArray?.firstOrNull()
                    ?.jsonObject?.get("message")
                    ?.jsonObject?.get("content")
                    ?.jsonPrimitive?.content ?: ""
                
                val citations = json.jsonObject["citations"]
                    ?.jsonArray?.map { it.jsonPrimitive.content } ?: emptyList()
                
                AIResponse(
                    text = message,
                    sources = citations,
                    confidence = 0.9f
                )
            } catch (e: Exception) {
                AIResponse(
                    text = generateMockResponse(query, context),
                    sources = emptyList(),
                    confidence = 0.5f
                )
            }
        }
    }
    
    private fun getSystemPrompt(context: QueryContext): String {
        return when (context) {
            QueryContext.PRODUCT_SEARCH -> """
                You are a helpful shopping assistant for Austrian and EU marketplaces.
                Help users find products across willhaben.at, Amazon, geizhals.at, idealo.at, refurbed, and eBay.
                Provide concise, actionable advice about pricing, product conditions, and where to find the best deals.
            """.trimIndent()
            
            QueryContext.PRODUCT_EXTRACTION -> """
                Extract product search parameters from user queries.
                Return a JSON object with: productName, maxPrice (number or null), condition (new/used/refurbished or null), category (string or null).
            """.trimIndent()
            
            QueryContext.GROCERY_SEARCH -> """
                You are a helpful grocery shopping assistant for Austrian supermarkets.
                Help users find the best prices for groceries across Billa, Spar, Hofer, and Lidl.
                Provide price comparisons and tips for getting the best value.
            """.trimIndent()
            
            QueryContext.LOCATION_SEARCH -> """
                You are a helpful assistant for finding open businesses in Austria.
                Help users find grocery stores, hardware stores, restaurants, and other businesses that are currently open nearby.
            """.trimIndent()
            
            QueryContext.GENERAL -> """
                You are a helpful shopping and local discovery assistant for Austria.
                Help users with product searches, grocery shopping, and finding open businesses.
            """.trimIndent()
        }
    }
    
    private fun generateMockResponse(query: String, context: QueryContext): String {
        return when (context) {
            QueryContext.PRODUCT_SEARCH -> "I found several options for '$query'. Check the search results for the best deals across willhaben, Amazon, and other platforms."
            QueryContext.PRODUCT_EXTRACTION -> """{"productName": "$query", "maxPrice": null, "condition": null, "category": null}"""
            QueryContext.GROCERY_SEARCH -> "Here are the best prices for '$query' across Austrian supermarkets. Compare the price per unit to find the best value."
            QueryContext.LOCATION_SEARCH -> "I found several nearby locations matching your search. Check the list for opening hours and directions."
            QueryContext.GENERAL -> "How can I help you with your shopping or finding local businesses today?"
        }
    }
}

enum class QueryContext {
    PRODUCT_SEARCH,
    PRODUCT_EXTRACTION,
    GROCERY_SEARCH,
    LOCATION_SEARCH,
    GENERAL
}
