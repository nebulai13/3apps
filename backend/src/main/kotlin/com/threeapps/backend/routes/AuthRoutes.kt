package com.threeapps.backend.routes

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import io.ktor.http.*
import org.koin.ktor.ext.inject
import kotlinx.serialization.Serializable
import com.threeapps.backend.repositories.UserRepository
import java.util.UUID

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val name: String?
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class AuthResponse(
    val token: String,
    val userId: String,
    val email: String
)

fun Application.authRoutes() {
    val userRepository by inject<UserRepository>()

    routing {
        route("/api/auth") {
            post("/register") {
                val request = call.receive<RegisterRequest>()
                val userId = UUID.randomUUID().toString()
                
                try {
                    userRepository.createUser(userId, request.email, request.password, request.name)
                    val token = generateToken(userId)
                    call.respond(HttpStatusCode.Created, AuthResponse(token, userId, request.email))
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Registration failed: ${e.message}"))
                }
            }

            post("/login") {
                val request = call.receive<LoginRequest>()
                
                val user = userRepository.findByEmail(request.email)
                if (user != null && userRepository.verifyPassword(request.password, user.passwordHash)) {
                    val token = generateToken(user.id)
                    call.respond(AuthResponse(token, user.id, user.email))
                } else {
                    call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid credentials"))
                }
            }
        }
    }
}

private fun generateToken(userId: String): String {
    // Simple token generation - in production use JWT
    return "token_${userId}_${System.currentTimeMillis()}"
}
