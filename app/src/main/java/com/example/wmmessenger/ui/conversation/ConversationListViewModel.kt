package com.example.wmmessenger.ui.conversation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wmmessenger.data.model.Conversation
import com.example.wmmessenger.data.repository.AuthRepository
import com.example.wmmessenger.data.repository.MessagingRepository
import com.example.wmmessenger.data.model.ConversationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConversationListViewModel(
    private val messagingRepository: MessagingRepository? = null,
    private val authRepository: AuthRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConversationListUiState())
    val uiState: StateFlow<ConversationListUiState> = _uiState.asStateFlow()

    init {
        loadConversations()
        observeCurrentUser()
        refreshConversations()
    }

    private fun observeCurrentUser() {
        viewModelScope.launch {
            authRepository?.observeCurrentUser()?.collect { user ->
                if (user != null) {
                    _uiState.update { it.copy(currentUserDisplayName = user.displayName.ifBlank { user.username }) }
                }
            }
        }
    }

    fun loadConversations() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            if (messagingRepository != null) {
                messagingRepository.observeConversations().collect { conversations ->
                    val sorted = conversations.sortedByDescending { it.updatedAt }
                    _uiState.update { state ->
                        state.copy(
                            conversations = sorted,
                            filteredConversations = filterConversations(sorted, state.searchQuery),
                            isLoading = false
                        )
                    }
                }
            } else {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        conversations = emptyList(),
                        filteredConversations = emptyList()
                    )
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredConversations = filterConversations(state.conversations, query)
            )
        }
    }

    fun createChat(title: String, otherUsername: String, onSuccess: () -> Unit = {}) {
        val cleanTitle = title.trim()
        val cleanUser = otherUsername.trim()
        if (cleanTitle.isBlank() || cleanUser.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter a chat name and a username") }
            return
        }

        viewModelScope.launch {
            val result = messagingRepository?.createConversation(
                title = cleanTitle,
                participantIds = listOf(cleanUser),
                type = ConversationType.DIRECT
            )
            result?.onSuccess { onSuccess() }
            result?.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun refreshConversations() {
        _uiState.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            messagingRepository?.fetchConversations()
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    private fun filterConversations(
        list: List<Conversation>,
        query: String
    ): List<Conversation> {
        if (query.isBlank()) return list
        val lowercaseQuery = query.lowercase()
        return list.filter { conv ->
            conv.title.lowercase().contains(lowercaseQuery) ||
                    conv.participants.any {
                        it.displayName.lowercase().contains(lowercaseQuery) ||
                                it.username.lowercase().contains(lowercaseQuery)
                    } ||
                    (conv.lastMessage?.content?.lowercase()?.contains(lowercaseQuery) == true)
        }
    }
}
