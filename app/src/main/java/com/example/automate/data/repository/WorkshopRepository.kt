package com.example.automate.data.repository

import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.WorkshopResponse

class WorkshopRepository {

    suspend fun getWorkshops(
        search: String? = null,
        service: String? = null,
        minRating: Double? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        radiusKm: Double? = null
    ): List<WorkshopResponse> {

        val response = ApiClient.workshopApi.getWorkshops(
            search = search,
            service = service,
            minRating = minRating,
            latitude = latitude,
            longitude = longitude,
            radiusKm = radiusKm
        )

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to load workshops: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Workshop response was empty")
    }
}
