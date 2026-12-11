package com.example.wmmessenger.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wmmessenger.data.local.TokenManager
import com.example.wmmessenger.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository? = null,
    private val tokenManager: TokenManager? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthState())
    val uiState: StateFlow<AuthState> = _uiState.asStateFlow()

    init {
        checkCurrentSession()
    }

    private fun checkCurrentSession() {
        viewModelScope.launch {
            authRepository?.observeCurrentUser()?.collect { user ->
                _uiState.update {
                    it.copy(
                        currentUser = user,
                        isAuthenticated = user != null,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onEmailOrUsernameChanged(value: String) {
        _uiState.update { it.copy(emailOrUsernameInput = value, errorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(passwordInput = value, errorMessage = null) }
    }

    fun loginWithCredentials() {
        val emailOrUsername = _uiState.value.emailOrUsernameInput.trim()
        val password = _uiState.value.passwordInput

        if (emailOrUsername.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email/Username and password cannot be empty") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val repo = authRepository
            if (repo == null) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "The app is not connected to the server")
                }
                return@launch
            }

            val result = repo.login(emailOrUsername, password)
            result.fold(
                onSuccess = { user ->
                    _uiState.update {
                        it.copy(isLoading = false, currentUser = user, isAuthenticated = true)
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Login failed"
                        )
                    }
                }
            )
        }
    }

    fun logout() {
        // Reset the login state right away, so the login screen does not bounce you back in
        _uiState.value = AuthState()

        viewModelScope.launch {
            authRepository?.logout()
            tokenManager?.clearSession()
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}