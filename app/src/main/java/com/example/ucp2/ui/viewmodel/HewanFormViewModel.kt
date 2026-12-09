package com.example.ucp2.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.model.HewanRequest
import com.example.ucp2.data.remote.RetrofitClient
import com.example.ucp2.data.repository.HewanRepository
import com.example.ucp2.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

data class HewanFormUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false,
    val sessionExpired: Boolean = false
)

class HewanFormViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val repository = HewanRepository(RetrofitClient.create(tokenManager))

    private val _uiState = MutableStateFlow(HewanFormUiState())
    val uiState: StateFlow<HewanFormUiState> = _uiState.asStateFlow()

    private var initialized = false

    // Dipanggil sekali saat layar dibuka. id == null berarti mode TAMBAH.
    fun load(id: Int?) {
        if (initialized) return
        initialized = true
        if (id == null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getById(id)) {
                is Resource.Success -> {
                    val h = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            nama = h.nama,
                            jenis = h.jenis,
                            tanggalLahir = (h.tanggalLahir ?: "").take(10),
                            harga = h.harga.toString(),
                            status = if (h.status == "terjual") "terjual" else "tersedia"
                        )
                    }
                }
                is Resource.Error -> handleError(result)
            }
        }
    }

    fun onNamaChange(value: String) = _uiState.update { it.copy(nama = value) }
    fun onJenisChange(value: String) = _uiState.update { it.copy(jenis = value) }
    fun onTanggalChange(value: String) = _uiState.update { it.copy(tanggalLahir = value) }
    fun onHargaChange(value: String) =
        _uiState.update { it.copy(harga = value.filter { c -> c.isDigit() }.take(12)) }
    fun onStatusChange(value: String) = _uiState.update { it.copy(status = value) }

    fun save(id: Int?) {
        val s = _uiState.value
        val nama = s.nama.trim()
        val jenis = s.jenis.trim()
        val tanggal = s.tanggalLahir.trim()
        val harga = s.harga.toLongOrNull()

        // Validasi di sisi aplikasi (backend tidak memasang validasi di route hewan)
        val error = when {
            nama.isEmpty() -> "Nama hewan wajib diisi"
            jenis.isEmpty() -> "Jenis hewan wajib diisi"
            !isValidDate(tanggal) -> "Tanggal lahir harus berformat YYYY-MM-DD, contoh 2025-03-21"
            harga == null || harga <= 0L -> "Harga harus berupa angka lebih dari 0"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }

        val request = HewanRequest(
            nama = nama,
            jenis = jenis,
            tanggalLahir = tanggal,
            harga = harga!!,
            status = s.status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (id == null) repository.create(request)
            else repository.update(id, request)

            when (result) {
                is Resource.Success -> _uiState.update {
                    it.copy(isSaving = false, isSaved = true)
                }
                is Resource.Error -> handleError(result)
            }
        }
    }

    private fun handleError(error: Resource.Error) {
        if (error.code == 401 || error.code == 403) {
            _uiState.update {
                it.copy(isLoading = false, isSaving = false, sessionExpired = true)
            }
        } else {
            _uiState.update {
                it.copy(isLoading = false, isSaving = false, errorMessage = error.message)
            }
        }
    }

    private fun isValidDate(text: String): Boolean {
        if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(text)) return false
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            format.isLenient = false
            format.parse(text) != null
        } catch (e: ParseException) {
            false
        }
    }
}