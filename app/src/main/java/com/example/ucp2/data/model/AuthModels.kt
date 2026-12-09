package com.example.ucp2.data.model

// ===== Request =====
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

// ===== Response =====
data class UserData(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null
)

data class RegisterResponse(
    val message: String? = null,
    val data: UserData? = null
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserData? = null
)