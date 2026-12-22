package com.example.automate.chat

import com.example.automate.R
import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.AnswerEstimateRequest
import com.example.automate.data.model.ConversationDto
import com.example.automate.data.model.CreateConversationRequest
import com.example.automate.data.model.CreateEstimateRequest
import com.example.automate.data.model.MessageDto
import com.example.automate.data.model.OpenCustomerChatRequest
import com.example.automate.data.model.SendMessageRequest
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import retrofit2.Response
import java.util.concurrent.CancellationException

// Semua data chat berasal dari backend. Objek ini hanya menyimpan salinan
// terakhir supaya layar bisa langsung tampil sambil menunggu data terbaru.
object ChatRepository {

    private val api get() = ApiClient.chatApi

    private var conversations: List<Conversation> = emptyList()
    private val messageCache = mutableMapOf<Int, MutableList<ChatMessage>>()

    private val zone: ZoneId = ZoneId.systemDefault()
    private val hourFormat = DateTimeFormatter.ofPattern("HH:mm")
    private val dateFormat = DateTimeFormatter.ofPattern("d MMM", Locale("id", "ID"))

    // ---------- Panggilan ke server ----------


    private suspend fun <T> call(
        block: suspend () -> Response<T>
    ): Response<T>? {
        return try {
            val response = block()

            if (!response.isSuccessful) {
                android.util.Log.e(
                    "ChatRepository",
                    "HTTP ${response.code()}: ${response.errorBody()?.string()}"
                )
            }

            response
        } catch (e: CancellationException) {
            // Preserve normal coroutine cancellation.
            throw e
        } catch (e: Exception) {
            android.util.Log.e(
                "ChatRepository",
                "Chat request failed: ${e.message}",
                e
            )
            null
        }
    }


    // Partner ID jika yang login adalah Mitra; Mitra memakai daftar chat milik bengkelnya
    private val mitraId: String? get() = ApiClient.partnerId()

    // Dipanggil saat login/logout supaya data akun sebelumnya tidak tampil
    fun clear() {
        conversations = emptyList()
        messageCache.clear()
    }


    suspend fun refreshConversations(): Boolean {
        android.util.Log.d(
            "ChatRepository",
            "Refreshing conversations..."
        )

        val response = call {
            if (mitraId != null) {
                api.workshopConversations()
            } else {
                api.conversations()
            }
        }

        if (response == null) {
            android.util.Log.e("ChatRepository", "Response is NULL")
            return false
        }

        android.util.Log.d(
            "ChatRepository",
            "HTTP status: ${response.code()}"
        )

        if (!response.isSuccessful) {
            android.util.Log.e(
                "ChatRepository",
                "API failed: ${response.code()}"
            )
            return false
        }

        val body = response.body()

        android.util.Log.d(
            "ChatRepository",
            "Backend conversation count: ${body?.size ?: 0}"
        )

        body?.forEach {
            android.util.Log.d(
                "ChatRepository",
                "Conversation ID=${it.id}, name=${it.name}, " +
                        "isLive=${it.isLive}, kind=${it.kind}"
            )
        }

        if (body == null) {
            android.util.Log.e("ChatRepository", "Response body is NULL")
            return false
        }

        conversations = body.map { it.toConversation() }

        android.util.Log.d(
            "ChatRepository",
            "Stored conversation count: ${conversations.size}"
        )

        return true
    }


    suspend fun loadMessages(id: Int): Boolean {
        val body = call { api.messages(id) }?.takeIf { it.isSuccessful }?.body()
            ?: return false

        val name = body.conversation.name
        val avatar = avatarFor(body.conversation.avatarKey)
        val list = messages(id)
        list.clear()
        list.addAll(body.messages.mapNotNull { it.toChatMessage(name, avatar) })
        return true
    }

    suspend fun send(id: Int, text: String): Boolean {
        val ok = call { api.send(id, SendMessageRequest(text)) }?.isSuccessful == true
        if (ok) loadMessages(id)
        return ok
    }

