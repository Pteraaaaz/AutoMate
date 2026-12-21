package com.example.automate.data.model

data class UserProfileResponse(
    val id: Int,
    val name: String,
    val email: String,
    val phoneNumber: String?,
    val role: String,
    val cars: List<ProfileCarResponse> = emptyList()
)

data class ProfileCarResponse(
    val id: Int,
    val brand: String,
    val model: String,
    val year: Int,
    val licensePlate: String,
    val transmission: String,
    val fuelType: String
)
