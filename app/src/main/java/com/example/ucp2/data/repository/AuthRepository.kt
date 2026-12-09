package com.example.ucp2.data.repository

import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.model.LoginRequest
import com.example.ucp2.data.model.LoginResponse
import com.example.ucp2.data.model.RegisterRequest
import com.example.ucp2.data.model.RegisterResponse
import com.example.ucp2.data.remote.ApiService

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {

    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }

        if (result is Resource.Success) {
            val token = result.data.token
            if (token.isNullOrEmpty()) {
                return Resource.Error("Token tidak diterima dari server")
            }
            tokenManager.saveToken(token)
            result.data.user?.username?.let { tokenManager.saveUsername(it) }
        }
        return result
    }

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): Resource<RegisterResponse> {
        return safeApiCall { api.register(RegisterRequest(username, email, password)) }
    }

    fun logout() = tokenManager.clear()

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    fun getUsername(): String? = tokenManager.getUsername()
}