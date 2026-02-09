package com.threeapps.backend

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.http.*
import org.koin.ktor.plugin.Koin
import com.threeapps.backend.config.configureDatabase
import com.threeapps.backend.config.configureKoin
import com.threeapps.backend.routes.*

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        configurePlugins()
        configureRoutes()
    }.start(wait = true)
}

fun Application.configurePlugins() {
    install(ContentNegotiation) {
        json()
    }
    install(CORS) {
        anyHost()
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
    }
    install(Koin) {
        modules(configureKoin())
    }
    configureDatabase()
}

fun Application.configureRoutes() {
    authRoutes()
    productRoutes()
    groceryRoutes()
    locationRoutes()
    aiRoutes()
}
