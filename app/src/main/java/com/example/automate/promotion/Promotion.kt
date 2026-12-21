package com.example.automate.promotion

data class Promotion(
    val imageRes: Int,
    val destination: PromotionDestination?
)

enum class PromotionDestination {
    SCHEDULE,
    WORKSHOP,
    TOWING
}
