package com.example.wmmessenger.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.Serializable

enum class ConversationType {
    DIRECT,
    GROUP,
    CHANNEL
}

@Serializable
@JsonClass(generateAdapter = true)
data class Conversation(
    @field:Json(name = "id") val id: String,
    @field:Json(name = "title") val title: String,
    @field:Json(name = "type") val type: ConversationType = ConversationType.DIRECT,
    @field:Json(name = "participants") val participants: List<User> = emptyList(),
    @field:Json(name = "lastMessage") val lastMessage: Message? = null,
    @field:Json(name = "unreadCount") val unreadCount: Int = 0,
    @field:Json(name = "updatedAt") val updatedAt: Long = System.currentTimeMillis(),
    @field:Json(name = "avatarUrl") val avatarUrl: String? = null,
    @field:Json(name = "metadata") val metadata: Map<String, String> = emptyMap()
)
