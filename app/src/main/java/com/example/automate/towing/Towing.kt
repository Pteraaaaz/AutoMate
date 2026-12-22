
package com.example.automate.towing

data class Towing(
    val id: Int,
    val name: String,
    val imageRes: Int,
    val rating: Double?,
    val distance: String,
    val startingPrice: Double,
    val address: String,
    val description: String?,
    val phoneNumber: String,
    val isAvailable: Boolean,
    val isOpen24Hours: Boolean
)
