package com.example.automate.data.repository

import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.UserProfileResponse
import com.example.automate.data.model.UpdateProfileRequest

class ProfileRepository {

    suspend fun getProfile(): UserProfileResponse {
        val response = ApiClient.profileApi.getProfile()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to load profile: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Profile response was empty")
    }

    suspend fun updateProfile(
        request: UpdateProfileRequest
    ): UserProfileResponse {

        val response = ApiClient.profileApi.updateProfile(request)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to update profile: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Updated profile response was empty")
    }
}