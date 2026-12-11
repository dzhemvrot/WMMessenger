package com.example.wmmessenger.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.Serializable

@Serializable
@JsonClass(generateAdapter = true)
data class CloudflareApiResponse<T>(
    @field:Json(name = "success") val success: Boolean = true,
    @field:Json(name = "errors") val errors: List<CloudflareApiError> = emptyList(),
    @field:Json(name = "messages") val messages: List<String> = emptyList(),
    @field:Json(name = "result") val result: T? = null
)

@Serializable
@JsonClass(generateAdapter = true)
data class CloudflareApiError(
    @field:Json(name = "code") val code: Int,
    @field:Json(name = "message") val message: String
)

@Serializable
@JsonClass(generateAdapter = true)
data class LoginRequest(
    @field:Json(name = "email") val email: String,
    @field:Json(name = "password") val password: String
)

@Serializable
@JsonClass(generateAdapter = true)
data class LoginResponse(
    @field:Json(name = "token") val token: String,
    @field:Json(name = "user") val user: User,
    @field:Json(name = "refreshToken") val refreshToken: String? = null
)

@Serializable
@JsonClass(generateAdapter = true)
data class RegisterRequest(
    @field:Json(name = "username") val username: String,
    @field:Json(name = "displayName") val displayName: String,
    @field:Json(name = "email") val email: String,
    @field:Json(name = "password") val password: String
)

@Serializable
@JsonClass(generateAdapter = true)
data class CreateConversationRequest(
    @field:Json(name = "title") val title: String,
    @field:Json(name = "participantIds") val participantIds: List<String>,
    @field:Json(name = "type") val type: ConversationType = ConversationType.DIRECT
)

@Serializable
@JsonClass(generateAdapter = true)
data class SendMessageRequest(
    @field:Json(name = "type") val type: MessageType = MessageType.TEXT,
    @field:Json(name = "content") val content: String = "",
    @field:Json(name = "mediaUrl") val mediaUrl: String? = null,
    @field:Json(name = "customAction") val customAction: CustomActionPayload? = null,
    @field:Json(name = "replyToId") val replyToId: String? = null
)
