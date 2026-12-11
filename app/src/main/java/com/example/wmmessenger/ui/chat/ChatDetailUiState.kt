package com.example.wmmessenger.ui.chat

import com.example.wmmessenger.data.model.Conversation
import com.example.wmmessenger.data.model.Message

data class ChatDetailUiState(
    val conversation: Conversation? = null,
    val messages: List<Message> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val inputText: String = "",
    val replyingToMessage: Message? = null,
    val isAttachmentPickerOpen: Boolean = false,
    val isCustomActionPickerOpen: Boolean = false,
    val currentUserId: String = "current_user_1",
    val recipientStatus: String = "Online"
)
