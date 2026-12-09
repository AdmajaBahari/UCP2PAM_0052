package com.example.ucp2.data.model

import com.google.gson.annotations.SerializedName

data class Hewan(
    val id: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    // Dibuat nullable karena di database kolom tanggal_lahir boleh kosong (null)
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Long = 0L,
    val status: String = ""
)

// Body untuk POST (tambah) dan PUT (ubah)
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String,
    val harga: Long,
    val status: String
)

// Response satu data (GET by id, POST, PUT)
data class HewanResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: Hewan? = null
)

// Response banyak data (GET all)
data class HewanListResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<Hewan>? = null
)

// Response sederhana (DELETE)
data class MessageResponse(
    val success: Boolean = false,
    val message: String? = null
)