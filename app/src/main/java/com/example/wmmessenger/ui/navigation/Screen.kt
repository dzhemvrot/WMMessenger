package com.example.wmmessenger.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface Screen : NavKey {

    @Serializable
    data object Auth : Screen

    @Serializable
    data object ConversationList : Screen

    @Serializable
    data class ChatDetail(
        val conversationId: String,
        val title: String = ""
    ) : Screen
}
