package com.example.automate.data.api

import com.example.automate.data.model.UserProfileResponse
import com.example.automate.data.model.UpdateProfileRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH

interface ProfileApi {

    @GET("users/profile")
    suspend fun getProfile(): Response<UserProfileResponse>

    @PATCH("users/profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Response<UserProfileResponse>
}
