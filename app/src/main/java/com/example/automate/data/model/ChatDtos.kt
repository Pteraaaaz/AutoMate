package com.example.automate.data.model

data class ConversationDto(
    val id: Int,
    val name: String,
    val subtitle: String?,
    val preview: String?,
    val lastMessageAt: String?,
    val unread: Int = 0,
    val badge: String?,
    val tag: String?,
    val detail: String?,
    val avatarKey: String?,
    val kind: String,
    val isActiveService: Boolean = false,
    val isLive: Boolean = false,
    val hasPendingEstimate: Boolean = false,
    val workshopId: Int = 0,
    val bookingId: Int?
)

data class EstimateDto(
    val title: String?,
    val description: String?,
    val note: String?,
    val price: Double = 0.0,
    val status: String?
)

data class MessageDto(
    val id: Int,
    val sender: String,
    val type: String,
    val mine: Boolean = false,
    val text: String?,
    val title: String?,
    val note: String?,
    val imageKey: String?,
    val createdAt: String?,
    val readAt: String?,
    val estimate: EstimateDto?
)

data class ChatHeaderDto(
    val id: Int,
    val name: String,
    val subtitle: String?,
    val avatarKey: String?,
    val kind: String?,
    val badge: String?,
    val isLive: Boolean = false,
    val bookingId: Int?
)

data class MessagesResponse(
    val conversation: ChatHeaderDto,
    val messages: List<MessageDto>
)

data class SendMessageRequest(val text: String)

data class CreateEstimateRequest(
    val title: String,
    val description: String? = null,
    val note: String? = null,
    val price: Int
)

data class OpenCustomerChatRequest(val customerId: Int)

data class AnswerEstimateRequest(val approved: Boolean)

data class CreateConversationRequest(
    val workshopId: Int? = null,
    val workshopName: String? = null,
    val kind: String? = null
)

data class CreateConversationResponse(val id: Int)
