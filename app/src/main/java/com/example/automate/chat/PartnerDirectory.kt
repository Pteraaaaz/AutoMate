package com.example.automate.chat

// Menghubungkan nama bengkel di server dengan Partner ID yang dipakai login Mitra
object PartnerDirectory {
    private val ids = listOf(
        "bosch" to "workshop_bosch",
        "mastertune" to "workshop_mastertune",
        "garasi" to "towing_garasi",
        "nawilis" to "workshop_nawilis"
    )

    fun idFor(workshopName: String): String? {
        val key = workshopName.lowercase()
        return ids.firstOrNull { it.first in key }?.second
    }
}
