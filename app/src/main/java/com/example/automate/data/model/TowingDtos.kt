package com.example.automate.data.model

data class TowingProviderResponse(
    val id: Int,
    val name: String,
    val description: String?,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double?,
    val phoneNumber: String,
    val isAvailable: Boolean,
    val isOpen24Hours: Boolean,
    val startingPrice: Double
)

data class CreateTowingRequestDto(
    val towingProviderId: Int,
    val pickupAddress: String,
    val pickupLatitude: Double,
    val pickupLongitude: Double,
    val destinationAddress: String,
    val destinationLatitude: Double,
    val destinationLongitude: Double,
    val vehicleDescription: String,
    val notes: String? = null
)


data class TowingCustomerResponse(
    val id: Int,
    val name: String,
    val phoneNumber: String?
)

data class UpdateTowingStatusDto(
    val status: String,
    val finalPrice: Double? = null
)

data class TowingRequestResponse(
    val id: Int,
    val pickupAddress: String,
    val destinationAddress: String?,
    val vehicleDescription: String,
    val notes: String?,
    val estimatedPrice: Double?,
    val finalPrice: Double?,
    val status: String,
    val createdAt: String,
    val customer: TowingCustomerResponse? = null
)

