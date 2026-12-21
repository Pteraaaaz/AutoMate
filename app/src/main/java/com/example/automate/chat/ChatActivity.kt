package com.example.automate.chat

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.ui.AmSheet
import com.example.automate.ui.AmSheets
import com.example.automate.R
import com.example.automate.data.api.ApiClient
import com.example.automate.reservation.ReservationRepository
import com.example.automate.vehicle.VehicleStorage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChatActivity : AppCompatActivity() {

    private var conversationId = 0
    private var isMitra = false
    private lateinit var adapter: ChatAdapter
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        conversationId = intent.getIntExtra(EXTRA_CONVERSATION_ID, 0)
        if (conversationId == 0) {
            finish()
            return
        }

        setContentView(R.layout.activity_chat)

        // Daftar pesan diisi dari server; list ini diperbarui oleh ChatRepository
        isMitra = ApiClient.partnerId() != null
        adapter = ChatAdapter(
            ChatRepository.messages(conversationId),
            ::confirmEstimate,
            canAnswerEstimate = !isMitra
        )

        recyclerView = findViewById(R.id.rvMessages)
        recyclerView.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        recyclerView.adapter = adapter

        val input = findViewById<EditText>(R.id.edtMessage)

        findViewById<View>(R.id.btnSend).setOnClickListener {
            val text = input.text.toString().trim()
            if (text.isNotEmpty()) {
                send(text) { input.text.clear() }
            }
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        // Customer meminta estimasi, Mitra mengirim estimasi
        findViewById<TextView>(R.id.btnAskEstimate).apply {
            if (isMitra) text = "Kirim Estimasi"
            setOnClickListener {
                if (isMitra) showEstimateForm() else send("Boleh minta estimasi biayanya?")
            }
        }
        findViewById<View>(R.id.btnCall).setOnClickListener {
            ChatRepository.conversation(conversationId)?.let {
                AmSheets.call(this, it.name, it.subtitle)
            }
        }
        findViewById<View>(R.id.btnSendLocation).setOnClickListener { showLocationSheet() }
        findViewById<View>(R.id.btnAttach).setOnClickListener { showAttachmentSheet() }
        findViewById<View>(R.id.btnMore).setOnClickListener {
            ChatRepository.conversation(conversationId)?.let { showMenuSheet(it) }
        }

        // Fitur yang belum dibuat cukup memberi tahu pengguna
        mapOf(
            R.id.btnSendPhoto to "Kirim foto belum tersedia",
            R.id.btnCamera to "Kamera belum tersedia",
            R.id.btnMic to "Pesan suara belum tersedia"
        ).forEach { (id, message) ->
            findViewById<View>(id).setOnClickListener { showMessage(message) }
        }

        // "Sedang mengetik" tidak punya data di server, jadi disembunyikan
        findViewById<View>(R.id.txtTyping).visibility = View.GONE

        if (intent.getBooleanExtra("show_towing_form", false)) {
            intent.removeExtra("show_towing_form")

            findViewById<View>(R.id.rvMessages).post {
                showTowingRequestForm()
            }
        }

        // Muat percakapan lalu cek pesan baru setiap beberapa detik selama layar terlihat
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                if (ChatRepository.conversation(conversationId) == null) {
                    ChatRepository.refreshConversations()
                }
                val conversation = ChatRepository.conversation(conversationId)
                if (conversation == null) {
                    showMessage("Percakapan tidak ditemukan. Periksa koneksi ke server.")
                    finish()
                    return@repeatOnLifecycle
                }
                bindHeader(conversation)

                // Muat reservasi sekali supaya banner kendaraan terisi
                if (ReservationRepository.refresh()) {
                    ChatRepository.conversation(conversationId)?.let { bindHeader(it) }
                }

                var first = true
                while (true) {
                    val changed = reload()
                    if (first || changed) {
                        ChatRepository.markRead(conversationId)
                        first = false
                    }
                    delay(POLL_INTERVAL_MS)
                }
            }
        }
    }

    private fun bindHeader(conversation: Conversation) {
        findViewById<ImageView>(R.id.imgChatAvatar).setImageResource(
            if (conversation.isLive) R.drawable.am_photo_asep_card else conversation.avatarRes
        )
        findViewById<TextView>(R.id.txtChatName).text = conversation.name
        findViewById<TextView>(R.id.txtChatStatus).text =
            if (conversation.isLive) "Online • ${conversation.subtitle}" else conversation.subtitle

        // Info kendaraan hanya untuk servis yang sedang berjalan
        // Data kendaraan berasal dari reservasi yang sedang dikerjakan
        val reservation = ReservationRepository.byConversation(conversation.id)
            ?.takeIf { it.status == com.example.automate.reservation.ReservationStatus.IN_PROGRESS }
        findViewById<View>(R.id.vehicleBanner).visibility =
            if (conversation.isLive && reservation != null) View.VISIBLE else View.GONE
        if (reservation != null) {
            val plate = reservation.plateNumber
            val color = VehicleStorage.getVehicles(this)
                .firstOrNull { it.plateNumber.replace(" ", "").equals(plate.replace(" ", ""), true) }
                ?.color?.takeIf { it.isNotBlank() && it != "-" }
            findViewById<TextView>(R.id.txtBannerCar).text =
                reservation.carName.ifBlank { "Kendaraan" }
            findViewById<TextView>(R.id.txtBannerPlate).text =
                if (color != null && !isMitra) "$plate • $color" else plate
            findViewById<TextView>(R.id.txtBannerService).text = reservation.serviceName
        }
        findViewById<View>(R.id.txtOfficial).visibility =
            if (conversation.isPartner || conversation.isSupport) View.VISIBLE else View.GONE

        findViewById<EditText>(R.id.edtMessage).hint = "Ketik pesan untuk ${conversation.name}..."
    }

    // Ambil pesan dari server. Hasil true jika isinya berubah.
    private suspend fun reload(): Boolean {
        val before = ChatRepository.messages(conversationId).toList()
        if (!ChatRepository.loadMessages(conversationId)) return false

        val after = ChatRepository.messages(conversationId)
        if (before == after) return false

        adapter.notifyDataSetChanged()
        if (adapter.itemCount > 0) {
            recyclerView.scrollToPosition(adapter.itemCount - 1)
        }
        return true
    }

    private fun confirmEstimate(estimate: ChatMessage.Estimate, approved: Boolean) {
        AmSheet(
            this, R.drawable.am_ic_estimate,
            if (approved) "Setujui penggantian?" else "Tunda penggantian?",
            "Periksa kembali sebelum mengirim jawaban"
        )
            .row(estimate.title, estimate.description)
            .total("Biaya tambahan", estimate.price)
            .primary(if (approved) "Ya, Setujui" else "Ya, Tunda") {
                lifecycleScope.launch {
                    if (ChatRepository.answerEstimate(conversationId, estimate, approved)) {
                        refreshMessages()
                    } else {
                        showMessage("Jawaban gagal dikirim. Periksa koneksi ke server.")
                    }
                }
            }
            .secondary("Batal")
            .show()
    }

    // Mitra: form estimasi biaya tambahan (judul, keterangan, harga)
    private fun showEstimateForm() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 16, 48, 8)
        }
        val edtTitle = EditText(this).apply { hint = "Nama perbaikan / part" }
        val edtDescription = EditText(this).apply { hint = "Keterangan (opsional)" }
        val edtPrice = EditText(this).apply {
            hint = "Harga (Rp)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        container.addView(edtTitle)
        container.addView(edtDescription)
        container.addView(edtPrice)

        AlertDialog.Builder(this)
            .setTitle("Kirim Estimasi Biaya")
            .setView(container)
            .setPositiveButton("Kirim", null)
            .setNegativeButton("Batal", null)
            .create()
            .apply {
                setOnShowListener {
                    getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val title = edtTitle.text.toString().trim()
                        val price = edtPrice.text.toString().trim().toIntOrNull()
                        when {
                            title.isEmpty() -> edtTitle.error = "Isi nama perbaikan"
                            price == null || price <= 0 -> edtPrice.error = "Isi harga yang benar"
                            else -> {
                                dismiss()
                                lifecycleScope.launch {
                                    val ok = ChatRepository.sendEstimate(
                                        conversationId,
                                        title,
                                        edtDescription.text.toString().trim(),
                                        price
                                    )
                                    if (ok) refreshMessages()
                                    else showMessage("Estimasi gagal dikirim. Periksa koneksi ke server.")
                                }
                            }
                        }
                    }
                }
                show()
            }
    }

    private fun showLocationSheet() {
        AmSheet(this, R.drawable.am_ic_location, "Kirim Lokasi", "Lokasi contoh, belum memakai GPS")
            .row("Lokasi saya", "Jl. TB Simatupang, Jakarta Selatan", icon = R.drawable.am_ic_location)
            .primary("Kirim") { send("📍 Lokasi saya: Jl. TB Simatupang, Jakarta Selatan") }
            .secondary("Batal")
            .show()
    }

    private fun showAttachmentSheet() {
        AmSheet(this, R.drawable.am_ic_add, "Lampiran", "Pilih yang ingin dikirim")
            .row("Foto atau video", "Belum tersedia", icon = R.drawable.am_ic_photo) {
                showMessage("Kirim foto belum tersedia")
            }
            .row("Lokasi", "Bagikan posisi kendaraan", icon = R.drawable.am_ic_location) {
                showLocationSheet()
            }
            .row(
                if (isMitra) "Kirim estimasi biaya" else "Minta estimasi biaya",
                if (isMitra) "Ajukan biaya tambahan ke Customer" else "Kirim pertanyaan ke bengkel",
                icon = R.drawable.am_ic_estimate
            ) {
                if (isMitra) showEstimateForm() else send("Boleh minta estimasi biayanya?")
            }
            .show()
    }

    private fun showMenuSheet(conversation: Conversation) {
        val sheet = AmSheet(this, R.drawable.am_ic_more, conversation.name, conversation.subtitle)

        ReservationRepository.byConversation(conversation.id)?.let { reservation ->
            sheet.row("Rincian biaya", reservation.serviceName, icon = R.drawable.am_ic_cost) {
                AmSheets.cost(this, reservation)
            }
        }

        sheet.row("Hubungi", "Panggilan suara", icon = R.drawable.am_ic_call) {
            AmSheets.call(this, conversation.name, conversation.subtitle)
        }
            .row("Bantuan", "Cara memakai chat", icon = R.drawable.am_ic_help) {
                AmSheets.help(this)
            }
            .show()
    }

    private fun send(text: String, onSent: () -> Unit = {}) {
        lifecycleScope.launch {
            if (ChatRepository.send(conversationId, text)) {
                onSent()
                refreshMessages()
            } else {
                showMessage("Pesan gagal dikirim. Periksa koneksi ke server.")
            }
        }
    }

    private fun refreshMessages() {
        adapter.notifyDataSetChanged()
        if (adapter.itemCount > 0) {
            recyclerView.scrollToPosition(adapter.itemCount - 1)
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
    private fun showTowingRequestForm() {
        AlertDialog.Builder(this)
            .setTitle("Permintaan Layanan Derek")
            .setMessage("Apakah kendaraan Anda dalam kondisi darurat?")
            .setCancelable(false)
            .setPositiveButton("Ya, Darurat") { _, _ ->
                send("DARURAT: Saya membutuhkan bantuan derek segera. Mohon segera hubungi saya."
                )
                refreshMessages()
            }
            .setNegativeButton("Tidak, Jadwalkan") { _, _ ->
                showScheduledTowingForm()
            }
            .setNeutralButton("Nanti") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showScheduledTowingForm() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 16, 48, 8)
        }

        fun createField(hint: String): EditText {
            return EditText(this).apply {
                this.hint = hint
                textSize = 14f
                setSingleLine(true)
            }
        }

        val edtDate = createField("Pilih tanggal derek")
        val edtTime = createField("Pilih waktu derek")
        val edtPickup = createField("Lokasi penjemputan")
        val edtDestination = createField("Tujuan derek")

        edtDate.isFocusable = false
        edtDate.isClickable = true

        edtTime.isFocusable = false
        edtTime.isClickable = true

        edtDate.setOnClickListener {
            val calendar = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    val selected = Calendar.getInstance().apply {
                        set(year, month, day)
                    }

                    edtDate.setText(
                        SimpleDateFormat(
                            "dd MMMM yyyy",
                            Locale("id", "ID")
                        ).format(selected.time)
                    )
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).apply {
                datePicker.minDate = System.currentTimeMillis()
            }.show()
        }

        edtTime.setOnClickListener {
            val calendar = Calendar.getInstance()

            TimePickerDialog(
                this,
                { _, hour, minute ->
                    edtTime.setText(
                        String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            hour,
                            minute
                        )
                    )
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        }

        container.addView(edtDate)
        container.addView(edtTime)
        container.addView(edtPickup)
        container.addView(edtDestination)

        AlertDialog.Builder(this)
            .setTitle("Jadwalkan Layanan Derek")
            .setMessage("Lengkapi informasi penjemputan kendaraan.")
            .setView(container)
            .setCancelable(false)
            .setPositiveButton("Kirim Permintaan", null)
            .setNegativeButton("Batal", null)
            .create()
            .apply {
                setOnShowListener {
                    getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener {
                            val date = edtDate.text.toString().trim()
                            val time = edtTime.text.toString().trim()
                            val pickup = edtPickup.text.toString().trim()
                            val destination =
                                edtDestination.text.toString().trim()

                            when {
                                date.isEmpty() ->
                                    edtDate.error = "Pilih tanggal"

                                time.isEmpty() ->
                                    edtTime.error = "Pilih waktu"

                                pickup.isEmpty() ->
                                    edtPickup.error = "Masukkan lokasi penjemputan"

                                destination.isEmpty() ->
                                    edtDestination.error = "Masukkan tujuan derek"

                                else -> {
                                    val requestMessage = """
                                    PERMINTAAN JADWAL DEREK

                                    Status: Tidak darurat
                                    Tanggal: $date
                                    Waktu: $time
                                    Lokasi penjemputan: $pickup
                                    Tujuan derek: $destination
                                """.trimIndent()

                                    send(requestMessage
                                    )

                                    refreshMessages()
                                    dismiss()
                                }
                            }
                        }
                }
                show()
            }
    }


    companion object {
        private const val EXTRA_CONVERSATION_ID = "conversation_id"
        private const val POLL_INTERVAL_MS = 3000L

        fun newIntent(context: Context, conversationId: Int): Intent =
            Intent(context, ChatActivity::class.java)
                .putExtra(EXTRA_CONVERSATION_ID, conversationId)
    }
}
