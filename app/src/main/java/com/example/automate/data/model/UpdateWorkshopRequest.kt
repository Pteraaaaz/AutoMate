package com.example.automate.data.model

data class UpdateWorkshopRequest(
    val name: String? = null,
    val description: String? = null,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val phoneNumber: String? = null
)
