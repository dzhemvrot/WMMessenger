package com.example.wmmessenger.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.wmmessenger.data.local.TokenManager
import com.example.wmmessenger.data.network.CloudflareApiClient
import com.example.wmmessenger.data.repository.AuthRepository
import com.example.wmmessenger.data.repository.MessagingRepository
import com.example.wmmessenger.data.repository.MessagingRepositoryImpl
import com.example.wmmessenger.ui.auth.AuthScreen
import com.example.wmmessenger.ui.auth.AuthViewModel
import com.example.wmmessenger.ui.chat.ChatDetailScreen
import com.example.wmmessenger.ui.chat.ChatDetailViewModel
import com.example.wmmessenger.ui.conversation.ConversationListScreen
import com.example.wmmessenger.ui.conversation.ConversationListViewModel
import com.example.wmmessenger.ui.conversation.NewChatDialog

@Composable
fun AppNavigation(
    authRepository: AuthRepository? = null,
    messagingRepository: MessagingRepository? = null,
    tokenManager: TokenManager? = null,
    isInitialLoggedIn: Boolean = false,
    modifier: Modifier = Modifier
) {
    val initialRoute: Screen = if (isInitialLoggedIn) Screen.ConversationList else Screen.Auth
    val backStack = androidx.compose.runtime.remember { rememberNavBackStack(initialRoute) }

    // Controls whether the "New chat" box is showing
    var showNewChatDialog by androidx.compose.runtime.remember { mutableStateOf(false) }

    val authViewModel = androidx.compose.runtime.remember(authRepository, tokenManager) {
        AuthViewModel(authRepository, tokenManager)
    }
    val conversationListViewModel = androidx.compose.runtime.remember(messagingRepository, authRepository) {
        ConversationListViewModel(messagingRepository, authRepository)
    }

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.size - 1)
            }
        },
        entryProvider = { key ->
            NavEntry(key) {
                when (key) {
                    is Screen.Auth -> {
                        AuthScreen(
                            viewModel = authViewModel,
                            onAuthSuccess = {
                                backStack.clear()
                                backStack.add(Screen.ConversationList)
                                conversationListViewModel.refreshConversations()
                            }
                        )
                    }
                    is Screen.ConversationList -> {
                        // Ask the server for the chat list every time this screen is shown
                        LaunchedEffect(Unit) {
                            conversationListViewModel.refreshConversations()
                        }

                        // Watch the list state so we can show errors inside the New chat box
                        val listState by conversationListViewModel.uiState.collectAsState()

                        ConversationListScreen(
                            viewModel = conversationListViewModel,
                            onConversationClick = { id, title ->
                                backStack.add(Screen.ChatDetail(conversationId = id, title = title))
                            },
                            onLogoutClick = {
                                authViewModel.logout()
                                backStack.clear()
                                backStack.add(Screen.Auth)
                            },
                            onNewChatClick = {
                                conversationListViewModel.clearError()
                                showNewChatDialog = true
                            }
                        )

                        if (showNewChatDialog) {
                            NewChatDialog(
                                errorMessage = listState.errorMessage,
                                onDismiss = { showNewChatDialog = false },
                                onCreate = { title, username ->
                                    conversationListViewModel.createChat(title, username) {
                                        // Close the box only when the server accepted the chat
                                        showNewChatDialog = false
                                    }
                                }
                            )
                        }
                    }
                    is Screen.ChatDetail -> {
                        val activeMessagingRepo = messagingRepository ?: androidx.compose.runtime.remember {
                            MessagingRepositoryImpl(CloudflareApiClient().apiService)
                        }
                        val chatDetailViewModel = androidx.compose.runtime.remember(key.conversationId, activeMessagingRepo, authRepository) {
                            ChatDetailViewModel(
                                conversationId = key.conversationId,
                                messagingRepository = activeMessagingRepo,
                                authRepository = authRepository
                            )
                        }
                        ChatDetailScreen(
                            viewModel = chatDetailViewModel,
                            onBackClick = {
                                if (backStack.size > 1) {
                                    backStack.removeAt(backStack.size - 1)
                                }
                            }
                        )
                    }
                }
            }
        },
        modifier = modifier
    )
}