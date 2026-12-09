package com.example.ucp2.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.remote.RetrofitClient
import com.example.ucp2.data.repository.HewanRepository
import com.example.ucp2.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanListUiState(
    val isLoading: Boolean = false,
    val items: List<Hewan> = emptyList(),
    val query: String = "",
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val sessionExpired: Boolean = false
) {
    // SEARCH: daftar yang ditampilkan = daftar lengkap yang difilter oleh kata kunci
    val filteredItems: List<Hewan>
        get() {
            val keyword = query.trim()
            if (keyword.isEmpty()) return items
            return items.filter {
                it.nama.contains(keyword, ignoreCase = true) ||
                        it.jenis.contains(keyword, ignoreCase = true) ||
                        it.status.contains(keyword, ignoreCase = true)
            }
        }
}

class HewanListViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val repository = HewanRepository(RetrofitClient.create(tokenManager))

    private val _uiState = MutableStateFlow(HewanListUiState())
    val uiState: StateFlow<HewanListUiState> = _uiState.asStateFlow()

    val username: String = tokenManager.getUsername() ?: "Peternak"

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getAll()) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, items = result.data)
                }
                is Resource.Error -> handleError(result)
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.delete(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(infoMessage = result.data) }
                    loadHewan()
                }
                is Resource.Error -> handleError(result)
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(infoMessage = null, errorMessage = null) }
    }

    // Token salah / kadaluarsa (401 atau 403) -> minta layar kembali ke login
    private fun handleError(error: Resource.Error) {
        if (error.code == 401 || error.code == 403) {
            _uiState.update { it.copy(isLoading = false, sessionExpired = true) }
        } else {
            _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
        }
    }
}