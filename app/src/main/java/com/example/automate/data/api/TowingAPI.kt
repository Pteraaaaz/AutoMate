package com.example.automate.data.api

import com.example.automate.data.model.CreateTowingRequestDto
import com.example.automate.data.model.TowingProviderResponse
import com.example.automate.data.model.TowingRequestResponse
import com.example.automate.data.model.UpdateTowingStatusDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.PATCH

interface TowingApi {

    @GET("towing/providers")
    suspend fun getProviders(): Response<List<TowingProviderResponse>>

    @GET("towing/providers/{id}")
    suspend fun getProvider(
        @Path("id") id: Int
    ): Response<TowingProviderResponse>

    @POST("towing/requests")
    suspend fun createRequest(
        @Body request: CreateTowingRequestDto
    ): Response<TowingRequestResponse>

    @GET("towing/requests/me")
    suspend fun getMyRequests(): Response<List<TowingRequestResponse>>

    @GET("towing/requests/me/{id}")
    suspend fun getMyRequest(
        @Path("id") id: Int
    ): Response<TowingRequestResponse>

    @PATCH("towing/requests/{id}/cancel")
    suspend fun cancelRequest(
        @Path("id") id: Int
    ): Response<TowingRequestResponse>


    @GET("towing/provider/requests")
    suspend fun getProviderRequests():
            Response<List<TowingRequestResponse>>

    @PATCH("towing/provider/requests/{id}/status")
    suspend fun updateRequestStatus(
        @Path("id") id: Int,
        @Body request: UpdateTowingStatusDto
    ): Response<TowingRequestResponse>

}
