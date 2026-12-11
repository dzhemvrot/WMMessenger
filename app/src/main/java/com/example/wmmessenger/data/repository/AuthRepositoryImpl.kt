package com.example.wmmessenger.data.repository

import com.example.wmmessenger.data.local.TokenManager
import com.example.wmmessenger.data.model.LoginRequest
import com.example.wmmessenger.data.model.RegisterRequest
import com.example.wmmessenger.data.model.User
import com.example.wmmessenger.data.network.CloudflareApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepositoryImpl(
    private val apiService: CloudflareApiService,
    private val tokenManager: TokenManager? = null
) : AuthRepository {

    private val _currentUser = MutableStateFlow<User?>(null)
    override fun observeCurrentUser(): Flow<User?> = _currentUser.asStateFlow()

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val response = apiService.login(LoginRequest(email = email, password = password))
            val body = response.body()
            val loginResult = body?.result

            if (response.isSuccessful && body?.success == true && loginResult != null) {
                tokenManager?.saveAuthToken(loginResult.token)
                tokenManager?.saveUserSession(
                    loginResult.user.id,
                    loginResult.user.username,
                    loginResult.user.email
                )
                _currentUser.value = loginResult.user
                Result.success(loginResult.user)
            } else if (response.code() == 401) {
                Result.failure(Exception("Wrong email/username or password"))
            } else {
                Result.failure(Exception("Login failed. Please try again."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Cannot reach the server. Check your internet connection."))
        }
    }

    override suspend fun register(
        username: String,
        displayName: String,
        email: String,
        password: String
    ): Result<User> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username,
                    displayName = displayName,
                    email = email,
                    password = password
                )
            )
            val body = response.body()
            val registerResult = body?.result

            if (response.isSuccessful && body?.success == true && registerResult != null) {
                tokenManager?.saveAuthToken(registerResult.token)
                tokenManager?.saveUserSession(
                    registerResult.user.id,
                    registerResult.user.username,
                    registerResult.user.email
                )
                _currentUser.value = registerResult.user
                Result.success(registerResult.user)
            } else if (response.code() == 409) {
                Result.failure(Exception("That username or email is already taken"))
            } else {
                Result.failure(Exception("Registration failed. Please try again."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Cannot reach the server. Check your internet connection."))
        }
    }

    override suspend fun getCurrentUser(): User? {
        return _currentUser.value
    }

    override suspend fun logout() {
        tokenManager?.clearSession()
        _currentUser.value = null
    }

    override suspend fun isLoggedIn(): Boolean {
        return _currentUser.value != null
    }
}