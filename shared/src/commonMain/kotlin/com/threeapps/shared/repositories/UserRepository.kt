package com.threeapps.shared.repositories

import com.threeapps.shared.network.AuthApi
import com.threeapps.shared.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UserRepository(private val api: AuthApi) {
    private var currentToken: String? = null
    private var currentUser: User? = null
    
    fun register(email: String, password: String, name: String?): Flow<Result<AuthResponse>> = flow {
        try {
            val response = api.register(email, password, name)
            currentToken = response.token
            currentUser = User(response.userId, response.email, name)
            emit(Result.success(response))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun login(email: String, password: String): Flow<Result<AuthResponse>> = flow {
        try {
            val response = api.login(email, password)
            currentToken = response.token
            currentUser = User(response.userId, response.email)
            emit(Result.success(response))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun logout() {
        currentToken = null
        currentUser = null
    }
    
    fun getCurrentUser(): User? = currentUser
    fun getToken(): String? = currentToken
    fun isLoggedIn(): Boolean = currentToken != null
}
