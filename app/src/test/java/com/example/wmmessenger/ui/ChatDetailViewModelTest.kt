package com.example.wmmessenger.ui

import com.example.wmmessenger.data.model.Conversation
import com.example.wmmessenger.data.model.ConversationType
import com.example.wmmessenger.data.model.CustomActionPayload
import com.example.wmmessenger.data.model.Message
import com.example.wmmessenger.data.model.MessageStatus
import com.example.wmmessenger.data.model.MessageType
import com.example.wmmessenger.data.model.User
import com.example.wmmessenger.data.repository.MessagingRepository
import com.example.wmmessenger.ui.chat.ChatDetailViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

class TestableMessagingRepository : MessagingRepository {
    private val initialMessages = mutableListOf(
        Message(
            id = "msg_1",
            conversationId = "conv_1",
            senderId = "user_2",
            senderName = "Alice Smith",
            type = MessageType.TEXT,
            content = "Hello there!"
        ),
        Message(
            id = "msg_2",
            conversationId = "conv_1",
            senderId = "current_user_1",
            senderName = "Me",
            type = MessageType.TEXT,
            content = "Failed message",
            status = MessageStatus.FAILED
        )
    )

    private val sampleConv = Conversation(
        id = "conv_1",
        title = "Alice Smith",
        type = ConversationType.DIRECT,
        participants = listOf(User(id = "user_2", username = "alice", displayName = "Alice Smith"))
    )

    private val _conversationsFlow = MutableStateFlow(listOf(sampleConv))
    private val _messagesFlow = MutableStateFlow<List<Message>>(initialMessages)

    override fun observeConversations(): Flow<List<Conversation>> = _conversationsFlow

    override suspend fun fetchConversations(): Result<List<Conversation>> = Result.success(_conversationsFlow.value)

    override fun observeMessages(conversationId: String): Flow<List<Message>> = _messagesFlow

    override suspend fun fetchMessages(conversationId: String): Result<List<Message>> = Result.success(_messagesFlow.value)

    override suspend fun sendTextMessage(
        conversationId: String,
        content: String,
        replyToId: String?
    ): Result<Message> {
        val msg = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = "current_user_1",
            senderName = "Current User",
            type = MessageType.TEXT,
            content = content,
            replyToId = replyToId,
            status = MessageStatus.SENT
        )
        _messagesFlow.value = _messagesFlow.value + msg
        return Result.success(msg)
    }

    override suspend fun sendImageMessage(
        conversationId: String,
        imageUrl: String,
        caption: String
    ): Result<Message> {
        val msg = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = "current_user_1",
            senderName = "Current User",
            type = MessageType.IMAGE,
            content = caption,
            mediaUrl = imageUrl,
            status = MessageStatus.SENT
        )
        _messagesFlow.value = _messagesFlow.value + msg
        return Result.success(msg)
    }

    override suspend fun sendCustomActionMessage(
        conversationId: String,
        actionType: String,
        title: String,
        description: String?,
        actionData: Map<String, String>
    ): Result<Message> {
        val msg = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = "current_user_1",
            senderName = "Current User",
            type = MessageType.CUSTOM_ACTION,
            content = title,
            customAction = CustomActionPayload(actionType, title, description, actionData),
            status = MessageStatus.SENT
        )
        _messagesFlow.value = _messagesFlow.value + msg
        return Result.success(msg)
    }

    override suspend fun sendFileMessage(
        conversationId: String,
        fileUrl: String,
        fileName: String
    ): Result<Message> {
        val msg = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = "current_user_1",
            senderName = "Current User",
            type = MessageType.FILE,
            content = fileName,
            mediaUrl = fileUrl,
            status = MessageStatus.SENT
        )
        _messagesFlow.value = _messagesFlow.value + msg
        return Result.success(msg)
    }

    override suspend fun sendAudioMessage(
        conversationId: String,
        audioUrl: String,
        durationMs: Long
    ): Result<Message> {
        val msg = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = "current_user_1",
            senderName = "Current User",
            type = MessageType.AUDIO,
            content = "Voice note",
            mediaUrl = audioUrl,
            metadata = mapOf("durationMs" to durationMs.toString()),
            status = MessageStatus.SENT
        )
        _messagesFlow.value = _messagesFlow.value + msg
        return Result.success(msg)
    }

    override suspend fun sendSystemMessage(
        conversationId: String,
        content: String
    ): Result<Message> {
        val msg = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = "system",
            senderName = "System",
            type = MessageType.SYSTEM,
            content = content,
            status = MessageStatus.SENT
        )
        _messagesFlow.value = _messagesFlow.value + msg
        return Result.success(msg)
    }

    override suspend fun retryMessage(
        conversationId: String,
        messageId: String
    ): Result<Message> {
        val updated = _messagesFlow.value.map {
            if (it.id == messageId) it.copy(status = MessageStatus.SENT) else it
        }
        _messagesFlow.value = updated
        val target = updated.find { it.id == messageId } ?: return Result.failure(Exception("Not found"))
        return Result.success(target)
    }

    override suspend fun createConversation(
        title: String,
        participantIds: List<String>,
        type: ConversationType
    ): Result<Conversation> = Result.failure(Exception("Not implemented"))
}

