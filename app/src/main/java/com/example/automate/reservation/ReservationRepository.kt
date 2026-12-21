package com.example.automate.reservation

import com.example.automate.R
import com.example.automate.chat.ChatRepository
import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.BookingDto
import com.example.automate.data.model.CreateBookingRequest
import com.example.automate.data.model.CreateCarRequest
import java.io.IOException
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response

// Semua reservasi berasal dari backend (tabel Booking). Objek ini hanya menyimpan
// salinan terakhir supaya layar bisa langsung tampil sambil menunggu data terbaru.
object ReservationRepository {

<<<<<<< HEAD
    private var reservations: List<Reservation> = emptyList()
    private val zone: ZoneId = ZoneId.systemDefault()

    // Nama layanan di aplikasi -> jenis layanan di backend (ServiceType)
    private val serviceTypes = mapOf(
        "Servis Rutin" to "ROUTINE",
        "Oli & Filter" to "OIL_FILTER",
        "Rem & Ban" to "BRAKES",
        "AC & Listrik" to "ELECTRICAL",
        "Body & Cat" to "BODY_PAINT",
        "Tune Up" to "TUNE_UP"
    )
    private val serviceLabels = serviceTypes.entries.associate { it.value to it.key }

    // ---------- Panggilan ke server ----------

    private suspend fun <T> call(block: suspend () -> Response<T>): Response<T>? =
        try {
            block()
        } catch (_: IOException) {
            null
        } catch (_: RuntimeException) {
            null
        }

    suspend fun refresh(): Boolean {
        val body = call { ApiClient.bookingApi.myBookings() }
            ?.takeIf { it.isSuccessful }?.body() ?: return false
        reservations = body.map { it.toReservation() }
        return true
    }

    suspend fun cancel(id: Int): Boolean {
        val ok = call { ApiClient.bookingApi.cancel(id) }?.isSuccessful == true
        if (ok) refresh()
        return ok
    }

    // Membuat reservasi di server. Hasil: null jika berhasil, atau pesan kesalahan.
    suspend fun create(
        workshopName: String,
        serviceLabel: String,
        brand: String,
        model: String,
        year: String,
        plateNumber: String,
        appointmentAt: LocalDateTime,
        notes: String
    ): String? {
        val serviceType = serviceTypes[serviceLabel]
            ?: return "Jenis servis tidak dikenal"

        // 1. Bengkel dan layanannya
        val workshopResponse = call { ApiClient.bookingApi.workshops(workshopName) }
            ?: return NETWORK_ERROR
        if (!workshopResponse.isSuccessful) return readableError(workshopResponse, "Gagal memuat bengkel")
        val workshop = workshopResponse.body().orEmpty()
            .firstOrNull { it.name.equals(workshopName.trim(), ignoreCase = true) }
            ?: return "Bengkel \"$workshopName\" belum terdaftar di server"
        val service = workshop.services.orEmpty().firstOrNull { it.service == serviceType }
            ?: return "Bengkel ini belum menyediakan layanan $serviceLabel"

        // 2. Mobil: pakai yang sudah ada di server, atau daftarkan dari data di HP
        val carsResponse = call { ApiClient.carApi.getMyCars() } ?: return NETWORK_ERROR
        if (!carsResponse.isSuccessful) return readableError(carsResponse, "Gagal memuat mobil")
        val plate = plateNumber.replace(" ", "").uppercase()
        var carId = carsResponse.body().orEmpty()
            .firstOrNull { it.licensePlate.replace(" ", "").uppercase() == plate }?.id

        if (carId == null) {
            val created = call {
                ApiClient.carApi.createCar(
                    CreateCarRequest(
                        brand = brand,
                        model = model,
                        year = year.toIntOrNull() ?: java.time.Year.now().value,
                        licensePlate = plateNumber.trim(),
                        transmission = "AUTOMATIC",
                        fuelType = "GAS"
                    )
                )
            } ?: return NETWORK_ERROR
            if (!created.isSuccessful) return readableError(created, "Gagal mendaftarkan mobil")
            carId = created.body()?.id ?: return "Gagal mendaftarkan mobil"
        }

        // 3. Reservasi
        val booking = call {
            ApiClient.bookingApi.create(
                CreateBookingRequest(
                    carId = carId,
                    workshopId = workshop.id,
                    serviceIds = listOf(service.id),
                    appointmentAt = appointmentAt.atZone(zone).toInstant().toString(),
                    notes = notes.ifBlank { null }
                )
            )
        } ?: return NETWORK_ERROR
        if (!booking.isSuccessful) return readableError(booking, "Reservasi gagal dibuat")

        refresh()
        return null
    }

