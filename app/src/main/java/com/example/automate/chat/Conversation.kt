package com.example.automate.chat

import com.example.automate.R

enum class ConversationFilter {
    ALL,
    ACTIVE_SERVICE,
    PARTNER,
    UNREAD,
    SUPPORT
}

// Tampilan per jenis percakapan (warna dan ikon mengikuti desain)
enum class ConversationStyle(
    val statusColor: Int,
    val statusIcon: Int,
    val subtitleIcon: Int,
    val subtitleColor: Int,
    val tagIcon: Int,
    val tagColor: Int,
    val tagTextColor: Int
) {
    PARTNER(
        R.color.am_orange, R.drawable.am_ic_badge_partner, R.drawable.am_ic_calendar,
        R.color.am_orange_dark, R.drawable.am_ic_booking, R.color.am_blue_soft, R.color.am_text
    ),
    TOWING(
        R.color.am_amber, R.drawable.am_ic_badge_tow, R.drawable.am_ic_location,
        R.color.am_muted, 0, R.color.am_mint, R.color.am_green_dark
    ),
    TIRE(
        R.color.am_black, R.drawable.am_ic_badge_tire, R.drawable.am_ic_tire,
        R.color.am_muted, R.drawable.am_ic_voucher, R.color.am_blue_soft, R.color.am_text
    ),
    SUPPORT(
        R.color.am_green, 0, R.drawable.am_ic_help,
        R.color.am_muted, R.drawable.am_ic_ticket, R.color.am_blue_soft, R.color.am_orange_dark
    )
}

data class Conversation(
    val id: Int,
    val name: String,
    val subtitle: String,
    var preview: String,
    var time: String,
    var unread: Int = 0,
    val badge: String? = null,
    val tag: String = "",
    val detail: String = "",
    val avatarRes: Int,
    val style: ConversationStyle = ConversationStyle.PARTNER,
    val isActiveService: Boolean = false,
    val isPartner: Boolean = false,
    val isSupport: Boolean = false,
    // Percakapan servis yang sedang berjalan tampil di kartu atas, bukan di daftar
    val isLive: Boolean = false,
<<<<<<< HEAD
    val workshopId: Int = 0,
    val hasPendingEstimate: Boolean = false
=======
    // Identitas pemilik percakapan dari sisi Mitra
    val partnerId: String? = null
>>>>>>> b2440549ab7169251f2fdcbe740cbbf1094918cc
)