@OptIn(ExperimentalCoroutinesApi::class)
class ChatDetailViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var messagingRepository: TestableMessagingRepository
    private lateinit var viewModel: ChatDetailViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        messagingRepository = TestableMessagingRepository()
        viewModel = ChatDetailViewModel(
            conversationId = "conv_1",
            messagingRepository = messagingRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialDataLoading() = runTest {
        val state = viewModel.uiState.value
        assertEquals("conv_1", viewModel.conversationId)
        assertEquals(2, state.messages.size)
        assertEquals("Alice Smith", state.conversation?.title)
    }

    @Test
    fun testSendTextMessage() = runTest {
        viewModel.onInputTextChanged("Hello from unit test!")
        assertEquals("Hello from unit test!", viewModel.uiState.value.inputText)

        viewModel.onSendMessage()

        val state = viewModel.uiState.value
        assertEquals("", state.inputText)
        assertTrue(state.messages.any { it.content == "Hello from unit test!" })
    }

    @Test
    fun testSendImageMessage() = runTest {
        viewModel.sendImageMessage("https://example.com/photo.jpg", "Test Photo")

        val state = viewModel.uiState.value
        val imgMsg = state.messages.find { it.type == MessageType.IMAGE }
        assertNotNull(imgMsg)
        assertEquals("https://example.com/photo.jpg", imgMsg?.mediaUrl)
        assertEquals("Test Photo", imgMsg?.content)
    }

    @Test
    fun testSendFileMessage() = runTest {
        viewModel.sendFileMessage("https://example.com/doc.pdf", "doc.pdf")

        val state = viewModel.uiState.value
        val fileMsg = state.messages.find { it.type == MessageType.FILE }
        assertNotNull(fileMsg)
        assertEquals("doc.pdf", fileMsg?.content)
    }

    @Test
    fun testSendAudioMessage() = runTest {
        viewModel.sendAudioMessage("https://example.com/voice.mp3", 15000L)

        val state = viewModel.uiState.value
        val audioMsg = state.messages.find { it.type == MessageType.AUDIO }
        assertNotNull(audioMsg)
        assertEquals("15000", audioMsg?.metadata?.get("durationMs"))
    }

    @Test
    fun testSendCustomActionMessage() = runTest {
        viewModel.sendCustomActionMessage(
            actionType = "POLL",
            title = "Lunch Preference",
            description = "Choose lunch place",
            actionData = mapOf("1" to "Pizza", "2" to "Sushi")
        )

        val state = viewModel.uiState.value
        val actionMsg = state.messages.find { it.type == MessageType.CUSTOM_ACTION }
        assertNotNull(actionMsg)
        assertEquals("POLL", actionMsg?.customAction?.actionType)
        assertEquals("Lunch Preference", actionMsg?.customAction?.title)
    }

    @Test
    fun testRetryFailedMessage() = runTest {
        val failedMsg = viewModel.uiState.value.messages.find { it.status == MessageStatus.FAILED }
        assertNotNull(failedMsg)

        viewModel.onRetryMessage(failedMsg!!.id)

        val updatedMsg = viewModel.uiState.value.messages.find { it.id == failedMsg.id }
        assertEquals(MessageStatus.SENT, updatedMsg?.status)
    }

    @Test
    fun testTogglePickers() {
        assertFalse(viewModel.uiState.value.isAttachmentPickerOpen)
        viewModel.toggleAttachmentPicker(true)
        assertTrue(viewModel.uiState.value.isAttachmentPickerOpen)

        assertFalse(viewModel.uiState.value.isCustomActionPickerOpen)
        viewModel.toggleCustomActionPicker(true)
        assertTrue(viewModel.uiState.value.isCustomActionPickerOpen)
    }

    @Test
    fun testSelectReplyToMessage() {
        val targetMsg = viewModel.uiState.value.messages.first()
        viewModel.onSelectReplyTo(targetMsg)
        assertEquals(targetMsg, viewModel.uiState.value.replyingToMessage)

        viewModel.onSelectReplyTo(null)
        assertNull(viewModel.uiState.value.replyingToMessage)
    }
}
