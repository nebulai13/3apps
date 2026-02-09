package com.threeapps.shared.network

import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*

actual fun createHttpClient(): HttpClient {
    return HttpClient(Android) {
        install(ContentNegotiation) {
            json(createJsonConfig())
        }
        engine {
            connectTimeout = 15_000
            socketTimeout = 15_000
        }
    }
}
