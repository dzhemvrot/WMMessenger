package com.example.wmmessenger.data.repository

import com.example.wmmessenger.data.model.Conversation
import com.example.wmmessenger.data.model.ConversationType
import com.example.wmmessenger.data.model.Message
import kotlinx.coroutines.flow.Flow

interface MessagingRepository {
    fun observeConversations(): Flow<List<Conversation>>
    suspend fun fetchConversations(): Result<List<Conversation>>
    fun observeMessages(conversationId: String): Flow<List<Message>>
    suspend fun fetchMessages(conversationId: String): Result<List<Message>>
    suspend fun sendTextMessage(
        conversationId: String,
        content: String,
        replyToId: String? = null
    ): Result<Message>
    suspend fun sendImageMessage(
        conversationId: String,
        imageUrl: String,
        caption: String = ""
    ): Result<Message>
    suspend fun sendCustomActionMessage(
        conversationId: String,
        actionType: String,
        title: String,
        description: String? = null,
        actionData: Map<String, String> = emptyMap()
    ): Result<Message>
    suspend fun sendFileMessage(
        conversationId: String,
        fileUrl: String,
        fileName: String
    ): Result<Message>
    suspend fun sendAudioMessage(
        conversationId: String,
        audioUrl: String,
        durationMs: Long = 0
    ): Result<Message>
    suspend fun sendSystemMessage(
        conversationId: String,
        content: String
    ): Result<Message>
    suspend fun retryMessage(
        conversationId: String,
        messageId: String
    ): Result<Message>
    suspend fun createConversation(
        title: String,
        participantIds: List<String>,
        type: ConversationType = ConversationType.DIRECT
    ): Result<Conversation>
}
