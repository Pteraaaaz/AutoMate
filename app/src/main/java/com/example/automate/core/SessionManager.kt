package com.example.automate.core

import android.content.Context

class SessionManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "automate_session",
        Context.MODE_PRIVATE
    )

    fun saveLogin(
        role: UserRole = UserRole.CUSTOMER,
        partnerId: String? = null
    ) {
        preferences.edit()
            .putBoolean("is_logged_in", true)
            .putString("user_role", role.name)
            .putString("partner_id", partnerId)
            .apply()
    }

    fun isLoggedIn(): Boolean {
        return preferences.getBoolean("is_logged_in", false)
    }

    fun getUserRole(): UserRole {
        val savedRole = preferences.getString(
            "user_role",
            UserRole.CUSTOMER.name
        )

        return runCatching {
            UserRole.valueOf(savedRole ?: UserRole.CUSTOMER.name)
        }.getOrDefault(UserRole.CUSTOMER)
    }

    fun logout() {
        preferences.edit()
            .clear()
            .apply()
    }

    fun getPartnerId(): String? {
        return preferences.getString("partner_id", null)
    }
}