    // ---------- Data yang sudah tersimpan ----------

    private fun withConversation(reservation: Reservation) = reservation.copy(
        conversationId = ChatRepository.conversationIdForWorkshop(reservation.workshopId)
    )

    // Reservasi yang terkait percakapan: yang sedang dikerjakan lebih dulu
    fun byConversation(id: Int): Reservation? {
        val workshopId = ChatRepository.conversation(id)?.workshopId ?: return null
        return reservations
            .filter { it.workshopId == workshopId }
            .sortedWith(
                compareByDescending<Reservation> { it.status == ReservationStatus.IN_PROGRESS }
                    .thenByDescending { it.appointmentAt }
            )
            .firstOrNull()
            ?.let(::withConversation)
    }
=======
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
>>>>>>> b2440549ab7169251f2fdcbe740cbbf1094918cc

    fun byTab(tab: ReservationTab): List<Reservation> {
        val result = reservations.filter { it.status in tab.statuses }

        // Riwayat diurutkan dari yang terbaru, sisanya dari yang terdekat
        val sorted = if (tab == ReservationTab.COMPLETED) {
            result.sortedByDescending { it.appointmentAt }
        } else {
            result.sortedBy { it.appointmentAt }
        }
        return sorted.map(::withConversation)
    }

<<<<<<< HEAD
    fun getAll(): List<Reservation> = reservations.map(::withConversation)

    // ---------- Pengubah data server -> model layar ----------

    private fun BookingDto.toReservation(): Reservation {
        val items = services.orEmpty().map {
            val type = it.workshopService?.service.orEmpty()
            CostItem(serviceLabels[type] ?: type, toInt(it.bookedPrice))
        }
        val workshopName = workshop?.name.orEmpty()
        return Reservation(
            id = id,
            workshopName = workshopName,
            serviceName = items.joinToString(", ") { it.name }.ifBlank { "-" },
            carName = "${car?.brand.orEmpty()} ${car?.model.orEmpty()}".trim(),
            plateNumber = car?.licensePlate.orEmpty(),
            status = try {
                ReservationStatus.valueOf(status)
            } catch (_: IllegalArgumentException) {
                ReservationStatus.PENDING
            },
            appointmentAt = try {
                Instant.parse(appointmentAt).atZone(zone).toLocalDateTime()
            } catch (_: Exception) {
                LocalDateTime.now()
            },
            costItems = items,
            imageRes = imageFor(workshopName),
            notes = notes,
            workshopId = workshop?.id ?: 0
        )
=======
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
>>>>>>> b2440549ab7169251f2fdcbe740cbbf1094918cc
    }

    private fun toInt(value: String?): Int = value?.toDoubleOrNull()?.toInt() ?: 0

    private fun imageFor(name: String): Int {
        val key = name.lowercase()
        return when {
            "bosch" in key -> R.drawable.am_photo_bosch
            "mastertune" in key -> R.drawable.am_photo_mastertune
            "garasi" in key -> R.drawable.am_photo_garasi
            "nawilis" in key -> R.drawable.am_photo_nawilis
            else -> R.drawable.am_photo_bosch
        }
    }

    private const val NETWORK_ERROR =
        "Tidak dapat terhubung ke server. Pastikan backend menyala dan alamat di ApiClient.kt benar."

    // Pesan kesalahan dari Nest: {"message": "..."} atau {"message": ["...", "..."]}
    private fun readableError(response: Response<*>, fallback: String): String =
        try {
            val message = JSONObject(response.errorBody()?.string().orEmpty()).opt("message")
            when (message) {
                is JSONArray -> (0 until message.length()).joinToString("\n") { message.getString(it) }
                is String -> message
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
}
