package com.example.automate.data.repository

import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.UpdateWorkshopRequest
import com.example.automate.data.model.WorkshopResponse

class WorkshopOwnerRepository {

    suspend fun getMyWorkshop(): WorkshopResponse {
        val response = ApiClient.workshopOwnerApi.getMyWorkshop()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to load workshop: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Workshop response was empty")
    }

    suspend fun updateMyWorkshop(
        request: UpdateWorkshopRequest
    ): WorkshopResponse {
        val response = ApiClient.workshopOwnerApi.updateMyWorkshop(request)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to update workshop: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Updated workshop response was empty")
    }
}
