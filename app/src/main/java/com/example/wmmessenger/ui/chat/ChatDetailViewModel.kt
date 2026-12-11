package com.example.wmmessenger.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wmmessenger.data.model.CustomActionPayload
import com.example.wmmessenger.data.model.Message
import com.example.wmmessenger.data.repository.AuthRepository
import com.example.wmmessenger.data.repository.MessagingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatDetailViewModel(
    val conversationId: String,
    private val messagingRepository: MessagingRepository,
    private val authRepository: AuthRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatDetailUiState())
    val uiState: StateFlow<ChatDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository?.observeCurrentUser()?.collect { user ->
                if (user != null) {
                    _uiState.update { it.copy(currentUserId = user.id) }
                }
            }
        }
        observeData()
        fetchData()
    }

    private fun observeData() {
        viewModelScope.launch {
            messagingRepository.observeMessages(conversationId).collect { messageList ->
                _uiState.update { currentState ->
                    currentState.copy(
                        messages = messageList,
                        isLoading = false
                    )
                }
            }
        }

        viewModelScope.launch {
            messagingRepository.observeConversations().collect { conversationList ->
                val conv = conversationList.find { it.id == conversationId }
                if (conv != null) {
                    val otherParticipant = conv.participants.firstOrNull { it.id != _uiState.value.currentUserId }
                    val statusText = otherParticipant?.status?.name?.lowercase()
                        ?.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                        ?: "Online"

                    _uiState.update { currentState ->
                        currentState.copy(
                            conversation = conv,
                            recipientStatus = statusText
                        )
                    }
                }
            }
        }
    }

    fun fetchData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            messagingRepository.fetchMessages(conversationId)
            messagingRepository.fetchConversations()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onInputTextChanged(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun onSendMessage() {
        val content = _uiState.value.inputText.trim()
        if (content.isBlank()) return

        val replyToId = _uiState.value.replyingToMessage?.id
        _uiState.update { it.copy(inputText = "", replyingToMessage = null) }

        viewModelScope.launch {
            val result = messagingRepository.sendTextMessage(conversationId, content, replyToId)
            if (result.isFailure) {
                _uiState.update { it.copy(error = result.exceptionOrNull()?.message ?: "Failed to send message") }
            }
        }
    }

    fun sendImageMessage(imageUrl: String, caption: String = "") {
        viewModelScope.launch {
            val result = messagingRepository.sendImageMessage(conversationId, imageUrl, caption)
            if (result.isFailure) {
                _uiState.update { it.copy(error = result.exceptionOrNull()?.message ?: "Failed to send image") }
            }
        }
    }

    fun sendFileMessage(fileUrl: String, fileName: String) {
        viewModelScope.launch {
            val result = messagingRepository.sendFileMessage(conversationId, fileUrl, fileName)
            if (result.isFailure) {
                _uiState.update { it.copy(error = result.exceptionOrNull()?.message ?: "Failed to send file") }
            }
        }
    }

    fun sendAudioMessage(audioUrl: String, durationMs: Long = 0) {
        viewModelScope.launch {
            val result = messagingRepository.sendAudioMessage(conversationId, audioUrl, durationMs)
            if (result.isFailure) {
                _uiState.update { it.copy(error = result.exceptionOrNull()?.message ?: "Failed to send audio") }
            }
        }
    }

    fun sendCustomActionMessage(
        actionType: String,
        title: String,
        description: String? = null,
        actionData: Map<String, String> = emptyMap()
    ) {
        viewModelScope.launch {
            val result = messagingRepository.sendCustomActionMessage(
                conversationId = conversationId,
                actionType = actionType,
                title = title,
                description = description,
                actionData = actionData
            )
            if (result.isFailure) {
                _uiState.update { it.copy(error = result.exceptionOrNull()?.message ?: "Failed to send action") }
            }
        }
    }

    fun onRetryMessage(messageId: String) {
        viewModelScope.launch {
            val result = messagingRepository.retryMessage(conversationId, messageId)
            if (result.isFailure) {
                _uiState.update { it.copy(error = "Retry failed") }
            }
        }
    }

    fun onCustomActionClicked(message: Message, payload: CustomActionPayload) {
        viewModelScope.launch {
            messagingRepository.sendTextMessage(
                conversationId = conversationId,
                content = "Selected: ${payload.title ?: payload.actionType}",
                replyToId = message.id
            )
        }
    }

    fun onSelectReplyTo(message: Message?) {
        _uiState.update { it.copy(replyingToMessage = message) }
    }

    fun toggleAttachmentPicker(open: Boolean? = null) {
        _uiState.update { it.copy(isAttachmentPickerOpen = open ?: !it.isAttachmentPickerOpen) }
    }

    fun toggleCustomActionPicker(open: Boolean? = null) {
        _uiState.update { it.copy(isCustomActionPickerOpen = open ?: !it.isCustomActionPickerOpen) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
