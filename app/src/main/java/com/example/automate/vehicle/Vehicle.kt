package com.example.automate.vehicle

data class Vehicle(
    val id: String,
    val brand: String,
    val model: String,
    val year: Int,
    val plateNumber: String,
    val color: String,
    val transmission: String,
    val fuelType: String
) {
    fun getDisplayName(): String {
        return "$brand $model ($year)"
    }

    fun getDisplayDetails(): String {
        return "$plateNumber • $color"
    }
}