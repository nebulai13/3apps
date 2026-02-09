package com.threeapps.backend.services.ai

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*

class GeminiClient {
    private val client = HttpClient(CIO) {
        engine {
            requestTimeout = 30000
        }
    }
    
    private val apiKey = System.getenv("GEMINI_API_KEY") ?: ""
    private val baseUrl = "https://generativelanguage.googleapis.com/v1beta"

    suspend fun generate(query: String, context: QueryContext): AIResponse {
        return withContext(Dispatchers.IO) {
            try {
                if (apiKey.isBlank()) {
                    return@withContext AIResponse(
                        text = "Gemini fallback: I can help you with '$query'. Please check the search results.",
                        sources = emptyList(),
                        confidence = 0.7f
                    )
                }
                
                val requestBody = buildJsonObject {
                    putJsonArray("contents") {
                        addJsonObject {
                            putJsonArray("parts") {
                                addJsonObject {
                                    put("text", query)
                                }
                            }
                        }
                    }
                    putJsonObject("generationConfig") {
                        put("temperature", 0.7)
                        put("maxOutputTokens", 1024)
                    }
                }
                
                val response: HttpResponse = client.post(
                    "$baseUrl/models/gemini-pro:generateContent?key=$apiKey"
                ) {
                    contentType(ContentType.Application.Json)
                    setBody(requestBody.toString())
                }
                
                val json = Json.parseToJsonElement(response.bodyAsText())
                val text = json.jsonObject["candidates"]
                    ?.jsonArray?.firstOrNull()
                    ?.jsonObject?.get("content")
                    ?.jsonObject?.get("parts")
                    ?.jsonArray?.firstOrNull()
                    ?.jsonObject?.get("text")
                    ?.jsonPrimitive?.content ?: ""
                
                AIResponse(
                    text = text,
                    sources = emptyList(),
                    confidence = 0.8f
                )
            } catch (e: Exception) {
                AIResponse(
                    text = "I encountered an error processing your request. Please try again.",
                    sources = emptyList(),
                    confidence = 0.3f
                )
            }
        }
    }
}
