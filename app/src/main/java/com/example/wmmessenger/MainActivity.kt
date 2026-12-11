package com.example.wmmessenger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.wmmessenger.data.local.TokenManager
import com.example.wmmessenger.data.network.CloudflareApiClient
import com.example.wmmessenger.data.repository.AuthRepositoryImpl
import com.example.wmmessenger.data.repository.MessagingRepositoryImpl
import com.example.wmmessenger.ui.navigation.AppNavigation
import com.example.wmmessenger.ui.theme.AppBackground
import com.example.wmmessenger.ui.theme.WMMessengerTheme

class MainActivity : ComponentActivity() {

    private lateinit var tokenManager: TokenManager
    private lateinit var apiClient: CloudflareApiClient
    private lateinit var authRepository: AuthRepositoryImpl
    private lateinit var messagingRepository: MessagingRepositoryImpl

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        tokenManager = TokenManager(applicationContext)
        apiClient = CloudflareApiClient(
            tokenProvider = { tokenManager.cachedToken },
            accountIdProvider = { null }
        )
        authRepository = AuthRepositoryImpl(apiClient.apiService, tokenManager)
        messagingRepository = MessagingRepositoryImpl(
            apiClient.apiService,
            currentUserIdProvider = { tokenManager.cachedUserId ?: "" }
        )

        setContent {
            WMMessengerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AppBackground
                ) {
                    AppNavigation(
                        authRepository = authRepository,
                        messagingRepository = messagingRepository,
                        tokenManager = tokenManager
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    WMMessengerTheme {
        AppNavigation()
    }
}
