package com.example.automate.chat

import com.example.automate.R
import com.example.automate.towing.Towing
import com.example.automate.workshop.Workshop
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// Data dummy yang disimpan di memori. Backend belum punya tabel chat.
object ChatRepository {

    const val LIVE_CONVERSATION_ID = 1

    private var conversations = listOf(
        Conversation(
            LIVE_CONVERSATION_ID,
            "Asep Supriyadi",
            "Bosch Car Service Simatupang",
            "Untuk rem belakang masih tebal 70% Pak, tidak perlu ganti dulu.",
            "10:19",
            unread = 1,
            avatarRes = R.drawable.am_photo_asep,
            isActiveService = true,
            isPartner = true,
            isLive = true,
            partnerId = "workshop_bosch"
        ),
        Conversation(
            2, "MasterTune BSD", "Servis Berkala • Besok, 09:30 WIB",
            "Halo Pak Dimas, jadwal reservasi Tune Up & Spooring 3D besok sudah kami konfirmasi ya.",
            "08:45", unread = 1, badge = "MITRA RESMI",
            tag = "Booking #MT-8842", detail = "Suzuki Baleno (B 2991 KDA)",
            avatarRes = R.drawable.am_photo_mastertune,
            isActiveService = true, isPartner = true,
            partnerId = "workshop_mastertune"
        ),
        Conversation(
            3, "Garasi Otomotif 24 Jam", "Siaga Lapangan & Derek Cepat",
            "Terima kasih telah berkonsultasi mengenai aki tekor minggu lalu. Jangan ragu hubungi kami.",
            "Kemarin", tag = "Siaga 24 Jam", detail = "Tersedia Derek Tol Jagorawi & JORR",
            style = ConversationStyle.TOWING,
            avatarRes = R.drawable.am_photo_garasi, isPartner = true,
            partnerId = "towing_garasi"
        ),
        Conversation(
            4, "Nawilis Quick Cilandak", "Tanya Estimasi Ban & Spooring",
            "Paket ban Michelin Primacy 4 R17 sedang promo diskon 15% gratis spooring.",
            "2 hr lalu", tag = "Voucher Ban 15%", detail = "Estimasi: Rp 4.250.000",
            style = ConversationStyle.TIRE,
            avatarRes = R.drawable.am_photo_nawilis, isPartner = true,
            partnerId = "workshop_nawilis"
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

        // ID 1 - Asep Supriyadi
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
                "Dibaca"
            ),
            ChatMessage.Incoming(
                "Asep Supriyadi", "10:19", R.drawable.am_photo_asep_2,
                "Untuk rem masih tebal 70% Pak, piringan cakram juga rata. Sangat aman sampai " +
                        "servis berkala 10.000 KM berikutnya. Sedang kami semprot & bersihkan tromolnya saja."
            )
        ),

        // ID 2 - MasterTune BSD
        2 to mutableListOf(
            ChatMessage.Info("Percakapan terkait Booking #MT-8842"),
            ChatMessage.Incoming(
                "MasterTune BSD", "08:30", R.drawable.am_photo_mastertune,
                "Selamat pagi Pak Dimas. Kami ingin mengonfirmasi jadwal servis Tune Up & Spooring 3D untuk besok."
            ),
            ChatMessage.Outgoing(
                "08:35",
                "Pagi, betul. Untuk besok pukul 09:30 masih tersedia ya?",
                "Dibaca"
            ),
            ChatMessage.Incoming(
                "MasterTune BSD", "08:40", R.drawable.am_photo_mastertune,
                "Betul Pak, jadwal pukul 09:30 WIB masih tersedia. Kendaraan Suzuki Baleno B 2991 KDA sudah kami catat."
            ),
            ChatMessage.Estimate(
                "Paket Tune Up & Spooring 3D",
                "Pemeriksaan mesin, pembersihan throttle body, dan spooring 3D.",
                "Estimasi biaya dapat berubah setelah pemeriksaan kendaraan.",
                "Rp 850.000"
            ),
            ChatMessage.Outgoing(
                "08:44",
                "Baik, saya konfirmasi untuk jadwal tersebut. Terima kasih.",
                "Dibaca"
            ),
            ChatMessage.Incoming(
                "MasterTune BSD", "08:45", R.drawable.am_photo_mastertune,
                "Terima kasih Pak Dimas. Reservasi besok sudah kami konfirmasi."
            )
        ),

