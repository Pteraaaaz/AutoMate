package com.example.automate.profile

import android.content.Context
import android.net.Uri

object ProfileStorage {

    private const val PREF_NAME = "automate_profile"

    private const val KEY_PROFILE_IMAGE = "profile_image"
    private const val KEY_NAME = "profile_name"
    private const val KEY_EMAIL = "profile_email"
    private const val KEY_PHONE = "profile_phone"

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    // PROFILE IMAGE
    fun saveProfileImage(context: Context, uri: Uri) {
        preferences(context).edit()
            .putString(KEY_PROFILE_IMAGE, uri.toString())
            .apply()
    }

    fun getProfileImage(context: Context): Uri? {
        val savedUri = preferences(context)
            .getString(KEY_PROFILE_IMAGE, null)

        return savedUri?.let { Uri.parse(it) }
    }

    // PROFILE INFORMATION
    fun saveProfile(
        context: Context,
        name: String,
        email: String,
        phone: String
    ) {
        preferences(context).edit()
            .putString(KEY_NAME, name)
            .putString(KEY_EMAIL, email)
            .putString(KEY_PHONE, phone)
            .apply()
    }

    // Nama dari akun yang login; null jika belum pernah dimuat dari server
    fun getNameOrNull(context: Context): String? =
        preferences(context).getString(KEY_NAME, null)?.takeIf { it.isNotBlank() }

    // Dipanggil saat logout supaya nama akun lama tidak tampil di akun berikutnya
    fun clearProfile(context: Context) {
        preferences(context).edit()
            .remove(KEY_NAME)
            .remove(KEY_EMAIL)
            .remove(KEY_PHONE)
            .apply()
    }

    fun getName(context: Context): String {
        return preferences(context)
            .getString(KEY_NAME, "Nama Pengguna") ?: "Nama Pengguna"
    }

    fun getEmail(context: Context): String {
        return preferences(context)
            .getString(KEY_EMAIL, "user@email.com") ?: "user@email.com"
    }

    fun getPhone(context: Context): String {
        return preferences(context)
            .getString(KEY_PHONE, "08xxxxxxxxxx") ?: "08xxxxxxxxxx"
    }
}
