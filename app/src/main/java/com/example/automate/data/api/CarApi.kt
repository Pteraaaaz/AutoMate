package com.example.automate.data.api

import com.example.automate.data.model.CarResponse
import com.example.automate.data.model.CreateCarRequest
import com.example.automate.data.model.DeleteCarResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface CarApi {

    @GET("cars/my")
    suspend fun getMyCars(): Response<List<CarResponse>>

    @POST("cars")
    suspend fun createCar(
        @Body request: CreateCarRequest
    ): Response<CarResponse>

    @PATCH("cars/{id}")
    suspend fun updateCar(
        @Path("id") id: Int,
        @Body request: CreateCarRequest
    ): Response<CarResponse>

    @DELETE("cars/{id}")
    suspend fun deleteCar(
        @Path("id") id: Int
    ): Response<DeleteCarResponse>
}
