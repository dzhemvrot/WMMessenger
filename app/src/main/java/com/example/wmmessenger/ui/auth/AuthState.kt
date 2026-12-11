package com.example.wmmessenger.ui.auth

import com.example.wmmessenger.data.model.User

enum class AuthMode {
    CREDENTIALS,
    CLOUDFLARE_TOKEN
}

data class AuthState(
    val authMode: AuthMode = AuthMode.CREDENTIALS,
    val emailOrUsernameInput: String = "",
    val passwordInput: String = "",
    val apiTokenInput: String = "",
    val accountIdInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentUser: User? = null,
    val isAuthenticated: Boolean = false
)
