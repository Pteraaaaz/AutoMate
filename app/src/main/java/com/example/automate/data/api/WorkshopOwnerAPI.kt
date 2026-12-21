package com.example.automate.data.api

import com.example.automate.data.model.WorkshopResponse
import com.example.automate.data.model.UpdateWorkshopRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH

interface WorkshopOwnerApi {

    @GET("workshops/me")
    suspend fun getMyWorkshop(): Response<WorkshopResponse>

    @PATCH("workshops/me")
    suspend fun updateMyWorkshop(
        @Body request: UpdateWorkshopRequest
    ): Response<WorkshopResponse>
}
