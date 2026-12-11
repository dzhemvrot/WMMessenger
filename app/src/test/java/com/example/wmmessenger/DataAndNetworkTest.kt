package com.example.wmmessenger

import com.example.wmmessenger.data.model.ConversationType
import com.example.wmmessenger.data.model.MessageStatus
import com.example.wmmessenger.data.model.MessageType
import com.example.wmmessenger.data.network.CloudflareApiClient
import com.example.wmmessenger.data.repository.AuthRepositoryImpl
import com.example.wmmessenger.data.repository.MessagingRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DataAndNetworkTest {

    private lateinit var apiClient: CloudflareApiClient
    private lateinit var authRepository: AuthRepositoryImpl
    private lateinit var messagingRepository: MessagingRepositoryImpl

    @Before
    fun setUp() {
        apiClient = CloudflareApiClient(
            tokenProvider = { "test-bearer-token" },
            accountIdProvider = { "test-account-id" }
        )
        authRepository = AuthRepositoryImpl(apiClient.apiService)
        messagingRepository = MessagingRepositoryImpl(apiClient.apiService)
    }

    @Test
    fun testAuthRepositoryLoginFallback() = runBlocking {
        val result = authRepository.login("test@example.com", "password123")
        assertTrue(result.isSuccess)
        val user = result.getOrNull()
        assertNotNull(user)
        assertEquals("test@example.com", user?.email)
        assertEquals("test", user?.username)
        assertTrue(authRepository.isLoggedIn())
    }

    @Test
    fun testMessagingRepositoryConversationsAndMessages() = runBlocking {
        val conversations = messagingRepository.observeConversations().first()
        assertTrue(conversations.isNotEmpty())

        val firstConv = conversations.first()
        val messages = messagingRepository.observeMessages(firstConv.id).first()
        assertTrue(messages.isNotEmpty())
    }

    @Test
    fun testSendTextMessage() = runBlocking {
        val conversations = messagingRepository.observeConversations().first()
        val convId = conversations.first().id

        val sendResult = messagingRepository.sendTextMessage(convId, "Hello world!")
        assertTrue(sendResult.isSuccess)

        val sentMsg = sendResult.getOrNull()
        assertNotNull(sentMsg)
        assertEquals("Hello world!", sentMsg?.content)
        assertEquals(MessageType.TEXT, sentMsg?.type)

        val updatedMessages = messagingRepository.observeMessages(convId).first()
        assertTrue(updatedMessages.any { it.id == sentMsg?.id })
    }

    @Test
    fun testSendCustomActionMessage() = runBlocking {
        val conversations = messagingRepository.observeConversations().first()
        val convId = conversations.first().id

        val sendResult = messagingRepository.sendCustomActionMessage(
            conversationId = convId,
            actionType = "POLL_VOTE",
            title = "Voted Option A",
            description = "User voted for Option A",
            actionData = mapOf("vote" to "Option A")
        )
        assertTrue(sendResult.isSuccess)

        val customMsg = sendResult.getOrNull()
        assertNotNull(customMsg)
        assertEquals(MessageType.CUSTOM_ACTION, customMsg?.type)
        assertEquals("POLL_VOTE", customMsg?.customAction?.actionType)
        assertEquals("Option A", customMsg?.customAction?.actionData?.get("vote"))
    }
}