        // ID 3 - Garasi Otomotif 24 Jam
        3 to mutableListOf(
            ChatMessage.Info("Riwayat konsultasi layanan derek"),
            ChatMessage.Outgoing(
                "Kemarin",
                "Halo, apakah tersedia layanan derek untuk kendaraan yang mogok?",
                "Dibaca"
            ),
            ChatMessage.Incoming(
                "Garasi Otomotif 24 Jam", "Kemarin",
                R.drawable.am_photo_garasi,
                "Halo Pak, tersedia. Kami melayani derek 24 jam untuk wilayah Jakarta dan sekitarnya."
            ),
            ChatMessage.Outgoing(
                "Kemarin",
                "Kalau untuk area Tol Jagorawi apakah bisa?",
                "Dibaca"
            ),
            ChatMessage.Incoming(
                "Garasi Otomotif 24 Jam", "Kemarin",
                R.drawable.am_photo_garasi,
                "Bisa Pak. Tim kami juga melayani area Tol Jagorawi dan JORR. Silakan hubungi kami jika membutuhkan bantuan."
            ),
            ChatMessage.Info("Konsultasi selesai")
        ),

        // ID 4 - Nawilis Quick Cilandak
        4 to mutableListOf(
            ChatMessage.Info("Konsultasi estimasi ban dan spooring"),
            ChatMessage.Incoming(
                "Nawilis Quick Cilandak", "2 hr lalu",
                R.drawable.am_photo_nawilis,
                "Selamat siang Pak Dimas. Ada yang bisa kami bantu terkait ban atau spooring kendaraan?"
            ),
            ChatMessage.Outgoing(
                "2 hr lalu",
                "Saya ingin bertanya mengenai harga ban Michelin Primacy 4 R17.",
                "Dibaca"
            ),
            ChatMessage.Incoming(
                "Nawilis Quick Cilandak", "2 hr lalu",
                R.drawable.am_photo_nawilis,
                "Untuk Michelin Primacy 4 R17 saat ini tersedia promo diskon 15% dan gratis spooring."
            ),
            ChatMessage.Estimate(
                "Michelin Primacy 4 R17",
                "Paket penggantian ban dengan bonus spooring.",
                "Harga estimasi mengikuti ketersediaan stok dan promo.",
                "Rp 4.250.000"
            ),
            ChatMessage.Outgoing(
                "2 hr lalu",
                "Baik, terima kasih atas informasinya.",
                "Dibaca"
            )
        ),

