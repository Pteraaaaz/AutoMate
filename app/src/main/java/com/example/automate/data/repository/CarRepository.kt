package com.example.automate.data.repository

import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.CarResponse
import com.example.automate.data.model.CreateCarRequest

class CarRepository {

    suspend fun getMyCars(): List<CarResponse> {
        val response = ApiClient.carApi.getMyCars()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to load cars: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Car response was empty")
    }

    suspend fun createCar(
        request: CreateCarRequest
    ): CarResponse {
        val response = ApiClient.carApi.createCar(request)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to create car: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Created car response was empty")
    }

    suspend fun updateCar(
        id: Int,
        request: CreateCarRequest
    ): CarResponse {
        val response = ApiClient.carApi.updateCar(id, request)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to update car: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Updated car response was empty")
    }

    suspend fun deleteCar(id: Int) {
        val response = ApiClient.carApi.deleteCar(id)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to delete car: ${response.code()}"
            )
        }
    }
}
