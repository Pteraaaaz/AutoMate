package com.example.automate.core

import android.content.Context

class SessionManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "automate_session",
        Context.MODE_PRIVATE
    )

    fun saveLogin() {
        preferences.edit()
            .putBoolean("is_logged_in", true)
            .apply()
    }

    fun isLoggedIn(): Boolean {
        return preferences.getBoolean("is_logged_in", false)
    }

    fun logout() {
        preferences.edit()
            .clear()
            .apply()
    }
}
