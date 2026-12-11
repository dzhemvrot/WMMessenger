package com.example.wmmessenger.data.network

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenProvider: () -> String?,
    private val accountIdProvider: () -> String? = { null }
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val builder = originalRequest.newBuilder()

        val token = tokenProvider()
        if (!token.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $token")
        }

        val accountId = accountIdProvider()
        if (!accountId.isNullOrBlank()) {
            builder.header("X-Cloudflare-Account-Id", accountId)
        }

        builder.header("Accept", "application/json")
        builder.header("Content-Type", "application/json")

        return chain.proceed(builder.build())
    }
}
