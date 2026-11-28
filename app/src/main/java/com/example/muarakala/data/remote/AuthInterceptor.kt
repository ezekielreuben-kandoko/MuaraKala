package com.example.muarakala.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp Interceptor attaching the authenticated Admin Bearer token and standard PostgreSQL REST API headers.
 */
class AuthInterceptor(
    private val tokenProvider: () -> String?
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")
            .header("X-Client-App", "MuaraKala-Android-Client/1.0")
            .header("X-Database-Engine", "PostgreSQL-16")

        val token = tokenProvider()
        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}
