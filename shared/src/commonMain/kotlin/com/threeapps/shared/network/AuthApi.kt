package com.threeapps.shared.network

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import com.threeapps.shared.models.*

class AuthApi(
    private val client: HttpClient,
    private val baseUrl: String
) {
    suspend fun register(email: String, password: String, name: String?): AuthResponse {
        return client.post("$baseUrl/api/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(mapOf(
                "email" to email,
                "password" to password,
                "name" to name
            ))
        }.body()
    }
    
    suspend fun login(email: String, password: String): AuthResponse {
        return client.post("$baseUrl/api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(mapOf(
                "email" to email,
                "password" to password
            ))
        }.body()
    }
}
