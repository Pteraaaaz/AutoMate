
package com.example.automate.data.repository

import com.example.automate.data.model.UpdateTowingStatusDto
import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.TowingProviderResponse
import com.example.automate.data.model.CreateTowingRequestDto
import com.example.automate.data.model.TowingRequestResponse

class TowingRepository {

    suspend fun getProviders(): List<TowingProviderResponse> {
        val response = ApiClient.towingApi.getProviders()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to load towing providers: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Towing provider response was empty")
    }

    suspend fun getProvider(id: Int): TowingProviderResponse {
        val response = ApiClient.towingApi.getProvider(id)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to load provider details: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Provider details were empty")
    }

    suspend fun createRequest(
        request: CreateTowingRequestDto
    ): TowingRequestResponse {
        val response = ApiClient.towingApi.createRequest(request)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to create towing request: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Towing request response was empty")
    }

    suspend fun getMyRequests(): List<TowingRequestResponse> {
        val response = ApiClient.towingApi.getMyRequests()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to load towing history: ${response.code()}"
            )
        }

        return response.body()
            ?: emptyList()
    }

    suspend fun cancelRequest(id: Int): TowingRequestResponse {
        val response = ApiClient.towingApi.cancelRequest(id)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to cancel request: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Cancellation response was empty")
    }


    suspend fun getProviderRequests(): List<TowingRequestResponse> {

        val response = ApiClient.towingApi.getProviderRequests()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to load incoming towing requests: ${response.code()}"
            )
        }

        return response.body() ?: emptyList()
    }

    suspend fun updateRequestStatus(
        id: Int,
        status: String,
        finalPrice: Double? = null
    ): TowingRequestResponse {

        val request = UpdateTowingStatusDto(
            status = status,
            finalPrice = finalPrice
        )

        val response = ApiClient.towingApi.updateRequestStatus(
            id,
            request
        )

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to update towing request: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Towing update response was empty")
    }

}
