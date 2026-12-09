package com.example.ucp2.data.remote

import com.example.ucp2.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // 10.0.2.2 = alamat "localhost" komputer dilihat dari emulator Android
    private const val BASE_URL = "http://localhost:3000/api/v1/"

    fun create(tokenManager: TokenManager): ApiService {

        // Otomatis menempelkan token JWT di setiap request
        val authInterceptor = Interceptor { chain ->
            val builder = chain.request().newBuilder()
            tokenManager.getToken()?.let { token ->
                builder.addHeader("Authorization", "Bearer $token")
            }
            chain.proceed(builder.build())
        }

        // Menampilkan request dan response di Logcat (untuk debugging)
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}