        // ID 5 - AutoMate Care Support
        5 to mutableListOf(
            ChatMessage.Info("Layanan bantuan AutoMate Care"),
            ChatMessage.Incoming(
                "AutoMate Care Support", "3 hr lalu",
                R.drawable.am_avatar_care,
                "Halo Pak Dimas, terima kasih telah menghubungi AutoMate Care. Ada yang bisa kami bantu?"
            ),
            ChatMessage.Outgoing(
                "3 hr lalu",
                "Saya ingin memastikan apakah voucher servis saya sudah aktif.",
                "Dibaca"
            ),
            ChatMessage.Incoming(
                "AutoMate Care Support", "3 hr lalu",
                R.drawable.am_avatar_care,
                "Kami informasikan bahwa klaim voucher servis mudik diskon 25% Anda telah aktif dan dapat langsung digunakan."
            ),
            ChatMessage.Outgoing(
                "3 hr lalu",
                "Baik, terima kasih atas bantuannya.",
                "Dibaca"
            ),
            ChatMessage.Incoming(
                "AutoMate Care Support", "3 hr lalu",
                R.drawable.am_avatar_care,
                "Sama-sama Pak Dimas. Jika membutuhkan bantuan lainnya, silakan hubungi kami kembali."
            )
        )
    )


    fun conversation(id: Int): Conversation? = conversations.find { it.id == id }

    fun messages(id: Int): MutableList<ChatMessage> =
        messages.getOrPut(id) {
            mutableListOf()
        }

    fun liveConversation(): Conversation? = conversations.find { it.isLive }

    // Daftar percakapan di halaman Pesan (tanpa kartu servis berjalan)
    fun list(
        filter: ConversationFilter,
        query: String
    ): List<Conversation> =
        conversations.filter {
            !it.isLive &&
                    matches(it, filter) &&
                    matchesQuery(it, query)
        }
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

    fun findByWorkshopId(workshopId: Int): Conversation? {
        return when (workshopId) {
            1 -> conversation(LIVE_CONVERSATION_ID)
            3 -> conversation(4)
            else -> conversations.find {
                it.name.equals(
                    when (workshopId) {
                        2 -> "Auto2000 BSD"
                        else -> ""
                    },
                    ignoreCase = true
                )
            }
        }
    }


    fun createConversation(workshop: Workshop): Int {

        // Cocokkan bengkel dengan percakapan yang sudah tersedia.
        val existing = when (workshop.id) {
            1 -> conversation(LIVE_CONVERSATION_ID) // Bosch - Asep
            2 -> conversation(2) // Auto2000 - MasterTune (sementara)
            3 -> conversation(4) // Nawilis
            else -> findByWorkshopName(workshop.name)
        }

        if (existing != null) return existing.id

        // Jika belum ada, buat percakapan baru.
        val newId = (conversations.maxOfOrNull { it.id } ?: 0) + 1

        val newConversation = Conversation(
            id = newId,
            name = workshop.name,
            subtitle = "Konsultasi Bengkel",
            preview = "",
            time = LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm")
            ),
            avatarRes = workshop.imageRes,
            isPartner = true
        )

        conversations = conversations + newConversation

        return newId
    }


    fun findByWorkshopName(name: String): Conversation? {
        return conversations.find {
            it.name.equals(name, ignoreCase = true)
        }
    }

    fun createTowingConversation(towing: Towing): Int {
        val existing = conversations.find {
            it.name.equals(towing.name, ignoreCase = true)
        }

        if (existing != null) return existing.id

        val newId = (conversations.maxOfOrNull { it.id } ?: 0) + 1

        val newConversation = Conversation(
            id = newId,
            name = towing.name,
            subtitle = "Layanan Derek • ${towing.distance}",
            preview = "Percakapan layanan derek dimulai",
            time = LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm")
            ),
            avatarRes = towing.imageRes,
            style = ConversationStyle.TOWING,
            isPartner = true
        )

        conversations = conversations + newConversation

        messages[newId] = mutableListOf(
            ChatMessage.Info("Percakapan layanan derek dimulai")
        )

        return newId
    }

    fun listForPartner(
        partnerId: String,
        filter: ConversationFilter,
        query: String
    ): List<Conversation> {
        return conversations.filter {
            it.partnerId == partnerId &&
                    !it.isLive &&
                    matches(it, filter) &&
                    matchesQuery(it, query)
        }
    }

    fun liveConversationForPartner(partnerId: String): Conversation? {
        return conversations.find {
            it.partnerId == partnerId && it.isLive
        }
    }

    fun countForPartner(
        partnerId: String,
        filter: ConversationFilter
    ): Int {
        return conversations.count {
            it.partnerId == partnerId &&
                    (filter == ConversationFilter.ALL || matches(it, filter)) &&
                    (filter == ConversationFilter.ALL || !it.isLive)
        }
    }

    fun totalUnreadForPartner(partnerId: String): Int {
        return conversations
            .filter { it.partnerId == partnerId }
            .sumOf { it.unread }
    }

    fun markAllReadForPartner(partnerId: String) {
        conversations
            .filter { it.partnerId == partnerId }
            .forEach { it.unread = 0 }
    }

}
