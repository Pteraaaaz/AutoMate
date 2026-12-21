package com.example.automate.reservation

import com.example.automate.R
import com.example.automate.chat.ChatRepository
import com.example.automate.chat.PartnerDirectory
import com.example.automate.core.MitraAccountRepository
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

    // Partner ID jika yang login adalah Mitra; Mitra memakai daftar booking bengkelnya
    private val mitraId: String? get() = ApiClient.partnerId()

    // Dipanggil saat login/logout supaya data akun sebelumnya tidak tampil
    fun clear() {
        reservations = emptyList()
    }

    suspend fun refresh(): Boolean {
        val response = call {
            if (mitraId != null) ApiClient.bookingApi.workshopBookings()
            else ApiClient.bookingApi.myBookings()
        }
        val body = response?.takeIf { it.isSuccessful }?.body() ?: return false
        reservations = body.map { it.toReservation() }
        return true
    }

    // Mitra mengubah status reservasi lewat endpoint bengkel di server
    suspend fun mitraAction(id: Int, newStatus: ReservationStatus): Boolean {
        val action = when (newStatus) {
            ReservationStatus.CONFIRMED -> "confirm"
            ReservationStatus.REJECTED -> "reject"
            ReservationStatus.IN_PROGRESS -> "start"
            ReservationStatus.COMPLETED -> "complete"
            else -> return false
        }
        val ok = call { ApiClient.bookingApi.workshopAction(id, action) }?.isSuccessful == true
        if (ok) refresh()
        return ok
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
                        color = "Black",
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
        conversationId = if (mitraId != null) {
            ChatRepository.conversationIdForCustomer(reservation.customerName)
        } else {
            ChatRepository.conversationIdForWorkshop(reservation.workshopId)
        }
    )

    // Reservasi yang terkait percakapan: yang sedang dikerjakan lebih dulu
    fun byConversation(id: Int): Reservation? {
        val conversation = ChatRepository.conversation(id) ?: return null
        val workshopId = conversation.workshopId
        return reservations
            .filter {
                it.workshopId == workshopId &&
                    (mitraId == null || it.customerName == conversation.name)
            }
            .sortedWith(
                compareByDescending<Reservation> { it.status == ReservationStatus.IN_PROGRESS }
                    .thenByDescending { it.appointmentAt }
            )
            .firstOrNull()
            ?.let(::withConversation)
    }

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

    fun getAll(): List<Reservation> = reservations.map(::withConversation)

    // ---------- Pengubah data server -> model layar ----------

    private fun BookingDto.toReservation(): Reservation {
        val items = services.orEmpty().map {
            val type = it.workshopService?.service.orEmpty()
            CostItem(serviceLabels[type] ?: type, toInt(it.bookedPrice))
        }
        val partner = mitraId
        val workshopName = if (partner != null) {
            MitraAccountRepository.getById(partner)?.name ?: partner
        } else {
            workshop?.name.orEmpty()
        }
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
            workshopId = workshop?.id ?: workshopId ?: 0,
            partnerId = partner ?: PartnerDirectory.idFor(workshopName),
            customerName = user?.name?.takeIf { it.isNotBlank() } ?: "Customer AutoMate",
            customerId = userId ?: user?.id ?: 0,
            serverTotal = totalPrice?.toDoubleOrNull()?.toInt()
        )
    }

    // ---------- Tampilan Mitra ----------

    fun byTabForPartner(partnerId: String, tab: ReservationTab): List<Reservation> {
        val result = reservations.filter {
            it.partnerId == partnerId && it.status in tab.statuses
        }
        val sorted = if (tab == ReservationTab.COMPLETED) {
            result.sortedByDescending { it.appointmentAt }
        } else {
            result.sortedBy { it.appointmentAt }
        }
        return sorted.map(::withConversation)
    }

    // Hanya mengubah daftar lokal; untuk Mitra pakai mitraAction() yang memanggil server
    fun updateStatus(reservationId: Int, newStatus: ReservationStatus): Boolean {
        if (reservations.none { it.id == reservationId }) return false
        reservations = reservations.map {
            if (it.id != reservationId) it else it.copy(
                status = newStatus,
                progress = when (newStatus) {
                    ReservationStatus.IN_PROGRESS -> 0
                    ReservationStatus.COMPLETED -> 100
                    else -> it.progress
                }
            )
        }
        return true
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
