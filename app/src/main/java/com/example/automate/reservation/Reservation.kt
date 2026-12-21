package com.example.automate.reservation

import java.time.LocalDateTime

// Nama status disamakan dengan enum BookingStatus di backend
enum class ReservationStatus {
    PENDING,
    CONFIRMED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    REJECTED
}

enum class ReservationTab(val statuses: Set<ReservationStatus>) {
    UPCOMING(setOf(ReservationStatus.PENDING, ReservationStatus.CONFIRMED)),
    IN_PROGRESS(setOf(ReservationStatus.IN_PROGRESS)),
    COMPLETED(
        setOf(
            ReservationStatus.COMPLETED,
            ReservationStatus.CANCELLED,
            ReservationStatus.REJECTED
        )
    )
}

data class CostItem(val name: String, val price: Int, val note: String? = null)

data class Reservation(
    val id: Int,
    val workshopName: String,
    val serviceName: String,
    val carName: String,
    val plateNumber: String,
    val status: ReservationStatus,
    val appointmentAt: LocalDateTime,
    val costItems: List<CostItem>,
    val imageRes: Int,
    val progress: Int = 0,
    val conversationId: Int? = null,
    val notes: String? = null,
    val workshopId: Int = 0,
    val partnerId: String? = null,
    val customerName: String = "Customer AutoMate",
    val customerId: Int = 0,
    // Total dari server (sudah termasuk estimasi tambahan yang disetujui)
    val serverTotal: Int? = null
) {
    val totalPrice: Int
        get() = costItems.sumOf { it.price }
}