    // Mitra membuka (atau membuat) percakapan dengan seorang Customer
    suspend fun openCustomer(customerId: Int): Int? =
        call { api.openCustomer(OpenCustomerChatRequest(customerId)) }
            ?.takeIf { it.isSuccessful }
            ?.body()
            ?.id

    // Mitra mengirim estimasi biaya tambahan ke Customer
    suspend fun sendEstimate(
        id: Int,
        title: String,
        description: String,
        price: Int
    ): Boolean {
        val request = CreateEstimateRequest(
            title = title,
            description = description.ifBlank { null },
            price = price
        )
        val ok = call { api.createEstimate(id, request) }?.isSuccessful == true
        if (ok) loadMessages(id)
        return ok
    }

    suspend fun answerEstimate(id: Int, estimate: ChatMessage.Estimate, approved: Boolean): Boolean {
        val ok = call { api.answerEstimate(estimate.id, AnswerEstimateRequest(approved)) }
            ?.isSuccessful == true
        if (ok) loadMessages(id)
        return ok
    }

    suspend fun markRead(id: Int) {
        if (call { api.markRead(id) }?.isSuccessful == true) {
            conversation(id)?.unread = 0
        }
    }

    suspend fun markAllRead() {
        if (call { api.markAllRead() }?.isSuccessful == true) {
            conversations.forEach { it.unread = 0 }
        }
    }

    // Membuka (atau membuat) percakapan dengan bengkel berdasarkan namanya.
    // Hasil: id percakapan, atau null jika gagal / bengkel belum terdaftar di server.
    suspend fun openWorkshop(name: String, kind: String? = null): Int? =
        call { api.createConversation(CreateConversationRequest(workshopName = name, kind = kind)) }
            ?.takeIf { it.isSuccessful }
            ?.body()
            ?.id

    // ---------- Data yang sudah tersimpan ----------

    fun conversation(id: Int): Conversation? = conversations.find { it.id == id }

    fun messages(id: Int): MutableList<ChatMessage> =
        messageCache.getOrPut(id) { mutableListOf() }

    // Mitra: percakapan dengan Customer tertentu (nama percakapan = nama Customer)
    fun conversationIdForCustomer(customerName: String): Int? =
        conversations.find { it.name == customerName }?.id

    fun conversationIdForWorkshop(workshopId: Int): Int? =
        conversations.find { it.workshopId == workshopId }?.id

    fun liveConversation(): Conversation? = conversations.find { it.isLive }

