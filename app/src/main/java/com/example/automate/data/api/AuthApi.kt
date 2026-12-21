package com.example.automate.data.api

import com.example.automate.data.model.AuthResponse
import com.example.automate.data.model.FirebaseLoginRequest
import com.example.automate.data.model.FirebaseRegisterRequest
import com.example.automate.data.model.LoginRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun loginWithEmail(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("auth/login/firebase")
    suspend fun loginWithFirebase(
        @Body request: FirebaseLoginRequest
    ): Response<AuthResponse>

    @POST("auth/register/firebase")
    suspend fun registerWithFirebase(
        @Body request: FirebaseRegisterRequest
    ): Response<Unit>
}