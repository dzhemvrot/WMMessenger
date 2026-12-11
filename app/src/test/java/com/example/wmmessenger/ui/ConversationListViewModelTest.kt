package com.example.wmmessenger.ui

import com.example.wmmessenger.data.model.Conversation
import com.example.wmmessenger.data.model.ConversationType
import com.example.wmmessenger.data.model.Message
import com.example.wmmessenger.data.model.User
import com.example.wmmessenger.data.repository.MessagingRepository
import com.example.wmmessenger.ui.conversation.ConversationListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeMessagingRepository : MessagingRepository {
    private val sampleConversations = listOf(
        Conversation(
            id = "conv_1",
            title = "Alice Smith",
            type = ConversationType.DIRECT,
            participants = listOf(User(id = "user_2", username = "alice", displayName = "Alice Smith")),
            unreadCount = 2,
            updatedAt = System.currentTimeMillis() - 60000
        ),
        Conversation(
            id = "conv_2",
            title = "Project Alpha",
            type = ConversationType.GROUP,
            participants = listOf(User(id = "user_3", username = "bob", displayName = "Bob")),
            unreadCount = 0,
            updatedAt = System.currentTimeMillis() - 360000
        )
    )

    private val _flow = MutableStateFlow(sampleConversations)

    override fun observeConversations(): Flow<List<Conversation>> = _flow

    override suspend fun fetchConversations(): Result<List<Conversation>> = Result.success(sampleConversations)

    override fun observeMessages(conversationId: String): Flow<List<Message>> = flowOf(emptyList())

    override suspend fun fetchMessages(conversationId: String): Result<List<Message>> = Result.success(emptyList())

    override suspend fun sendTextMessage(
        conversationId: String,
        content: String,
        replyToId: String?
    ): Result<Message> = Result.failure(Exception("Not implemented"))

    override suspend fun sendImageMessage(
        conversationId: String,
        imageUrl: String,
        caption: String
    ): Result<Message> = Result.failure(Exception("Not implemented"))

    override suspend fun sendCustomActionMessage(
        conversationId: String,
        actionType: String,
        title: String,
        description: String?,
        actionData: Map<String, String>
    ): Result<Message> = Result.failure(Exception("Not implemented"))

    override suspend fun sendFileMessage(
        conversationId: String,
        fileUrl: String,
        fileName: String
    ): Result<Message> = Result.failure(Exception("Not implemented"))

    override suspend fun sendAudioMessage(
        conversationId: String,
        audioUrl: String,
        durationMs: Long
    ): Result<Message> = Result.failure(Exception("Not implemented"))

    override suspend fun sendSystemMessage(
        conversationId: String,
        content: String
    ): Result<Message> = Result.failure(Exception("Not implemented"))

    override suspend fun retryMessage(
        conversationId: String,
        messageId: String
    ): Result<Message> = Result.failure(Exception("Not implemented"))

    override suspend fun createConversation(
        title: String,
        participantIds: List<String>,
        type: ConversationType
    ): Result<Conversation> = Result.failure(Exception("Not implemented"))
}

@OptIn(ExperimentalCoroutinesApi::class)
class ConversationListViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeAuthRepository: FakeAuthRepository
    private lateinit var fakeMessagingRepository: FakeMessagingRepository
    private lateinit var viewModel: ConversationListViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeAuthRepository = FakeAuthRepository()
        fakeMessagingRepository = FakeMessagingRepository()
        viewModel = ConversationListViewModel(
            messagingRepository = fakeMessagingRepository,
            authRepository = fakeAuthRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testLoadConversationsSuccess() = runTest {
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.conversations.isNotEmpty())
        assertEquals(2, state.conversations.size)
        assertEquals(state.conversations.size, state.filteredConversations.size)
    }

    @Test
    fun testSearchFilteringByTitle() = runTest {
        viewModel.onSearchQueryChanged("Project Alpha")

        val state = viewModel.uiState.value
        assertEquals("Project Alpha", state.searchQuery)
        assertTrue(state.filteredConversations.all { it.title.contains("Project Alpha") })
        assertEquals(1, state.filteredConversations.size)
    }

    @Test
    fun testSearchFilteringByParticipant() = runTest {
        viewModel.onSearchQueryChanged("Alice")

        val state = viewModel.uiState.value
        assertEquals("Alice", state.searchQuery)
        assertEquals(1, state.filteredConversations.size)
    }

    @Test
    fun testSearchFilteringNoMatches() = runTest {
        viewModel.onSearchQueryChanged("NonExistentConversation12345")

        val state = viewModel.uiState.value
        assertTrue(state.filteredConversations.isEmpty())
    }

    @Test
    fun testClearSearchQueryRestoresAll() = runTest {
        viewModel.onSearchQueryChanged("Project Alpha")
        assertEquals(1, viewModel.uiState.value.filteredConversations.size)

        viewModel.onSearchQueryChanged("")
        assertEquals(viewModel.uiState.value.conversations.size, viewModel.uiState.value.filteredConversations.size)
    }
}
