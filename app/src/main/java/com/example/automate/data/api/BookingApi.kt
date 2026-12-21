package com.example.automate.data.api

import com.example.automate.data.model.BookingDto
import com.example.automate.data.model.CreateBookingRequest
import com.example.automate.data.model.WorkshopDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface BookingApi {

    @POST("bookings")
    suspend fun create(@Body request: CreateBookingRequest): Response<BookingDto>

    @GET("bookings/my")
    suspend fun myBookings(): Response<List<BookingDto>>

    @PATCH("bookings/{id}/cancel")
    suspend fun cancel(@Path("id") id: Int): Response<BookingDto>

    // ----- Sisi Mitra (pemilik bengkel) -----
    @GET("workshops/me/bookings")
    suspend fun workshopBookings(): Response<List<BookingDto>>

    // action: confirm | reject | start | complete
    @PATCH("workshops/me/bookings/{id}/{action}")
    suspend fun workshopAction(
        @Path("id") id: Int,
        @Path("action") action: String
    ): Response<BookingDto>

    // Dipakai untuk mencari id bengkel dan id layanannya berdasarkan nama
    @GET("workshops")
    suspend fun workshops(@Query("search") search: String): Response<List<WorkshopDto>>
}
