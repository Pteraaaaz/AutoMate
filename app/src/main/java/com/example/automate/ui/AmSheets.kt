package com.example.automate.ui

import android.content.Context
import android.widget.Toast
import com.example.automate.R
import com.example.automate.reservation.Reservation
import com.example.automate.reservation.ReservationStatus
import com.example.automate.chat.ChatMessage
import com.example.automate.chat.ChatRepository
import com.example.automate.chat.EstimateStatus
import java.text.NumberFormat
import java.util.Locale

// Isi semua popup. Data chat berasal dari backend; data reservasi masih contoh.
object AmSheets {

    fun cost(
        context: Context,
        reservation: Reservation,
        onCancel: (() -> Unit)? = null
    ) {
        val sheet = AmSheet(
            context, R.drawable.am_ic_cost, "Rincian Biaya",
            "${reservation.workshopName} • ${reservation.plateNumber}"
        )
        reservation.costItems.forEach {
            sheet.row(it.name, it.note, rupiah(it.price))
        }

        // Estimasi tambahan yang disetujui di chat ikut masuk ke total
        val extras = reservation.conversationId
            ?.takeIf { reservation.status == ReservationStatus.IN_PROGRESS }
            ?.let { id ->
                ChatRepository.messages(id)
                    .filterIsInstance<ChatMessage.Estimate>()
                    .filter { it.status == EstimateStatus.APPROVED }
            }
            .orEmpty()

        var total = reservation.totalPrice
        extras.forEach {
            val price = it.amount
            total += price
            sheet.row(it.title, "Tambahan yang Anda setujui", rupiah(price))
        }

        // Reservasi selesai: total dari server sudah memuat estimasi tambahan yang disetujui
        val serverTotal = reservation.serverTotal
        if (reservation.status == ReservationStatus.COMPLETED &&
            serverTotal != null && serverTotal > total
        ) {
            sheet.row("Biaya tambahan", "Estimasi yang disetujui di chat", rupiah(serverTotal - total))
            total = serverTotal
        }

        val label = if (reservation.status == ReservationStatus.COMPLETED) {
            "Total Biaya"
        } else {
            "Total Estimasi"
        }
        sheet.total(label, rupiah(total)).primary("Mengerti")

        val cancellable = reservation.status == ReservationStatus.PENDING ||
            reservation.status == ReservationStatus.CONFIRMED
        if (onCancel != null && cancellable) {
            sheet.secondary("Batalkan Reservasi", onCancel)
        }
        sheet.show()
    }

    fun reservationDetail(
        context: Context,
        reservation: Reservation,
        onReject: (() -> Unit)? = null,
        onChat: (() -> Unit)? = null
    ) {
        val sheet = AmSheet(
            context,
            R.drawable.am_ic_cost,
            "Detail Reservasi",
            "${reservation.customerName} • ${reservation.plateNumber}"
        )

        sheet.row("Customer", reservation.customerName)
            .row("Kendaraan", reservation.carName)
            .row("Nomor Polisi", reservation.plateNumber)
            .row("Layanan", reservation.serviceName)
            .row(
                "Tanggal Reservasi",
                reservation.appointmentAt.format(
                    java.time.format.DateTimeFormatter.ofPattern(
                        "dd MMMM yyyy, HH:mm",
                        Locale.forLanguageTag("id-ID")
                    )
                )
            )

        reservation.notes?.takeIf { it.isNotBlank() }?.let {
            sheet.row("Catatan Customer", it)
        }

        if (onChat != null) {
            sheet.row("Chat Customer", "Buka percakapan dengan ${reservation.customerName}", icon = R.drawable.am_ic_ask) {
                onChat()
            }
        }

        reservation.costItems.forEach {
            sheet.row(it.name, it.note, rupiah(it.price))
        }

        sheet.total("Total Estimasi", rupiah(reservation.totalPrice))
            .primary("Mengerti")

        // Reservasi yang belum dikonfirmasi boleh ditolak oleh Mitra
        if (onReject != null && reservation.status == ReservationStatus.PENDING) {
            sheet.secondary("Tolak Reservasi", onReject)
        }
        sheet.show()
    }