    // Daftar percakapan di halaman Pesan (tanpa kartu servis berjalan)
    fun list(filter: ConversationFilter, query: String): List<Conversation> =
        conversations.filter {
            !it.isLive && matches(it, filter) && matchesQuery(it, query)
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
        conversation(id)?.hasPendingEstimate == true ||
            messages(id).any { it is ChatMessage.Estimate && it.status == EstimateStatus.WAITING }

    // ---------- Pengubah data server -> model layar ----------

    private fun ConversationDto.toConversation(): Conversation {
        val style = when (kind) {
            "TOWING" -> ConversationStyle.TOWING
            "TIRE" -> ConversationStyle.TIRE
            "SUPPORT" -> ConversationStyle.SUPPORT
            else -> ConversationStyle.PARTNER
        }
        return Conversation(
            id = id,
            name = name,
            subtitle = subtitle.orEmpty(),
            preview = preview.orEmpty(),
            time = conversationTime(lastMessageAt),
            unread = unread,
            badge = badge,
            tag = tag.orEmpty(),
            detail = detail.orEmpty(),
            avatarRes = avatarFor(avatarKey),
            style = style,
            isActiveService = isActiveService,
            isPartner = kind != "SUPPORT",
            isSupport = kind == "SUPPORT",
            isLive = isLive,
            workshopId = workshopId,
            hasPendingEstimate = hasPendingEstimate,
            partnerId = mitraId ?: PartnerDirectory.idFor(name)
        )
    }

    private fun MessageDto.toChatMessage(contactName: String, avatar: Int): ChatMessage? {
        val body = text.orEmpty()
        val time = messageTime(createdAt)
        return when {
            sender == "SYSTEM" || type == "INFO" -> ChatMessage.Info(body)

            type == "FINDINGS" -> ChatMessage.Findings(
                imageFor(imageKey), title.orEmpty(), note.orEmpty()
            )

            type == "ESTIMATE" -> estimate?.let {
                ChatMessage.Estimate(
                    title = it.title.orEmpty(),
                    description = it.description.orEmpty(),
                    note = it.note.orEmpty(),
                    price = rupiah(it.price.toLong()),
                    status = when (it.status) {
                        "APPROVED" -> EstimateStatus.APPROVED
                        "REJECTED" -> EstimateStatus.REJECTED
                        else -> EstimateStatus.WAITING
                    },
                    id = id,
                    amount = it.price.toInt()
                )
            }

            mine -> ChatMessage.Outgoing(
                time, body, if (readAt != null) "Dibaca" else "Terkirim"
            )

            else -> ChatMessage.Incoming(contactName, time, avatar, body)
        }
    }

    private fun avatarFor(key: String?): Int = when (key) {
        "asep" -> R.drawable.am_photo_asep
        "mastertune" -> R.drawable.am_photo_mastertune
        "garasi" -> R.drawable.am_photo_garasi
        "nawilis" -> R.drawable.am_photo_nawilis
        "care" -> R.drawable.am_avatar_care
        "bosch" -> R.drawable.am_photo_bosch
        else -> R.drawable.am_profile
    }

    private fun imageFor(key: String?): Int = when (key) {
        "inspection" -> R.drawable.am_photo_inspection
        else -> R.drawable.am_photo_inspection
    }

    private fun parse(iso: String?): ZonedDateTime? =
        try {
            Instant.parse(iso).atZone(zone)
        } catch (_: Exception) {
            null
        }

    private fun messageTime(iso: String?): String {
        val time = parse(iso) ?: return ""
        val today = LocalDate.now(zone)
        return when (time.toLocalDate()) {
            today -> time.format(hourFormat)
            today.minusDays(1) -> "Kemarin ${time.format(hourFormat)}"
            else -> "${time.format(dateFormat)} ${time.format(hourFormat)}"
        }
    }

    private fun conversationTime(iso: String?): String {
        val time = parse(iso) ?: return ""
        val today = LocalDate.now(zone)
        return when (time.toLocalDate()) {
            today -> time.format(hourFormat)
            today.minusDays(1) -> "Kemarin"
            else -> time.format(dateFormat)
        }
    }

    private fun rupiah(value: Long): String =
        "Rp " + java.text.NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(value)

    // ---------- Tampilan Mitra ----------

    fun listForPartner(
        partnerId: String,
        filter: ConversationFilter,
        query: String
    ): List<Conversation> =
        conversations.filter {
            it.partnerId == partnerId && !it.isLive &&
                matches(it, filter) && matchesQuery(it, query)
        }

    fun liveConversationForPartner(partnerId: String): Conversation? =
        conversations.find { it.partnerId == partnerId && it.isLive }

    fun countForPartner(partnerId: String, filter: ConversationFilter): Int =
        conversations.count {
            it.partnerId == partnerId &&
                (filter == ConversationFilter.ALL || matches(it, filter)) &&
                (filter == ConversationFilter.ALL || !it.isLive)
        }

    fun totalUnreadForPartner(partnerId: String): Int =
        conversations.filter { it.partnerId == partnerId }.sumOf { it.unread }

    fun markAllReadForPartner(partnerId: String) {
        conversations.filter { it.partnerId == partnerId }.forEach { it.unread = 0 }
    }
}
