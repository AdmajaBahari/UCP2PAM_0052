package com.example.ucp2.ui.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.remote.RetrofitClient
import com.example.ucp2.data.repository.AuthRepository
import com.example.ucp2.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoginSuccess: Boolean = false,
    val isRegisterSuccess: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val repository = AuthRepository(
        RetrofitClient.create(tokenManager),
        tokenManager
    )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun isLoggedIn(): Boolean = repository.isLoggedIn()

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()

        if (cleanEmail.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email dan password wajib diisi") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.login(cleanEmail, password)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, isLoginSuccess = true)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()

        if (cleanUsername.isEmpty() || cleanEmail.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Semua kolom wajib diisi") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password minimal 6 karakter") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.register(cleanUsername, cleanEmail, password)) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRegisterSuccess = true,
                        successMessage = result.data.message ?: "Registrasi berhasil"
                    )
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun logout() = repository.logout()

    // Dipanggil setelah pesan ditampilkan / setelah pindah halaman
    fun resetState() {
        _uiState.value = AuthUiState()
    }
}