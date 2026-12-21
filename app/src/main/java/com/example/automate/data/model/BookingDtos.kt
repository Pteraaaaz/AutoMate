package com.example.automate.data.model

data class WorkshopServiceDto(
    val id: Int,
    val service: String,
    val price: String?
)

data class WorkshopDto(
    val id: Int,
    val name: String,
    val services: List<WorkshopServiceDto>?
)

data class BookingCarDto(
    val brand: String?,
    val model: String?,
    val licensePlate: String?
)

data class BookingUserDto(
    val id: Int?,
    val name: String?
)

data class BookingWorkshopDto(
    val id: Int,
    val name: String
)

data class BookingServiceDto(
    val bookedPrice: String?,
    val workshopService: WorkshopServiceDto?
)

data class BookingDto(
    val id: Int,
    val appointmentAt: String,
    val totalPrice: String?,
    val notes: String?,
    val status: String,
    val car: BookingCarDto?,
    val workshop: BookingWorkshopDto?,
    val workshopId: Int? = null,
    val userId: Int? = null,
    val user: BookingUserDto? = null,
    val services: List<BookingServiceDto>?
)

data class CreateBookingRequest(
    val carId: Int,
    val workshopId: Int,
    val serviceIds: List<Int>,
    val appointmentAt: String,
    val notes: String? = null
)
