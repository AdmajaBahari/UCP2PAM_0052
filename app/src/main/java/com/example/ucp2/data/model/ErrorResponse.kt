package com.example.ucp2.data.model

// Bentuk JSON error dari backend, contoh: { "success": false, "message": "..." }
data class ErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ErrorDetail>? = null
)

data class ErrorDetail(
    val msg: String? = null,
    val message: String? = null,
    val path: String? = null
)