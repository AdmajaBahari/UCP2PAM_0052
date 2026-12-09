package com.example.ucp2.data.repository

import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.model.HewanRequest
import com.example.ucp2.data.remote.ApiService

class HewanRepository(private val api: ApiService) {

    // READ semua data
    suspend fun getAll(): Resource<List<Hewan>> =
        when (val result = safeApiCall { api.getAllHewan() }) {
            is Resource.Success -> Resource.Success(result.data.data ?: emptyList())
            is Resource.Error -> result
        }

    // READ satu data (dipakai untuk mengisi form ubah)
    suspend fun getById(id: Int): Resource<Hewan> =
        when (val result = safeApiCall { api.getHewanById(id) }) {
            is Resource.Success -> {
                val hewan = result.data.data
                if (hewan != null) Resource.Success(hewan)
                else Resource.Error("Data tidak ditemukan")
            }
            is Resource.Error -> result
        }

    // CREATE
    suspend fun create(request: HewanRequest): Resource<String> =
        when (val result = safeApiCall { api.createHewan(request) }) {
            is Resource.Success ->
                Resource.Success(result.data.message ?: "Data berhasil ditambahkan")
            is Resource.Error -> result
        }

    // UPDATE
    suspend fun update(id: Int, request: HewanRequest): Resource<String> =
        when (val result = safeApiCall { api.updateHewan(id, request) }) {
            is Resource.Success ->
                Resource.Success(result.data.message ?: "Data berhasil diubah")
            is Resource.Error -> result
        }

    // DELETE
    suspend fun delete(id: Int): Resource<String> =
        when (val result = safeApiCall { api.deleteHewan(id) }) {
            is Resource.Success ->
                Resource.Success(result.data.message ?: "Data berhasil dihapus")
            is Resource.Error -> result
        }
}