package com.example.automate

data class Promotion(
    val imageRes: Int,
    val destination: PromotionDestination
)

enum class PromotionDestination {
    SCHEDULE,
    WORKSHOP
}