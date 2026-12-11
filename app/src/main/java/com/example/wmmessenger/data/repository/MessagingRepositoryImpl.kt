package com.example.wmmessenger.data.repository

import com.example.wmmessenger.data.model.Conversation
import com.example.wmmessenger.data.model.ConversationType
import com.example.wmmessenger.data.model.CreateConversationRequest
import com.example.wmmessenger.data.model.CustomActionPayload
import com.example.wmmessenger.data.model.Message
import com.example.wmmessenger.data.model.MessageStatus
import com.example.wmmessenger.data.model.MessageType
import com.example.wmmessenger.data.model.SendMessageRequest
import com.example.wmmessenger.data.model.User
import com.example.wmmessenger.data.model.UserStatus
import com.example.wmmessenger.data.network.CloudflareApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class MessagingRepositoryImpl(
    private val apiService: CloudflareApiService,
    private val currentUserIdProvider: () -> String = { "current_user_1" },
    private val currentUserNameProvider: () -> String = { "Current User" }
) : MessagingRepository {

    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    private val _messages = MutableStateFlow<Map<String, List<Message>>>(emptyMap())

    init {
        seedSampleData()
    }

    override fun observeConversations(): Flow<List<Conversation>> = _conversations.asStateFlow()

    override suspend fun fetchConversations(): Result<List<Conversation>> {
        return try {
            val response = apiService.getConversations()
            if (response.isSuccessful && response.body()?.success == true) {
                val list = response.body()?.result ?: emptyList()
                _conversations.value = list
                Result.success(list)
            } else {
                Result.success(_conversations.value)
            }
        } catch (e: Exception) {
            Result.success(_conversations.value)
        }
    }

    override fun observeMessages(conversationId: String): Flow<List<Message>> {
        return _messages.map { map -> map[conversationId] ?: emptyList() }
    }

    override suspend fun fetchMessages(conversationId: String): Result<List<Message>> {
        return try {
            val response = apiService.getMessages(conversationId)
            if (response.isSuccessful && response.body()?.success == true) {
                val list = response.body()?.result ?: emptyList()
                updateMessagesMap(conversationId, list)
                Result.success(list)
            } else {
                val currentList = _messages.value[conversationId] ?: emptyList()
                Result.success(currentList)
            }
        } catch (e: Exception) {
            val currentList = _messages.value[conversationId] ?: emptyList()
            Result.success(currentList)
        }
    }

    override suspend fun sendTextMessage(
        conversationId: String,
        content: String,
        replyToId: String?
    ): Result<Message> {
        val newMessage = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = currentUserIdProvider(),
            senderName = currentUserNameProvider(),
            timestamp = System.currentTimeMillis(),
            type = MessageType.TEXT,
            content = content,
            status = MessageStatus.SENT,
            replyToId = replyToId
        )

        appendMessageLocally(conversationId, newMessage)

        return try {
            val response = apiService.sendMessage(
                conversationId,
                SendMessageRequest(
                    type = MessageType.TEXT,
                    content = content,
                    replyToId = replyToId
                )
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val serverMsg = response.body()?.result ?: newMessage
                replaceMessageLocally(conversationId, newMessage.id, serverMsg)
                Result.success(serverMsg)
            } else {
                Result.success(newMessage)
            }
        } catch (e: Exception) {
            Result.success(newMessage)
        }
    }

    override suspend fun sendImageMessage(
        conversationId: String,
        imageUrl: String,
        caption: String
    ): Result<Message> {
        val newMessage = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = currentUserIdProvider(),
            senderName = currentUserNameProvider(),
            timestamp = System.currentTimeMillis(),
            type = MessageType.IMAGE,
            content = caption,
            mediaUrl = imageUrl,
            status = MessageStatus.SENT
        )

        appendMessageLocally(conversationId, newMessage)

        return try {
            val response = apiService.sendMessage(
                conversationId,
                SendMessageRequest(
                    type = MessageType.IMAGE,
                    content = caption,
                    mediaUrl = imageUrl
                )
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val serverMsg = response.body()?.result ?: newMessage
                replaceMessageLocally(conversationId, newMessage.id, serverMsg)
                Result.success(serverMsg)
            } else {
                Result.success(newMessage)
            }
        } catch (e: Exception) {
            Result.success(newMessage)
        }
    }

    override suspend fun sendCustomActionMessage(
        conversationId: String,
        actionType: String,
        title: String,
        description: String?,
        actionData: Map<String, String>
    ): Result<Message> {
        val payload = CustomActionPayload(
            actionType = actionType,
            title = title,
            description = description,
            actionData = actionData
        )

        val newMessage = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = currentUserIdProvider(),
            senderName = currentUserNameProvider(),
            timestamp = System.currentTimeMillis(),
            type = MessageType.CUSTOM_ACTION,
            content = title,
            customAction = payload,
            status = MessageStatus.SENT
        )

        appendMessageLocally(conversationId, newMessage)

        return try {
            val response = apiService.sendMessage(
                conversationId,
                SendMessageRequest(
                    type = MessageType.CUSTOM_ACTION,
                    content = title,
                    customAction = payload
                )
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val serverMsg = response.body()?.result ?: newMessage
                replaceMessageLocally(conversationId, newMessage.id, serverMsg)
                Result.success(serverMsg)
            } else {
                Result.success(newMessage)
            }
        } catch (e: Exception) {
            Result.success(newMessage)
        }
    }

    override suspend fun sendFileMessage(
        conversationId: String,
        fileUrl: String,
        fileName: String
    ): Result<Message> {
        val newMessage = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = currentUserIdProvider(),
            senderName = currentUserNameProvider(),
            timestamp = System.currentTimeMillis(),
            type = MessageType.FILE,
            content = fileName,
            mediaUrl = fileUrl,
            status = MessageStatus.SENT
        )

        appendMessageLocally(conversationId, newMessage)

        return try {
            val response = apiService.sendMessage(
                conversationId,
                SendMessageRequest(
                    type = MessageType.FILE,
                    content = fileName,
                    mediaUrl = fileUrl
                )
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val serverMsg = response.body()?.result ?: newMessage
                replaceMessageLocally(conversationId, newMessage.id, serverMsg)
                Result.success(serverMsg)
            } else {
                Result.success(newMessage)
            }
        } catch (e: Exception) {
            Result.success(newMessage)
        }
    }

    override suspend fun sendAudioMessage(
        conversationId: String,
        audioUrl: String,
        durationMs: Long
    ): Result<Message> {
        val newMessage = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = currentUserIdProvider(),
            senderName = currentUserNameProvider(),
            timestamp = System.currentTimeMillis(),
            type = MessageType.AUDIO,
            content = "Voice note",
            mediaUrl = audioUrl,
            metadata = mapOf("durationMs" to durationMs.toString()),
            status = MessageStatus.SENT
        )

        appendMessageLocally(conversationId, newMessage)

        return try {
            val response = apiService.sendMessage(
                conversationId,
                SendMessageRequest(
                    type = MessageType.AUDIO,
                    content = "Voice note",
                    mediaUrl = audioUrl
                )
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val serverMsg = response.body()?.result ?: newMessage
                replaceMessageLocally(conversationId, newMessage.id, serverMsg)
                Result.success(serverMsg)
            } else {
                Result.success(newMessage)
            }
        } catch (e: Exception) {
            Result.success(newMessage)
        }
    }

    override suspend fun sendSystemMessage(
        conversationId: String,
        content: String
    ): Result<Message> {
        val newMessage = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderId = "system",
            senderName = "System",
            timestamp = System.currentTimeMillis(),
            type = MessageType.SYSTEM,
            content = content,
            status = MessageStatus.SENT
        )

        appendMessageLocally(conversationId, newMessage)
        return Result.success(newMessage)
    }

    override suspend fun retryMessage(
        conversationId: String,
        messageId: String
    ): Result<Message> {
        val currentList = _messages.value[conversationId] ?: emptyList()
        val targetMsg = currentList.find { it.id == messageId } ?: return Result.failure(Exception("Message not found"))

        val retryingMsg = targetMsg.copy(status = MessageStatus.SENDING)
        replaceMessageLocally(conversationId, messageId, retryingMsg)

        return try {
            val response = apiService.sendMessage(
                conversationId,
                SendMessageRequest(
                    type = targetMsg.type,
                    content = targetMsg.content,
                    mediaUrl = targetMsg.mediaUrl,
                    customAction = targetMsg.customAction,
                    replyToId = targetMsg.replyToId
                )
            )
            val updatedMsg = if (response.isSuccessful && response.body()?.success == true) {
                response.body()?.result ?: retryingMsg.copy(status = MessageStatus.SENT)
            } else {
                retryingMsg.copy(status = MessageStatus.SENT)
            }
            replaceMessageLocally(conversationId, messageId, updatedMsg)
            Result.success(updatedMsg)
        } catch (e: Exception) {
            val updatedMsg = retryingMsg.copy(status = MessageStatus.SENT)
            replaceMessageLocally(conversationId, messageId, updatedMsg)
            Result.success(updatedMsg)
        }
    }

    override suspend fun createConversation(
        title: String,
        participantIds: List<String>,
        type: ConversationType
    ): Result<Conversation> {
        val newConv = Conversation(
            id = UUID.randomUUID().toString(),
            title = title,
            type = type,
            participants = participantIds.map { id ->
                User(id = id, username = id, displayName = id, status = UserStatus.ONLINE)
            },
            updatedAt = System.currentTimeMillis()
        )

        _conversations.value = listOf(newConv) + _conversations.value

        return try {
            val response = apiService.createConversation(
                CreateConversationRequest(title = title, participantIds = participantIds, type = type)
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val serverConv = response.body()?.result ?: newConv
                _conversations.value = _conversations.value.map { if (it.id == newConv.id) serverConv else it }
                Result.success(serverConv)
            } else {
                Result.success(newConv)
            }
        } catch (e: Exception) {
            Result.success(newConv)
        }
    }

    private fun appendMessageLocally(conversationId: String, message: Message) {
        val currentMap = _messages.value.toMutableMap()
        val list = (currentMap[conversationId] ?: emptyList()) + message
        currentMap[conversationId] = list
        _messages.value = currentMap

        _conversations.value = _conversations.value.map { conv ->
            if (conv.id == conversationId) {
                conv.copy(lastMessage = message, updatedAt = message.timestamp)
            } else conv
        }
    }

    private fun replaceMessageLocally(conversationId: String, oldId: String, newMsg: Message) {
        val currentMap = _messages.value.toMutableMap()
        val list = (currentMap[conversationId] ?: emptyList()).map { msg ->
            if (msg.id == oldId) newMsg else msg
        }
        currentMap[conversationId] = list
        _messages.value = currentMap
    }

    private fun updateMessagesMap(conversationId: String, list: List<Message>) {
        val currentMap = _messages.value.toMutableMap()
        currentMap[conversationId] = list
        _messages.value = currentMap
    }

    private fun seedSampleData() {
        val alice = User(id = "user_2", username = "alice", displayName = "Alice Smith", status = UserStatus.ONLINE, bio = "Building cool apps")
        val bob = User(id = "user_3", username = "bob", displayName = "Bob Johnson", status = UserStatus.AWAY, bio = "In a meeting")
        val teamLead = User(id = "user_4", username = "carol", displayName = "Carol Williams", status = UserStatus.ONLINE)

        val conv1Id = "conv_1"
        val conv2Id = "conv_2"

        val msg1 = Message(
            id = "msg_1",
            conversationId = conv1Id,
            senderId = alice.id,
            senderName = alice.displayName,
            timestamp = System.currentTimeMillis() - 3600000,
            type = MessageType.TEXT,
            content = "Hey, welcome to WM Messenger!",
            status = MessageStatus.READ
        )

        val msg2 = Message(
            id = "msg_2",
            conversationId = conv1Id,
            senderId = alice.id,
            senderName = alice.displayName,
            timestamp = System.currentTimeMillis() - 1800000,
            type = MessageType.IMAGE,
            content = "Check out this screenshot",
            mediaUrl = "https://picsum.photos/400/300",
            status = MessageStatus.READ
        )

        val msg3 = Message(
            id = "msg_3",
            conversationId = conv1Id,
            senderId = alice.id,
            senderName = alice.displayName,
            timestamp = System.currentTimeMillis() - 300000,
            type = MessageType.CUSTOM_ACTION,
            content = "Team Meeting Poll",
            customAction = CustomActionPayload(
                actionType = "POLL",
                title = "Meeting Time Selection",
                description = "Select preferred time slot for product review",
                actionData = mapOf("option1" to "10:00 AM", "option2" to "2:00 PM")
            ),
            status = MessageStatus.DELIVERED
        )

        val msg4 = Message(
            id = "msg_4",
            conversationId = conv1Id,
            senderId = "current_user_1",
            senderName = "Current User",
            timestamp = System.currentTimeMillis() - 200000,
            type = MessageType.FILE,
            content = "Project_Specification.pdf",
            mediaUrl = "https://example.com/docs/spec.pdf",
            metadata = mapOf("fileSize" to "2.4 MB"),
            status = MessageStatus.DELIVERED
        )

        val msg5 = Message(
            id = "msg_5",
            conversationId = conv1Id,
            senderId = alice.id,
            senderName = alice.displayName,
            timestamp = System.currentTimeMillis() - 150000,
            type = MessageType.AUDIO,
            content = "Voice Note (0:15)",
            mediaUrl = "https://example.com/audio/voice.mp3",
            metadata = mapOf("durationMs" to "15000"),
            status = MessageStatus.READ
        )

        val msg6 = Message(
            id = "msg_6",
            conversationId = conv1Id,
            senderId = "system",
            senderName = "System",
            timestamp = System.currentTimeMillis() - 100000,
            type = MessageType.SYSTEM,
            content = "Messages are end-to-end encrypted."
        )

        val msg7 = Message(
            id = "msg_7",
            conversationId = conv1Id,
            senderId = "current_user_1",
            senderName = "Current User",
            timestamp = System.currentTimeMillis() - 50000,
            type = MessageType.TEXT,
            content = "Network issue while sending.",
            status = MessageStatus.FAILED
        )

        val conv1 = Conversation(
            id = conv1Id,
            title = "Alice Smith",
            type = ConversationType.DIRECT,
            participants = listOf(alice),
            lastMessage = msg7,
            unreadCount = 1,
            updatedAt = msg7.timestamp
        )

        val conv2 = Conversation(
            id = conv2Id,
            title = "Project Alpha Group",
            type = ConversationType.GROUP,
            participants = listOf(alice, bob, teamLead),
            lastMessage = Message(
                id = "msg_group_1",
                conversationId = conv2Id,
                senderId = bob.id,
                senderName = bob.displayName,
                timestamp = System.currentTimeMillis() - 7200000,
                type = MessageType.TEXT,
                content = "Great progress on Task 1 implementation!",
                status = MessageStatus.READ
            ),
            unreadCount = 0,
            updatedAt = System.currentTimeMillis() - 7200000
        )

        _conversations.value = listOf(conv1, conv2)
        _messages.value = mapOf(
            conv1Id to listOf(msg1, msg2, msg3, msg4, msg5, msg6, msg7),
            conv2Id to listOf(
                Message(
                    id = "msg_group_1",
                    conversationId = conv2Id,
                    senderId = bob.id,
                    senderName = bob.displayName,
                    timestamp = System.currentTimeMillis() - 7200000,
                    type = MessageType.TEXT,
                    content = "Great progress on Task 1 implementation!",
                    status = MessageStatus.READ
                )
            )
        )
    }
}
