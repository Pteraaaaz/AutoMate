package com.example.automate.chat

enum class EstimateStatus {
    WAITING,
    APPROVED,
    REJECTED
}

sealed class ChatMessage {
    data class Info(val text: String) : ChatMessage()

    data class Incoming(
        val sender: String,
        val time: String,
        val avatarRes: Int,
        val text: String
    ) : ChatMessage()

    data class Outgoing(val time: String, val text: String, val status: String) : ChatMessage()

    data class Findings(val imageRes: Int, val title: String, val note: String) : ChatMessage()

    data class Estimate(
        val title: String,
        val description: String,
        val note: String,
        val price: String,
        val status: EstimateStatus = EstimateStatus.WAITING,
        val id: Int = 0,
        val amount: Int = 0
    ) : ChatMessage()
}
