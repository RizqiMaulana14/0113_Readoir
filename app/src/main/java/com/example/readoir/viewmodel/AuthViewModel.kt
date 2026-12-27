package com.example.readoir.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readoir.repositori.RepositoryAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoginSuccess: Boolean = false,
    val isRegisterSuccess: Boolean = false
)

class AuthViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    val isLoggedIn: StateFlow<Boolean> = repositoryAuth.accessTokenFlow
        .map { token -> !token.isNullOrBlank() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = !repositoryAuth.accessTokenFlow.value.isNullOrBlank()
        )

    val userNama: StateFlow<String> = repositoryAuth.userNamaFlow
        .map { it.orEmpty() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = repositoryAuth.userNamaFlow.value.orEmpty()
        )

    val userEmail: StateFlow<String> = repositoryAuth.userEmailFlow
        .map { it.orEmpty() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = repositoryAuth.userEmailFlow.value.orEmpty()
        )

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun login(email: String, password: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Email dan password wajib diisi")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            uiState = uiState.copy(errorMessage = "Format alamat email tidak valid")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null,
                isLoginSuccess = false
            )
            repositoryAuth.login(trimmedEmail, password)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        isLoginSuccess = true,
                        successMessage = res.message
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Login gagal"
                    )
                }
        }
    }

    fun register(nama: String, email: String, password: String) {
        val trimmedNama = nama.trim()
        val trimmedEmail = email.trim()

        val validationError = when {
            trimmedNama.isBlank() -> "Nama wajib diisi"
            trimmedNama.length < 2 || !trimmedNama.any { it.isLetter() } ->
                "Nama lengkap minimal 2 karakter dan harus mengandung huruf"
            trimmedNama.length > 100 -> "Nama maksimal 100 karakter"
            trimmedEmail.isBlank() -> "Email wajib diisi"
            trimmedEmail.length > 100 || !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() ->
                "Format alamat email tidak valid atau melebihi 100 karakter"
            password.isBlank() -> "Password wajib diisi dan tidak boleh hanya berisi spasi"
            password.length < 6 -> "Password minimal 6 karakter"
            password.length > 72 -> "Password maksimal 72 karakter"
            else -> null
        }

        if (validationError != null) {
            uiState = uiState.copy(errorMessage = validationError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null,
                isRegisterSuccess = false
            )
            repositoryAuth.register(trimmedNama, trimmedEmail, password)
                .onSuccess { res ->
                    uiState = uiState.copy(
                        isLoading = false,
                        isRegisterSuccess = true,
                        successMessage = res.message
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Registrasi gagal"
                    )
                }
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            repositoryAuth.getProfile()
        }
    }

    fun logout() {
        viewModelScope.launch {
            repositoryAuth.logout()
            resetState()
        }
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun resetState() {
        uiState = AuthUiState()
    }
}