    fun customerReservationDetail(
        context: Context,
        reservation: Reservation,
        onCancel: (() -> Unit)? = null,
        onChat: (() -> Unit)? = null
    ) {
        val dateFormat = java.time.format.DateTimeFormatter.ofPattern(
            "dd MMMM yyyy, HH:mm",
            Locale.forLanguageTag("id-ID")
        )

        val statusLabel = when (reservation.status) {
            ReservationStatus.PENDING -> "Menunggu Konfirmasi"
            ReservationStatus.CONFIRMED -> "Terkonfirmasi"
            ReservationStatus.IN_PROGRESS -> "Sedang Dikerjakan"
            ReservationStatus.COMPLETED -> "Selesai"
            ReservationStatus.CANCELLED -> "Dibatalkan"
            ReservationStatus.REJECTED -> "Ditolak"
        }

        val sheet = AmSheet(
            context,
            R.drawable.am_ic_cost,
            "Detail Reservasi",
            "Reservasi #${reservation.id}"
        )

        sheet.row("Status", statusLabel)
            .row("Bengkel", reservation.workshopName)
            .row("Kendaraan", reservation.carName)
            .row("Nomor Polisi", reservation.plateNumber)
            .row("Layanan", reservation.serviceName)
            .row("Tanggal & Waktu", reservation.appointmentAt.format(dateFormat))

        reservation.notes?.takeIf { it.isNotBlank() }?.let {
            sheet.row("Catatan", it)
        }

        reservation.costItems.forEach {
            sheet.row(it.name, it.note, rupiah(it.price))
        }

        val total = if (reservation.status == ReservationStatus.COMPLETED) {
            reservation.serverTotal ?: reservation.totalPrice
        } else {
            reservation.totalPrice
        }

        val totalLabel = if (reservation.status == ReservationStatus.COMPLETED) {
            "Total Biaya"
        } else {
            "Total Estimasi"
        }

        sheet.total(totalLabel, rupiah(total))
            .primary("Mengerti")

        if (onChat != null &&
            reservation.status in setOf(
                ReservationStatus.PENDING,
                ReservationStatus.CONFIRMED,
                ReservationStatus.IN_PROGRESS
            )
        ) {
            sheet.secondary("Chat Bengkel", onChat)
        }

        val cancellable = reservation.status == ReservationStatus.PENDING ||
                reservation.status == ReservationStatus.CONFIRMED

        if (onCancel != null && cancellable) {
            sheet.secondary("Batalkan Reservasi", onCancel)
        }

        sheet.show()
    }

    fun call(context: Context, name: String, role: String) {
        AmSheet(context, R.drawable.am_ic_call, "Hubungi $name", role)
            .row("Panggilan suara", "Lewat aplikasi AutoMate", icon = R.drawable.am_ic_call)
            .primary("Panggil Sekarang") {
                toast(context, "Panggilan belum tersambung ke server")
            }
            .secondary("Batal")
            .show()
    }

    fun towing(context: Context) {
        AmSheet(context, R.drawable.am_ic_tow, "Derek Darurat 24 Jam", "Periksa data sebelum meminta")
            .row("Lokasi jemput", "Jl. TB Simatupang, Jakarta Selatan", icon = R.drawable.am_ic_location)
            .row("Kendaraan", "Honda HR-V • B 1824 SM", icon = R.drawable.ic_car)
            .row("Perkiraan tiba", "20–30 menit", icon = R.drawable.am_ic_progress)
            .primary("Minta Derek") { towingSent(context) }
            .secondary("Batal")
            .show()
    }

    private fun towingSent(context: Context) {
        AmSheet(context, R.drawable.am_ic_approve, "Permintaan Tercatat", "Simulasi, belum dikirim ke operator")
            .row("Status", "Menunggu operator derek", icon = R.drawable.am_ic_tow)
            .primary("Mengerti")
            .show()
    }

    fun tracking(context: Context, reservation: Reservation) {
        AmSheet(
            context, R.drawable.am_ic_cctv, "Live CCTV & Posisi",
            "${reservation.carName} • ${reservation.plateNumber}"
        )
            .row("Kamera bengkel", "Siaran belum terhubung", icon = R.drawable.am_ic_cctv)
            .row("Posisi unit", reservation.workshopName, icon = R.drawable.am_ic_location)
            .row(
                "Progres pengerjaan", reservation.serviceName,
                "${reservation.progress}%", R.drawable.am_ic_progress
            )
            .primary("Tutup")
            .show()
    }

    fun help(context: Context) {
        AmSheet(context, R.drawable.am_ic_help, "Bantuan Chat", "Pertanyaan yang sering muncul")
            .row("Menyetujui biaya tambahan", "Tekan Setujui pada kartu estimasi")
            .row("Menunda pekerjaan", "Tekan Tolak/Nanti Saja pada kartu estimasi")
            .row("Melihat total biaya", "Buka Reservasi lalu pilih Rincian Biaya")
            .primary("Mengerti")
            .show()
    }

    fun rupiah(value: Int): String =
        "Rp " + NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(value)

    private fun toast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
