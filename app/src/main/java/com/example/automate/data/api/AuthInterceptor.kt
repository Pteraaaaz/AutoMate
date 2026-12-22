package com.example.automate.data.api

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.example.automate.auth.AuthActivity
import com.example.automate.core.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: SessionManager,
    private val appContext: Context
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Authentication endpoints do not require the backend JWT.
        val path = originalRequest.url.encodedPath
        if (path.startsWith("/auth/") || path == "/mitra/login") {
            return chain.proceed(originalRequest)
        }

        val token = sessionManager.getAccessToken()

        android.util.Log.d(
            "AuthInterceptor",
            "Request: ${originalRequest.url.encodedPath}"
        )

        android.util.Log.d(
            "AuthInterceptor",
            "Token exists: ${!token.isNullOrBlank()}"
        )

        android.util.Log.d(
            "AuthInterceptor",
            "Logged in: ${sessionManager.isLoggedIn()}"
        )

        if (token.isNullOrBlank()) {
            android.util.Log.e(
                "AuthInterceptor",
                "No access token found!"
            )

            return chain.proceed(originalRequest)
        }

        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        val response = chain.proceed(authenticatedRequest)

        android.util.Log.d(
            "AuthInterceptor",
            "HTTP response: ${response.code}"
        )

        // Token kedaluwarsa atau tidak valid: keluarkan akun dan arahkan ke halaman login
        if (response.code == 401 && sessionManager.isLoggedIn()) {
            sessionManager.logout()
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(appContext, "Sesi berakhir, silakan login lagi.", Toast.LENGTH_LONG).show()
                appContext.startActivity(
                    Intent(appContext, AuthActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
            }
        }
        return response
    }
}
