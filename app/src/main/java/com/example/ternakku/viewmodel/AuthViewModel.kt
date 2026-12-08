package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.Resource
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class SessionState { Loading, LoggedIn, LoggedOut }

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val registerSuccess: Boolean = false
)

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {

    val session: StateFlow<SessionState> = repo.token
        .map { if (it.isNullOrBlank()) SessionState.LoggedOut else SessionState.LoggedIn }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Loading)

    val username: StateFlow<String?> =
        repo.username.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _ui = MutableStateFlow(AuthUiState())
    val ui: StateFlow<AuthUiState> = _ui.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _ui.value = AuthUiState(error = "Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            _ui.value = AuthUiState(isLoading = true)
            when (val r = repo.login(email.trim(), password)) {
                is Resource.Success -> _ui.value = AuthUiState()
                is Resource.Error -> _ui.value = AuthUiState(error = r.message)
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        val err = when {
            username.isBlank() -> "Username wajib diisi"
            username.length < 3 -> "Username minimal 3 karakter"
            username.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email salah"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
        if (err != null) {
            _ui.value = AuthUiState(error = err)
            return
        }
        viewModelScope.launch {
            _ui.value = AuthUiState(isLoading = true)
            when (val r = repo.register(username.trim(), email.trim(), password)) {
                is Resource.Success -> _ui.value = AuthUiState(registerSuccess = true)
                is Resource.Error -> _ui.value = AuthUiState(error = r.message)
            }
        }
    }

    fun logout() = viewModelScope.launch { repo.logout() }

    fun clearState() { _ui.value = AuthUiState() }
}
