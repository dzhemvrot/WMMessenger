package com.example.wmmessenger.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.Serializable

enum class UserStatus {
    ONLINE,
    OFFLINE,
    AWAY,
    BUSY
}

@Serializable
@JsonClass(generateAdapter = true)
data class User(
    @field:Json(name = "id") val id: String,
    @field:Json(name = "username") val username: String,
    @field:Json(name = "displayName") val displayName: String,
    @field:Json(name = "email") val email: String? = null,
    @field:Json(name = "avatarUrl") val avatarUrl: String? = null,
    @field:Json(name = "status") val status: UserStatus = UserStatus.OFFLINE,
    @field:Json(name = "bio") val bio: String? = null,
    @field:Json(name = "lastSeen") val lastSeen: Long? = null,
)
