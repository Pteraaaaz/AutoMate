package com.example.automate.data.api

import com.example.automate.data.model.UserProfileResponse
import retrofit2.Response
import retrofit2.http.GET

interface ProfileApi {

    @GET("users/profile")
    suspend fun getProfile(): Response<UserProfileResponse>
}