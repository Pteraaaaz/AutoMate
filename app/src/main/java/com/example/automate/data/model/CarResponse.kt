package com.example.automate.data.model

data class CarResponse(
    val id: Int,
    val brand: String,
    val model: String,
    val year: Int,
    val licensePlate: String,
    val color: String?,
    val transmission: String,
    val fuelType: String
)

data class CreateCarRequest(
    val brand: String,
    val model: String,
    val year: Int,
    val licensePlate: String,
    val color: String?,
    val transmission: String,
    val fuelType: String
)

data class DeleteCarResponse(
    val message: String
)