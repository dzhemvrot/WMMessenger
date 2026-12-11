package com.example.wmmessenger.ui.conversation

import com.example.wmmessenger.data.model.Conversation

data class ConversationListUiState(
    val conversations: List<Conversation> = emptyList(),
    val filteredConversations: List<Conversation> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val currentUserDisplayName: String = "User"
)
