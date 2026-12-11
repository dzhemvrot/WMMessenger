package com.example.wmmessenger.ui

import com.example.wmmessenger.data.model.User
import com.example.wmmessenger.data.repository.AuthRepository
import com.example.wmmessenger.ui.auth.AuthMode
import com.example.wmmessenger.ui.auth.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeAuthRepository : AuthRepository {
    private val _currentUser = MutableStateFlow<User?>(null)

    override fun observeCurrentUser(): Flow<User?> = _currentUser

    override suspend fun login(email: String, password: String): Result<User> {
        val user = User(
            id = "test_user_1",
            username = email.substringBefore("@"),
            displayName = email.substringBefore("@"),
            email = email
        )
        _currentUser.value = user
        return Result.success(user)
    }

    override suspend fun register(
        username: String,
        displayName: String,
        email: String,
        password: String
    ): Result<User> {
        val user = User(id = "test_user_1", username = username, displayName = displayName, email = email)
        _currentUser.value = user
        return Result.success(user)
    }

    override suspend fun getCurrentUser(): User? = _currentUser.value

    override suspend fun logout() {
        _currentUser.value = null
    }

    override suspend fun isLoggedIn(): Boolean = _currentUser.value != null
}

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeAuthRepository: FakeAuthRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeAuthRepository = FakeAuthRepository()
        viewModel = AuthViewModel(authRepository = fakeAuthRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialState() {
        val state = viewModel.uiState.value
        assertEquals(AuthMode.CREDENTIALS, state.authMode)
        assertFalse(state.isAuthenticated)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
    }

    @Test
    fun testAuthModeToggle() {
        viewModel.onAuthModeChanged(AuthMode.CLOUDFLARE_TOKEN)
        assertEquals(AuthMode.CLOUDFLARE_TOKEN, viewModel.uiState.value.authMode)

        viewModel.onAuthModeChanged(AuthMode.CREDENTIALS)
        assertEquals(AuthMode.CREDENTIALS, viewModel.uiState.value.authMode)
    }

    @Test
    fun testLoginValidationError() {
        viewModel.onEmailOrUsernameChanged("")
        viewModel.onPasswordChanged("")
        viewModel.loginWithCredentials()

        val state = viewModel.uiState.value
        assertFalse(state.isAuthenticated)
        assertNotNull(state.errorMessage)
        assertEquals("Email/Username and password cannot be empty", state.errorMessage)
    }

    @Test
    fun testLoginSuccess() = runTest {
        viewModel.onEmailOrUsernameChanged("user@example.com")
        viewModel.onPasswordChanged("password123")
        viewModel.loginWithCredentials()

        val state = viewModel.uiState.value
        assertTrue(state.isAuthenticated)
        assertNotNull(state.currentUser)
        assertEquals("user@example.com", state.currentUser?.email)
    }

    @Test
    fun testSubmitCloudflareTokenSuccess() = runTest {
        viewModel.onAuthModeChanged(AuthMode.CLOUDFLARE_TOKEN)
        viewModel.onApiTokenChanged("mock-cf-token-12345")
        viewModel.onAccountIdChanged("mock-account-id")
        viewModel.submitCloudflareToken()

        val state = viewModel.uiState.value
        assertTrue(state.isAuthenticated)
        assertNotNull(state.currentUser)
        assertEquals("cf_worker_user", state.currentUser?.id)
    }

    @Test
    fun testLogout() = runTest {
        viewModel.onEmailOrUsernameChanged("user@example.com")
        viewModel.onPasswordChanged("password123")
        viewModel.loginWithCredentials()
        assertTrue(viewModel.uiState.value.isAuthenticated)

        viewModel.logout()
        assertFalse(viewModel.uiState.value.isAuthenticated)
        assertNull(viewModel.uiState.value.currentUser)
    }
}
