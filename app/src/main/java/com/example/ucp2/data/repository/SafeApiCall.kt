package com.example.ucp2.data.repository

import com.example.ucp2.data.model.ErrorResponse
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException

suspend fun <T> safeApiCall(call: suspend () -> Response<T>): Resource<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Resource.Success(body)
            } else {
                Resource.Error("Response dari server kosong", response.code())
            }
        } else {
            Resource.Error(parseErrorMessage(response), response.code())
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: SocketTimeoutException) {
        Resource.Error("Koneksi timeout, silakan coba lagi")
    } catch (e: UnknownHostException) {
        Resource.Error("Server tidak ditemukan, periksa alamat server")
    } catch (e: IOException) {
        Resource.Error("Tidak dapat terhubung ke server. Pastikan backend sudah menyala")
    } catch (e: Exception) {
        Resource.Error("Terjadi kesalahan: ${e.localizedMessage}")
    }
}

private fun <T> parseErrorMessage(response: Response<T>): String {
    val fallback = when (response.code()) {
        400 -> "Permintaan tidak valid"
        401 -> "Email atau password salah, atau sesi sudah berakhir"
        403 -> "Akses ditolak"
        404 -> "Data tidak ditemukan"
        409 -> "Data sudah terdaftar"
        500 -> "Terjadi kesalahan pada server"
        else -> "Terjadi kesalahan (kode ${response.code()})"
    }

    return try {
        val raw = response.errorBody()?.string()
        val parsed = Gson().fromJson(raw, ErrorResponse::class.java)
        val detail = parsed?.errors
            ?.mapNotNull { it.msg ?: it.message }
            ?.joinToString("\n")
        val msg = parsed?.message

        if (!detail.isNullOrBlank()) detail
        else if (!msg.isNullOrBlank()) msg
        else fallback
    } catch (e: Exception) {
        fallback
    }
}