package com.example.automate.data.api

import com.example.automate.core.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Authentication endpoints do not require the backend JWT.
        if (originalRequest.url.encodedPath.startsWith("/auth/")) {
            return chain.proceed(originalRequest)
        }

        val token = sessionManager.getAccessToken()
            ?: return chain.proceed(originalRequest)

        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(authenticatedRequest)
    }
}
