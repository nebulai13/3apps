package com.threeapps.shared.network

import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

expect fun createHttpClient(): HttpClient

fun createJsonConfig() = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
}

class ApiClient(
    private val baseUrl: String = "http://localhost:8080"
) {
    val httpClient = createHttpClient()
    
    val productApi = ProductApi(httpClient, baseUrl)
    val groceryApi = GroceryApi(httpClient, baseUrl)
    val locationApi = LocationApi(httpClient, baseUrl)
    val authApi = AuthApi(httpClient, baseUrl)
}
