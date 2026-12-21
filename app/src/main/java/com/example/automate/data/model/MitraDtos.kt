package com.example.automate.data.model

data class MitraLoginRequest(
    val partnerId: String,
    val password: String
)

data class MitraLoginResponse(
    val access_token: String,
    val partnerId: String,
    val name: String?,
    val workshopId: Int = 0,
    val role: String?
)
