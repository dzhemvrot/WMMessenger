package com.example.wmmessenger

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.wmmessenger.data.model.Conversation
import com.example.wmmessenger.data.model.ConversationType
import com.example.wmmessenger.ui.auth.AuthMode
import com.example.wmmessenger.ui.auth.AuthScreenContent
import com.example.wmmessenger.ui.auth.AuthState
import com.example.wmmessenger.ui.conversation.ConversationListScreenContent
import com.example.wmmessenger.ui.conversation.ConversationListUiState
import com.example.wmmessenger.ui.theme.WMMessengerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthAndConversationUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testAuthScreenDisplaysCredentialsTab() {
        composeTestRule.setContent {
            WMMessengerTheme {
                AuthScreenContent(
                    uiState = AuthState(authMode = AuthMode.CREDENTIALS),
                    onAuthModeChanged = {},
                    onEmailOrUsernameChanged = {},
                    onPasswordChanged = {},
                    onApiTokenChanged = {},
                    onAccountIdChanged = {},
                    onLoginClicked = {},
                    onSubmitTokenClicked = {}
                )
            }
        }

        composeTestRule.onNodeWithText("WM Messenger").assertIsDisplayed()
        composeTestRule.onNodeWithText("User Login").assertIsDisplayed()
        composeTestRule.onNodeWithText("API Token").assertIsDisplayed()
        composeTestRule.onNodeWithText("Log In").assertIsDisplayed()
    }

    @Test
    fun testAuthScreenDisplaysTokenTab() {
        composeTestRule.setContent {
            WMMessengerTheme {
                AuthScreenContent(
                    uiState = AuthState(authMode = AuthMode.CLOUDFLARE_TOKEN),
                    onAuthModeChanged = {},
                    onEmailOrUsernameChanged = {},
                    onPasswordChanged = {},
                    onApiTokenChanged = {},
                    onAccountIdChanged = {},
                    onLoginClicked = {},
                    onSubmitTokenClicked = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Cloudflare API Token").assertIsDisplayed()
        composeTestRule.onNodeWithText("Authenticate with Token").assertIsDisplayed()
    }

    @Test
    fun testConversationListScreenDisplaysItems() {
        val conversations = listOf(
            Conversation(
                id = "conv_1",
                title = "Alice Smith",
                type = ConversationType.DIRECT,
                unreadCount = 3,
                updatedAt = System.currentTimeMillis()
            )
        )

        composeTestRule.setContent {
            WMMessengerTheme {
                ConversationListScreenContent(
                    uiState = ConversationListUiState(
                        conversations = conversations,
                        filteredConversations = conversations,
                        currentUserDisplayName = "Bob"
                    ),
                    onSearchQueryChanged = {},
                    onConversationClick = { _, _ -> },
                    onLogoutClick = {},
                    onNewChatClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("WM Messenger").assertIsDisplayed()
        composeTestRule.onNodeWithText("Welcome, Bob").assertIsDisplayed()
        composeTestRule.onNodeWithText("Alice Smith").assertIsDisplayed()
        composeTestRule.onNodeWithText("3").assertIsDisplayed()
    }
}
