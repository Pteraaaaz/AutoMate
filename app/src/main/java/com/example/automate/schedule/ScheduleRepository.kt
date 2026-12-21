package com.example.automate.schedule

import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.BookingDto
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

object ScheduleRepository {

    suspend fun getUpcomingSchedules(): List<Schedule> {
        val response = ApiClient.bookingApi.myBookings()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Failed to load bookings: ${response.code()}"
            )
        }

        val bookings = response.body()
            ?: throw Exception("Booking response was empty")

        return bookings
            .mapNotNull { it.toSchedule() }
            .filter { it.dateTime.isAfter(LocalDateTime.now()) }
            .sortedBy { it.dateTime }
    }

    private fun BookingDto.toSchedule(): Schedule? {
        val dateTime = parseAppointmentDate(appointmentAt)
            ?: return null

        val serviceName = services
            ?.mapNotNull { it.workshopService?.service }
            ?.filter { it.isNotBlank() }
            ?.joinToString(", ")
            ?.takeIf { it.isNotBlank() }
            ?: "Layanan servis"

        return Schedule(
            id = id,
            workshopName = workshop?.name ?: "Bengkel",
            serviceName = serviceName,
            dateTime = dateTime,
            status = formatStatus(status)
        )
    }

    private fun parseAppointmentDate(value: String): LocalDateTime? {
        return try {
            OffsetDateTime.parse(value)
                .atZoneSameInstant(ZoneId.systemDefault())
                .toLocalDateTime()
        } catch (_: Exception) {
            try {
                LocalDateTime.parse(value)
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun formatStatus(status: String): String {
        return when (status.uppercase()) {
            "PENDING" -> "Menunggu"
            "CONFIRMED" -> "Terkonfirmasi"
            "IN_PROGRESS" -> "Sedang Dikerjakan"
            "COMPLETED" -> "Selesai"
            "CANCELLED" -> "Dibatalkan"
            "REJECTED" -> "Ditolak"
            else -> status
        }
    }
}
