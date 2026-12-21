
package com.example.automate.data.api

import com.example.automate.data.model.WorkshopResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WorkshopApi {

    @GET("workshops")
    suspend fun getWorkshops(
        @Query("search") search: String? = null,
        @Query("service") service: String? = null,
        @Query("minRating") minRating: Double? = null,
        @Query("latitude") latitude: Double? = null,
        @Query("longitude") longitude: Double? = null,
        @Query("radiusKm") radiusKm: Double? = null,
        @Query("sortBy") sortBy: String? = null,
        @Query("order") order: String? = null
    ): Response<List<WorkshopResponse>>
}
