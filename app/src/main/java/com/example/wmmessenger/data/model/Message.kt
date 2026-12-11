package com.example.wmmessenger.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.Serializable

enum class MessageType {
    TEXT,
    IMAGE,
    CUSTOM_ACTION,
    FILE,
    AUDIO,
    SYSTEM
}

enum class MessageStatus {
    SENDING,
    SENT,
    DELIVERED,
    READ,
    FAILED
}

@Serializable
@JsonClass(generateAdapter = true)
data class CustomActionPayload(
    @field:Json(name = "actionType") val actionType: String,
    @field:Json(name = "title") val title: String? = null,
    @field:Json(name = "description") val description: String? = null,
    @field:Json(name = "actionData") val actionData: Map<String, String> = emptyMap()
)

@Serializable
@JsonClass(generateAdapter = true)
data class Message(
    @field:Json(name = "id") val id: String,
    @field:Json(name = "conversationId") val conversationId: String,
    @field:Json(name = "senderId") val senderId: String,
    @field:Json(name = "senderName") val senderName: String,
    @field:Json(name = "senderAvatarUrl") val senderAvatarUrl: String? = null,
    @field:Json(name = "timestamp") val timestamp: Long = System.currentTimeMillis(),
    @field:Json(name = "type") val type: MessageType = MessageType.TEXT,
    @field:Json(name = "content") val content: String = "",
    @field:Json(name = "mediaUrl") val mediaUrl: String? = null,
    @field:Json(name = "customAction") val customAction: CustomActionPayload? = null,
    @field:Json(name = "status") val status: MessageStatus = MessageStatus.SENT,
    @field:Json(name = "replyToId") val replyToId: String? = null,
    @field:Json(name = "metadata") val metadata: Map<String, String> = emptyMap()
)
