package com.example.automate.workshop

data class Workshop(
    val id: Int,
    val name: String,
    val imageRes: Int,
    val tag: String,
    val rating: Double,
    val reviewCount: Int,
    val distance: String,
    val startingPrice: String,
    val isOpen: Boolean,
    val openingHours: String,
    val facilities: List<String>,

    val category: String = "",
    val isOfficial: Boolean = false,
    val isOpen24Hours: Boolean = false,
    val hasHomeService: Boolean = false
)

enum class WorkshopAction {
    DETAIL,
    CHAT,
    BOOKING
}

