package com.example.automate.core

data class MitraAccount(
    val partnerId: String,
    val name: String,
    val role: UserRole
)

object MitraAccountRepository {

    val accounts = listOf(
        MitraAccount(
            partnerId = "workshop_bosch",
            name = "Bosch Car Service Simatupang",
            role = UserRole.WORKSHOP
        ),
        MitraAccount(
            partnerId = "workshop_mastertune",
            name = "MasterTune BSD",
            role = UserRole.WORKSHOP
        ),
        MitraAccount(
            partnerId = "towing_garasi",
            name = "Garasi Otomotif 24 Jam",
            role = UserRole.TOWING
        )
    )

    fun getById(partnerId: String): MitraAccount? {
        return accounts.find { it.partnerId == partnerId }
    }
}