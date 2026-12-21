package com.example.automate.data.api

import com.example.automate.data.model.MitraLoginRequest
import com.example.automate.data.model.MitraLoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface MitraApi {

    @POST("mitra/login")
    suspend fun login(@Body request: MitraLoginRequest): Response<MitraLoginResponse>
}
