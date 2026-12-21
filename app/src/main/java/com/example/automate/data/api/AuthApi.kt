package com.example.automate.data.api

import com.example.automate.data.model.AuthResponse
import com.example.automate.data.model.LoginRequest
import com.example.automate.data.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<okhttp3.ResponseBody>

    @POST("auth/login")
    suspend fun loginWithEmail(
        @Body request: LoginRequest
    ): Response<AuthResponse>
}