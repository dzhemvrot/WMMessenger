package com.example.wmmessenger.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wmmessenger.data.local.TokenManager
import com.example.wmmessenger.data.model.User
import com.example.wmmessenger.data.model.UserStatus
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

    fun onAuthModeChanged(mode: AuthMode) {
        _uiState.update { it.copy(authMode = mode, errorMessage = null) }
    }

    fun onEmailOrUsernameChanged(value: String) {
        _uiState.update { it.copy(emailOrUsernameInput = value, errorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(passwordInput = value, errorMessage = null) }
    }

    fun onApiTokenChanged(value: String) {
        _uiState.update { it.copy(apiTokenInput = value, errorMessage = null) }
    }

    fun onAccountIdChanged(value: String) {
        _uiState.update { it.copy(accountIdInput = value, errorMessage = null) }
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
            if (authRepository != null) {
                val result = authRepository.login(emailOrUsername, password)
                result.fold(
                    onSuccess = { user ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                currentUser = user,
                                isAuthenticated = true
                            )
                        }
                    },
                    onFailure = { error ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = error.message ?: "Authentication failed"
                            )
                        }
                    }
                )
            } else {
                // Fallback demo mode
                val demoUser = User(
                    id = "demo_user_1",
                    username = emailOrUsername,
                    displayName = emailOrUsername.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                    status = UserStatus.ONLINE
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentUser = demoUser,
                        isAuthenticated = true
                    )
                }
            }
        }
    }

    fun submitCloudflareToken() {
        val token = _uiState.value.apiTokenInput.trim()
        val accountId = _uiState.value.accountIdInput.trim()

        if (token.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Cloudflare API token cannot be empty") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            tokenManager?.saveAuthToken(token)
            if (accountId.isNotBlank()) {
                tokenManager?.saveCloudflareAccountId(accountId)
            }
            val cfUser = User(
                id = "cf_worker_user",
                username = "cf_admin",
                displayName = "Cloudflare Admin",
                status = UserStatus.ONLINE,
                bio = "Cloudflare API Token Authenticated"
            )
            tokenManager?.saveUserSession(cfUser.id, cfUser.username, cfUser.email)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    currentUser = cfUser,
                    isAuthenticated = true
                )
            }
        }
    }

    fun logout() {
        // Reset the login state right away, before anything else runs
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
