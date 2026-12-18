package com.example.automate

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ChatActivity : AppCompatActivity() {

    private var conversationId = 0
    private lateinit var adapter: ChatAdapter
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        conversationId = intent.getIntExtra(EXTRA_CONVERSATION_ID, 0)
        val conversation = ChatRepository.conversation(conversationId)
        if (conversation == null) {
            finish()
            return
        }

        setContentView(R.layout.activity_chat)
        ChatRepository.markRead(conversationId)

        findViewById<ImageView>(R.id.imgChatAvatar).setImageResource(
            if (conversation.isLive) R.drawable.am_photo_asep_card else conversation.avatarRes
        )
        findViewById<TextView>(R.id.txtChatName).text = conversation.name
        findViewById<TextView>(R.id.txtChatStatus).text =
            if (conversation.isLive) "Online ΓÇó ${conversation.subtitle}" else conversation.subtitle

        // Info kendaraan hanya untuk servis yang sedang berjalan
        findViewById<View>(R.id.vehicleBanner).visibility =
            if (conversation.isLive) View.VISIBLE else View.GONE
        findViewById<View>(R.id.txtOfficial).visibility =
            if (conversation.isPartner || conversation.isSupport) View.VISIBLE else View.GONE
        findViewById<View>(R.id.txtTyping).visibility =
            if (conversation.isLive) View.VISIBLE else View.GONE

        adapter = ChatAdapter(ChatRepository.messages(conversationId), ::confirmEstimate)

        recyclerView = findViewById(R.id.rvMessages)
        recyclerView.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        recyclerView.adapter = adapter

        val input = findViewById<EditText>(R.id.edtMessage)
        input.hint = "Ketik pesan untuk ${conversation.name}..."

        findViewById<View>(R.id.btnSend).setOnClickListener {
            val text = input.text.toString().trim()
            if (text.isNotEmpty()) {
                send(text)
                input.text.clear()
            }
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<View>(R.id.btnAskEstimate).setOnClickListener {
            send("Boleh minta estimasi biayanya?")
        }
        findViewById<View>(R.id.btnCall).setOnClickListener {
            AmSheets.call(this, conversation.name, conversation.subtitle)
        }
        findViewById<View>(R.id.btnHelp).setOnClickListener { AmSheets.help(this) }
        findViewById<View>(R.id.btnSendLocation).setOnClickListener { showLocationSheet() }
        findViewById<View>(R.id.btnAttach).setOnClickListener { showAttachmentSheet() }
        findViewById<View>(R.id.btnMore).setOnClickListener { showMenuSheet(conversation) }

        // Fitur yang belum dibuat cukup memberi tahu pengguna
        mapOf(
            R.id.btnSendPhoto to "Kirim foto belum tersedia",
            R.id.btnCamera to "Kamera belum tersedia",
            R.id.btnMic to "Pesan suara belum tersedia"
        ).forEach { (id, message) ->
            findViewById<View>(id).setOnClickListener { showMessage(message) }
        }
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
                ChatRepository.answerEstimate(conversationId, estimate, approved)
                refreshMessages()
            }
            .secondary("Batal")
            .show()
    }

    private fun showLocationSheet() {
        AmSheet(this, R.drawable.am_ic_location, "Kirim Lokasi", "Lokasi contoh, belum memakai GPS")
            .row("Lokasi saya", "Jl. TB Simatupang, Jakarta Selatan", icon = R.drawable.am_ic_location)
            .primary("Kirim") { send("≡ƒôì Lokasi saya: Jl. TB Simatupang, Jakarta Selatan") }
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
            .row("Minta estimasi biaya", "Kirim pertanyaan ke bengkel", icon = R.drawable.am_ic_estimate) {
                send("Boleh minta estimasi biayanya?")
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

    private fun send(text: String) {
        ChatRepository.send(conversationId, text)
        findViewById<View>(R.id.txtTyping).visibility = View.GONE
        refreshMessages()
    }

    private fun refreshMessages() {
        adapter.notifyDataSetChanged()
        recyclerView.scrollToPosition(adapter.itemCount - 1)
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val EXTRA_CONVERSATION_ID = "conversation_id"

        fun newIntent(context: Context, conversationId: Int): Intent =
            Intent(context, ChatActivity::class.java)
                .putExtra(EXTRA_CONVERSATION_ID, conversationId)
    }
}
