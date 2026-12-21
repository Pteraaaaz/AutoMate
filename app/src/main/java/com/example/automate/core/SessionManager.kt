package com.example.automate.core

import android.content.Context

class SessionManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "automate_session",
        Context.MODE_PRIVATE
    )

    fun saveSession(
        accessToken: String,
        role: UserRole = UserRole.CUSTOMER,
        partnerId: String? = null
    ) {
        preferences.edit()
            .putString("access_token", accessToken)
            .putString("user_role", role.name)
            .putString("partner_id", partnerId)
            .apply()
    }

    fun saveLogin(
        role: UserRole = UserRole.CUSTOMER,
        partnerId: String? = null
    ) {
        preferences.edit()
            .putString("user_role", role.name)
            .putString("partner_id", partnerId)
            .apply()
    }

    fun getAccessToken(): String? {
        return preferences.getString("access_token", null)
            ?.takeIf { it.isNotBlank() }
    }

    fun isLoggedIn(): Boolean {
        return getAccessToken() != null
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

    fun getPartnerId(): String? {
        return preferences.getString("partner_id", null)
    }

    fun logout() {
        preferences.edit()
            .clear()
            .apply()
    }
}