package com.example.automate.core

import android.content.Context
import android.util.Base64
import org.json.JSONObject

class SessionManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "automate_session",
        Context.MODE_PRIVATE
    )

    fun saveAccessToken(token: String) {
        require(token.isNotBlank()) {
            "Access token cannot be empty"
        }

        preferences.edit()
            .putString(KEY_ACCESS_TOKEN, token)
            .apply()
    }

    fun getAccessToken(): String? {
        val token = preferences.getString(KEY_ACCESS_TOKEN, null)
            ?: return null

        if (!hasValidExpiry(token)) {
            preferences.edit()
                .remove(KEY_ACCESS_TOKEN)
                .apply()

            return null
        }

        return token
    }

    fun isLoggedIn(): Boolean {
        return getAccessToken() != null
    }

    fun logout() {
        preferences.edit()
            .clear()
            .apply()
    }

    private fun hasValidExpiry(token: String): Boolean {
        return try {
            val payload = token.split(".").getOrNull(1)
                ?: return false

            val decoded = Base64.decode(
                payload,
                Base64.URL_SAFE or
                        Base64.NO_WRAP or
                        Base64.NO_PADDING
            )

            val json = JSONObject(
                String(decoded, Charsets.UTF_8)
            )

            val expiration = json.optLong("exp", 0L)
            val currentTime = System.currentTimeMillis() / 1000L

            expiration > currentTime

        } catch (_: Exception) {
            false
        }
    }

    private companion object {
        const val KEY_ACCESS_TOKEN = "access_token"
    }
}
