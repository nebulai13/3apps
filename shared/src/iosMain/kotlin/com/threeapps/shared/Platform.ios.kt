package com.threeapps.shared.network

import io.ktor.client.*
import io.ktor.client.engine.darwin.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*

actual fun createHttpClient(): HttpClient {
    return HttpClient(Darwin) {
        install(ContentNegotiation) {
            json(createJsonConfig())
        }
        engine {
            configureRequest {
                setTimeoutInterval(15.0)
            }
        }
    }
}
