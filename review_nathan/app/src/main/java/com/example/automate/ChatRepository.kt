package com.example.automate

import java.time.LocalTime
import java.time.format.DateTimeFormatter

// Data dummy yang disimpan di memori. Backend belum punya tabel chat.
object ChatRepository {

    const val LIVE_CONVERSATION_ID = 1

    private val conversations = listOf(
        Conversation(
            LIVE_CONVERSATION_ID, "Asep Supriyadi", "Bosch Car Service Simatupang",
            "Untuk rem belakang masih tebal 70% Pak, tidak perlu ganti dulu.",
            "10:19", unread = 1, avatarRes = R.drawable.am_photo_asep,
            isActiveService = true, isPartner = true, isLive = true
        ),
        Conversation(
            2, "MasterTune BSD", "Servis Berkala ΓÇó Besok, 09:30 WIB",
            "Halo Pak Dimas, jadwal reservasi Tune Up & Spooring 3D besok sudah kami konfirmasi ya.",
            "08:45", unread = 1, badge = "MITRA RESMI",
            tag = "Booking #MT-8842", detail = "Suzuki Baleno (B 2991 KDA)",
            avatarRes = R.drawable.am_photo_mastertune,
            isActiveService = true, isPartner = true
        ),
        Conversation(
            3, "Garasi Otomotif 24 Jam", "Siaga Lapangan & Derek Cepat",
            "Terima kasih telah berkonsultasi mengenai aki tekor minggu lalu. Jangan ragu hubungi kami.",
            "Kemarin", tag = "Siaga 24 Jam", detail = "Tersedia Derek Tol Jagorawi & JORR",
            style = ConversationStyle.TOWING,
            avatarRes = R.drawable.am_photo_garasi, isPartner = true
        ),
        Conversation(
            4, "Nawilis Quick Cilandak", "Tanya Estimasi Ban & Spooring",
            "Paket ban Michelin Primacy 4 R17 sedang promo diskon 15% gratis spooring.",
            "2 hr lalu", tag = "Voucher Ban 15%", detail = "Estimasi: Rp 4.250.000",
            style = ConversationStyle.TIRE,
            avatarRes = R.drawable.am_photo_nawilis, isPartner = true
        ),
        Conversation(
            5, "AutoMate Care Support", "Layanan Bantuan Resmi 24/7",
            "Klaim voucher servis mudik diskon 25% Anda telah aktif dan dapat langsung diaplikasikan.",
            "3 hr lalu", badge = "OFFICIAL",
            tag = "Voucher Aktif", detail = "Tiket #CS-91823",
            style = ConversationStyle.SUPPORT, avatarRes = R.drawable.am_avatar_care, isSupport = true
        )
    )

    private val messages = mutableMapOf<Int, MutableList<ChatMessage>>(
        LIVE_CONVERSATION_ID to mutableListOf(
            ChatMessage.Info("Sesi konsultasi dimulai terkait Reservasi #SRV-8921"),
            ChatMessage.Incoming(
                "Asep Supriyadi", "10:14", R.drawable.am_photo_asep_1,
                "Selamat pagi Pak Dimas, HR-V nya sudah kami periksa menyeluruh. " +
                    "Kondisi oli mesin sudah hitam pekat dan filter udara tampak tersumbat " +
                    "kotoran debu. Ini dokumentasi kondisinya ya Pak:"
            ),
            ChatMessage.Findings(
                R.drawable.am_photo_inspection, "Temuan Inspeksi #1",
                "Catatan Teknisi: Viskositas oli drop signifikan (<5.000 KM terakhir). " +
                    "Sirkulasi AC juga bau apek akibat filter kabin kotor."
            ),
            ChatMessage.Estimate(
                "Penggantian Filter Kabin Carbon",
                "Part OEM Honda Genuine Part",
                "Biaya jasa pemasangan sudah termasuk promo paket servis.",
                "Rp 185.000"
            ),
            ChatMessage.Outgoing(
                "10:17",
                "Baik mas Asep, tolong diganti sekalian ya biar tarikannya enteng lagi. " +
                    "Kira-kira rem belakang perlu dibubut juga kah?",
                status = "Dibaca"
            ),
            ChatMessage.Incoming(
                "Asep Supriyadi", "10:19", R.drawable.am_photo_asep_2,
                "Untuk rem masih tebal 70% Pak, piringan cakram juga rata. Sangat aman sampai " +
                    "servis berkala 10.000 KM berikutnya. Sedang kami semprot & bersihkan " +
                    "tromolnya saja ≡ƒæì"
            )
        )
    )

    fun conversation(id: Int): Conversation? = conversations.find { it.id == id }

    fun messages(id: Int): MutableList<ChatMessage> = messages.getOrPut(id) {
        val conversation = conversation(id)
        if (conversation == null) {
            mutableListOf()
        } else {
            mutableListOf(
                ChatMessage.Incoming(
                    conversation.name, conversation.time, conversation.avatarRes,
                    conversation.preview
                )
            )
        }
    }

    fun liveConversation(): Conversation? = conversations.find { it.isLive }

    // Daftar percakapan di halaman Pesan (tanpa kartu servis berjalan)
    fun list(filter: ConversationFilter, query: String): List<Conversation> =
        conversations.filter { !it.isLive && matches(it, filter) && matchesQuery(it, query) }

    fun matches(conversation: Conversation, filter: ConversationFilter): Boolean =
        when (filter) {
            ConversationFilter.ALL -> true
            ConversationFilter.ACTIVE_SERVICE -> conversation.isActiveService
            ConversationFilter.PARTNER -> conversation.isPartner
            ConversationFilter.UNREAD -> conversation.unread > 0
            ConversationFilter.SUPPORT -> conversation.isSupport
        }

    fun matchesQuery(conversation: Conversation, query: String): Boolean {
        val keyword = query.trim()
        return listOf(conversation.name, conversation.subtitle, conversation.preview)
            .any { it.contains(keyword, ignoreCase = true) }
    }

    fun count(filter: ConversationFilter): Int =
        if (filter == ConversationFilter.ALL) {
            conversations.count { !it.isLive }
        } else {
            conversations.count { matches(it, filter) }
        }

    fun totalUnread(): Int = conversations.sumOf { it.unread }

    fun hasPendingEstimate(id: Int): Boolean =
        messages(id).any { it is ChatMessage.Estimate && it.status == EstimateStatus.WAITING }

    fun markRead(id: Int) {
        conversation(id)?.unread = 0
    }

    fun markAllRead() {
        conversations.forEach { it.unread = 0 }
    }

    fun send(id: Int, text: String) {
        val time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        messages(id).add(ChatMessage.Outgoing(time, text, status = "Terkirim"))
        conversation(id)?.let {
            it.preview = text
            it.time = time
        }
    }

    fun answerEstimate(id: Int, estimate: ChatMessage.Estimate, approved: Boolean) {
        estimate.status = if (approved) EstimateStatus.APPROVED else EstimateStatus.REJECTED
        val action = if (approved) "menyetujui" else "menunda"
        messages(id).add(ChatMessage.Info("Anda $action ${estimate.title}"))
    }
}
