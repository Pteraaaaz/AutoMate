
package com.example.automate.data.model

data class WorkshopResponse(
    val id: Int,
    val name: String,
    val description: String?,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double?,
    val phoneNumber: String,
    val services: List<WorkshopServiceResponse> = emptyList(),
    val distanceKm: Double? = null
)

data class WorkshopServiceResponse(
    val id: Int,
    val service: String,
    val price: Double,
    val duration: Int?,
    val workshopId: Int
)
