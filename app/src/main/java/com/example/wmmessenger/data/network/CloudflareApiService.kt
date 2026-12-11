package com.example.wmmessenger.data.network

import com.example.wmmessenger.data.model.CloudflareApiResponse
import com.example.wmmessenger.data.model.Conversation
import com.example.wmmessenger.data.model.CreateConversationRequest
import com.example.wmmessenger.data.model.LoginRequest
import com.example.wmmessenger.data.model.LoginResponse
import com.example.wmmessenger.data.model.Message
import com.example.wmmessenger.data.model.RegisterRequest
import com.example.wmmessenger.data.model.SendMessageRequest
import com.example.wmmessenger.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CloudflareApiService {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<CloudflareApiResponse<LoginResponse>>

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<CloudflareApiResponse<LoginResponse>>

    @GET("auth/me")
    suspend fun getCurrentUser(): Response<CloudflareApiResponse<User>>

    @GET("conversations")
    suspend fun getConversations(): Response<CloudflareApiResponse<List<Conversation>>>

    @POST("conversations")
    suspend fun createConversation(
        @Body request: CreateConversationRequest
    ): Response<CloudflareApiResponse<Conversation>>

    @GET("conversations/{id}/messages")
    suspend fun getMessages(
        @Path("id") conversationId: String
    ): Response<CloudflareApiResponse<List<Message>>>

    @POST("conversations/{id}/messages")
    suspend fun sendMessage(
        @Path("id") conversationId: String,
        @Body request: SendMessageRequest
    ): Response<CloudflareApiResponse<Message>>
}
