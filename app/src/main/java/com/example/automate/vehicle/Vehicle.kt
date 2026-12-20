package com.example.automate.vehicle

data class Vehicle(
    val id: String,
    val brand: String,
    val model: String,
    val year: String,
    val plateNumber: String,
    val color: String
) {
    fun getDisplayName(): String {
        return "$brand $model ($year)"
    }

    fun getDisplayDetails(): String {
        return "$plateNumber • $color"
    }
}
