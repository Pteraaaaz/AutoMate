package com.example.automate.notification

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object NotificationStorage {

    private const val PREF_NAME = "automate_notifications"
    private const val KEY_NOTIFICATIONS = "notifications"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getNotifications(context: Context): MutableList<Notification> {
        val json = prefs(context).getString(KEY_NOTIFICATIONS, null)
            ?: return mutableListOf()

        val result = mutableListOf<Notification>()

        try {
            val array = JSONArray(json)

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                result.add(
                    Notification(
                        id = item.getString("id"),
                        title = item.getString("title"),
                        message = item.getString("message"),
                        category = item.getString("category"),
                        date = item.getString("date"),
                        isRead = item.getBoolean("isRead")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return result
    }

    private fun saveNotifications(
        context: Context,
        notifications: List<Notification>
    ) {
        val array = JSONArray()

        notifications.forEach { notification ->
            val item = JSONObject().apply {
                put("id", notification.id)
                put("title", notification.title)
                put("message", notification.message)
                put("category", notification.category)
                put("date", notification.date)
                put("isRead", notification.isRead)
            }

            array.put(item)
        }

        prefs(context).edit()
            .putString(KEY_NOTIFICATIONS, array.toString())
            .apply()
    }

    fun addNotification(
        context: Context,
        notification: Notification
    ) {
        val notifications = getNotifications(context)

        notifications.add(
            0,
            notification.copy(
                id = UUID.randomUUID().toString(),
                isRead = false
            )
        )

        saveNotifications(context, notifications)
    }

    fun markAsRead(context: Context, notificationId: String) {
        val notifications = getNotifications(context)

        val updated = notifications.map { notification ->
            if (notification.id == notificationId) {
                notification.copy(isRead = true)
            } else {
                notification
            }
        }

        saveNotifications(context, updated)
    }

    fun markAllAsRead(context: Context) {
        val notifications = getNotifications(context)

        val updated = notifications.map {
            it.copy(isRead = true)
        }

        saveNotifications(context, updated)
    }

    fun deleteNotification(context: Context, notificationId: String) {
        val notifications = getNotifications(context)

        notifications.removeAll {
            it.id == notificationId
        }

        saveNotifications(context, notifications)
    }

    fun deleteAllNotifications(context: Context) {
        saveNotifications(context, emptyList())
    }
}
