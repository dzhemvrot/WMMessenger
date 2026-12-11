package com.example.wmmessenger.ui.auth

import com.example.wmmessenger.data.model.User

data class AuthState(
    val emailOrUsernameInput: String = "",
    val passwordInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentUser: User? = null,
    val isAuthenticated: Boolean = false
)