package com.example.automate.towing

data class Towing(
    val id: Int,
    val name: String,
    val imageRes: Int,
    val rating: Double,
    val reviewCount: Int,
    val distance: String,
    val startingPrice: String,
    val isAvailable: Boolean,
    val isOpen24Hours: Boolean,
    val estimatedArrival: String,
    val services: List<String>
)
