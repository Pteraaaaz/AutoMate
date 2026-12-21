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
<<<<<<< HEAD

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<Unit>

    @POST("auth/login/firebase")
    suspend fun loginWithFirebase(
        @Body request: FirebaseLoginRequest
    ): Response<AuthResponse>

    @POST("auth/register/firebase")
    suspend fun registerWithFirebase(
        @Body request: FirebaseRegisterRequest
    ): Response<Unit>
=======
>>>>>>> b2440549ab7169251f2fdcbe740cbbf1094918cc
}