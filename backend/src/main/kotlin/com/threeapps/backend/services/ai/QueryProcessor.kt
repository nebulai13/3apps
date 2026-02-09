package com.threeapps.backend.services.ai

class QueryProcessor(private val aiService: AIService) {
    suspend fun processNaturalLanguageQuery(query: String): ProcessedQuery {
        val intent = aiService.extractProductIntent(query)
        
        return ProcessedQuery(
            originalQuery = query,
            processedQuery = intent.productName,
            filters = buildMap {
                intent.maxPrice?.let { put("maxPrice", it.toString()) }
                intent.condition?.let { put("condition", it) }
                intent.category?.let { put("category", it) }
            },
            confidence = 0.8f
        )
    }
}

data class ProcessedQuery(
    val originalQuery: String,
    val processedQuery: String,
    val filters: Map<String, String>,
    val confidence: Float
)
