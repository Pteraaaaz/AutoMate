package com.example.automate.reservation

import com.example.automate.R
import java.time.LocalDateTime

// Data dummy, nanti diganti dengan data dari backend
object ReservationRepository {

    private val reservations = mutableListOf(
        Reservation(
            1, "Bosch Car Service Simatupang", "Servis Berkala 30.000 KM + Tune Up",
            "Honda HR-V", "B 1824 SM", ReservationStatus.IN_PROGRESS,
            LocalDateTime.of(2026, 12, 12, 9, 15),
            listOf(
                CostItem("Jasa servis berkala 30.000 KM", 450000),
                CostItem("Oli mesin & filter oli", 520000, "Suku cadang"),
                CostItem("Paket tune up", 280000)
            ),
            R.drawable.am_photo_bosch, progress = 65, conversationId = 1, partnerId = "workshop_bosch"
        ),
        Reservation(
            2, "MasterTune BSD", "Tune Up Injeksi & Spooring 3D",
            "Suzuki Baleno", "B 2991 KDA", ReservationStatus.CONFIRMED,
            LocalDateTime.of(2026, 12, 13, 9, 30),
            listOf(
                CostItem("Tune up injeksi", 400000),
                CostItem("Spooring 3D", 250000)
            ),
            R.drawable.am_photo_mastertune, conversationId = 2, partnerId = "workshop_mastertune"
        ),
        Reservation(
            3, "AutoCare Tangerang", "Ganti Oli",
            "Honda HR-V", "B 1824 SM", ReservationStatus.PENDING,
            LocalDateTime.of(2026, 12, 18, 14, 0),
            listOf(
                CostItem("Oli mesin", 350000, "Suku cadang"),
                CostItem("Jasa ganti oli", 70000)
            ),
            R.drawable.am_photo_nawilis
        ),
        completed(
            4, "Honda Service Center", "Pemeriksaan Mesin", 11, 2,
            listOf(
                CostItem("Jasa pemeriksaan mesin", 250000),
                CostItem("Cek diagnostik komputer", 100000)
            )
        ),
        completed(
            5, "Nawilis Quick Cilandak", "Spooring & Balancing", 10, 18,
            listOf(
                CostItem("Spooring", 180000),
                CostItem("Balancing 4 roda", 120000)
            )
        ),
        completed(
            6, "Garasi Otomotif 24 Jam", "Ganti Aki", 9, 27,
            listOf(
                CostItem("Aki baru", 875000, "Suku cadang"),
                CostItem("Jasa pasang", 75000)
            ),
            partnerId = "towing_garasi"
        ),
        completed(
            7, "MasterTune BSD", "Ganti Oli & Filter", 8, 5,
            listOf(
                CostItem("Oli mesin", 350000, "Suku cadang"),
                CostItem("Filter oli", 60000, "Suku cadang"),
                CostItem("Jasa ganti oli", 70000)
            ),
            partnerId = "workshop_mastertune"
        ),
        completed(
            8, "Bosch Car Service Simatupang", "Servis AC", 6, 14,
            listOf(
                CostItem("Jasa servis AC", 350000),
                CostItem("Isi ulang freon", 200000)
            ),
            partnerId = "workshop_bosch"
        )
    )

    private fun completed(
        id: Int,
        workshop: String,
        service: String,
        month: Int,
        day: Int,
        costItems: List<CostItem>,
        partnerId: String? = null
    ) = Reservation(
        id, workshop, service, "Honda HR-V", "B 1824 SM",
        ReservationStatus.COMPLETED,
        LocalDateTime.of(2026, month, day, 10, 0),
        costItems,
        R.drawable.am_photo_garasi,
        partnerId = partnerId
    )

    fun byConversation(id: Int): Reservation? = reservations.find { it.conversationId == id }

    fun byTab(tab: ReservationTab): List<Reservation> {
        val result = reservations.filter { it.status in tab.statuses }

        // Riwayat diurutkan dari yang terbaru, sisanya dari yang terdekat
        return if (tab == ReservationTab.COMPLETED) {
            result.sortedByDescending { it.appointmentAt }
        } else {
            result.sortedBy { it.appointmentAt }
        }
    }

    fun byTabForPartner(
        partnerId: String,
        tab: ReservationTab
    ): List<Reservation> {

        val result = reservations.filter {
            it.partnerId == partnerId &&
                    it.status in tab.statuses
        }

        return if (tab == ReservationTab.COMPLETED) {
            result.sortedByDescending { it.appointmentAt }
        } else {
            result.sortedBy { it.appointmentAt }
        }
    }

    fun updateStatus(
        reservationId: Int,
        newStatus: ReservationStatus
    ): Boolean {
        val index = reservations.indexOfFirst {
            it.id == reservationId
        }

        if (index == -1) return false

        reservations[index] = reservations[index].copy(
            status = newStatus,
            progress = when (newStatus) {
                ReservationStatus.IN_PROGRESS -> 0
                ReservationStatus.COMPLETED -> 100
                else -> reservations[index].progress
            }
        )

        return true
    }

    fun add(reservation: Reservation) {
        reservations.add(reservation)
    }

    fun getAll(): List<Reservation> {
        return reservations.toList()
    }

    fun getNextId(): Int {
        return (reservations.maxOfOrNull { it.id } ?: 0) + 1
    }
}
