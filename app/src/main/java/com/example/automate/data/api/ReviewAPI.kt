
package com.example.automate.data.api

import okhttp3.ResponseBody
import com.example.automate.data.model.CreateReviewRequest
import com.example.automate.data.model.ReviewDto
import com.example.automate.data.model.WorkshopReviewsResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ReviewApi {

    @POST("reviews")
    suspend fun createReview(
        @Body request: CreateReviewRequest
    ): Response<ReviewDto>

    @GET("reviews/workshop/{id}")
    suspend fun getWorkshopReviews(
        @Path("id") workshopId: Int
    ): Response<WorkshopReviewsResponse>

    @GET("reviews/booking/{id}")
    suspend fun getBookingReview(
        @Path("id") bookingId: Int
    ): Response<ResponseBody>

    @GET("reviews/me")
    suspend fun getMyReviews(): Response<List<ReviewDto>>
}
