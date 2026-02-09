package com.threeapps.backend.routes

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import io.ktor.http.*
import org.koin.ktor.ext.inject
import kotlinx.serialization.Serializable
import com.threeapps.backend.services.ai.AIService
import com.threeapps.backend.services.ai.QueryContext

@Serializable
data class ChatRequest(
    val message: String,
    val conversationId: String? = null,
    val context: String? = null // getmystuff, groceries, opennow
)

@Serializable
data class ChatResponse(
    val message: String,
    val sources: List<String>,
    val suggestedActions: List<SuggestedAction>
)

@Serializable
data class SuggestedAction(
    val type: String, // search, compare, watchlist, navigate
    val label: String,
    val parameters: Map<String, String>
)

fun Application.aiRoutes() {
    val aiService by inject<AIService>()

    routing {
        route("/api/ai") {
            post("/chat") {
                val request = call.receive<ChatRequest>()
                
                val queryContext = when (request.context) {
                    "getmystuff" -> QueryContext.PRODUCT_SEARCH
                    "groceries" -> QueryContext.GROCERY_SEARCH
                    "opennow" -> QueryContext.LOCATION_SEARCH
                    else -> QueryContext.GENERAL
                }
                
                val response = aiService.processQuery(request.message, queryContext)
                
                val suggestedActions = extractSuggestedActions(response.text, queryContext)
                
                call.respond(ChatResponse(
                    message = response.text,
                    sources = response.sources,
                    suggestedActions = suggestedActions
                ))
            }

            post("/extract-intent") {
                val query = call.receive<Map<String, String>>()["query"] ?: ""
                
                val intent = aiService.extractProductIntent(query)
                
                call.respond(mapOf(
                    "productName" to intent.productName,
                    "maxPrice" to intent.maxPrice,
                    "condition" to intent.condition,
                    "category" to intent.category
                ))
            }
        }
    }
}

private fun extractSuggestedActions(responseText: String, context: QueryContext): List<SuggestedAction> {
    val actions = mutableListOf<SuggestedAction>()
    
    // Extract potential search terms from the response
    val searchPattern = "(?:search for|look for|find)\\s+[\"']?([^\"'.,]+)[\"']?".toRegex(RegexOption.IGNORE_CASE)
    searchPattern.find(responseText)?.let { match ->
        actions.add(SuggestedAction(
            type = "search",
            label = "Search: ${match.groupValues[1]}",
            parameters = mapOf("query" to match.groupValues[1])
        ))
    }
    
    // Add context-specific suggestions
    when (context) {
        QueryContext.PRODUCT_SEARCH -> {
            actions.add(SuggestedAction(
                type = "watchlist",
                label = "Add to Watchlist",
                parameters = emptyMap()
            ))
        }
        QueryContext.GROCERY_SEARCH -> {
            actions.add(SuggestedAction(
                type = "compare",
                label = "Compare Prices",
                parameters = emptyMap()
            ))
        }
        QueryContext.LOCATION_SEARCH -> {
            actions.add(SuggestedAction(
                type = "navigate",
                label = "Get Directions",
                parameters = emptyMap()
            ))
        }
        else -> {}
    }
    
    return actions
}
