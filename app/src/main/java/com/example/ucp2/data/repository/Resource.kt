package com.example.ucp2.data.repository

// Pembungkus hasil pemanggilan API: berhasil atau gagal
sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}
