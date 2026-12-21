
package com.example.automate.data.repository

import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.AuthResponse
import com.example.automate.data.model.LoginRequest
import com.example.automate.data.model.RegisterRequest

class AuthRepository {

    suspend fun register(
        name: String,
        email: String,
        password: String,
        phoneNumber: String
    ) {
        val response = ApiClient.authApi.register(
            RegisterRequest(
                name = name,
                email = email,
                password = password,
                phoneNumber = phoneNumber
            )
        )

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Registration failed: ${response.code()}"
            )
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): AuthResponse {
        val response = ApiClient.authApi.loginWithEmail(
            LoginRequest(
                email = email,
                password = password
            )
        )

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Login failed: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Empty login response")
    }
}
