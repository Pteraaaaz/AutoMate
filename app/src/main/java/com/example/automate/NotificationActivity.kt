package com.example.automate

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.adapters.NotificationAdapter
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup

class NotificationActivity : AppCompatActivity() {

    private lateinit var rvNotifications: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var notificationAdapter: NotificationAdapter
    private lateinit var btnMarkAllRead: TextView

    private var selectedFilter = "all"

    private lateinit var btnFilterAll: MaterialButton
    private lateinit var btnFilterUnread: MaterialButton
    private lateinit var btnFilterRead: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        rvNotifications = findViewById(R.id.rvNotifications)
        emptyState = findViewById(R.id.emptyState)
        btnFilterAll = findViewById(R.id.btnFilterAll)
        btnFilterUnread = findViewById(R.id.btnFilterUnread)
        btnFilterRead = findViewById(R.id.btnFilterRead)
        btnMarkAllRead = findViewById(R.id.btnMarkAllRead)

        notificationAdapter = NotificationAdapter { notification ->
            NotificationStorage.markAsRead(
                this,
                notification.id
            )

            refreshNotifications()
        }

        rvNotifications.layoutManager = LinearLayoutManager(this)
        rvNotifications.adapter = notificationAdapter

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        setupFilters()

        btnMarkAllRead.setOnClickListener {
            NotificationStorage.markAllAsRead(this)
            refreshNotifications()
        }

        insertDummyNotifications()
        refreshNotifications()
    }

    private fun setupFilters() {

        fun selectFilter(filter: String) {
            selectedFilter = filter

            btnFilterAll.isChecked = filter == "all"
            btnFilterUnread.isChecked = filter == "unread"
            btnFilterRead.isChecked = filter == "read"

            refreshNotifications()
        }

        btnFilterAll.setOnClickListener {
            selectFilter("all")
        }

        btnFilterUnread.setOnClickListener {
            selectFilter("unread")
        }

        btnFilterRead.setOnClickListener {
            selectFilter("read")
        }

        selectFilter("all")
    }

    private fun refreshNotifications() {
        val allNotifications =
            NotificationStorage.getNotifications(this)

        val filteredNotifications = when (selectedFilter) {
            "unread" -> allNotifications.filter {
                !it.isRead
            }

            "read" -> allNotifications.filter {
                it.isRead
            }

            else -> allNotifications
        }

        notificationAdapter.submitList(filteredNotifications)

        // Empty State
        emptyState.visibility =
            if (filteredNotifications.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }

        rvNotifications.visibility =
            if (filteredNotifications.isEmpty()) {
                View.GONE
            } else {
                View.VISIBLE
            }

        // Tombol tandai semua dibaca
        btnMarkAllRead.visibility =
            if (allNotifications.any { !it.isRead }) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    override fun onResume() {
        super.onResume()

        if (::notificationAdapter.isInitialized) {
            refreshNotifications()
        }
    }

    private fun insertDummyNotifications() {
        if (NotificationStorage.getNotifications(this).isNotEmpty()) {
            return
        }

        val dummyNotifications = listOf(
            Notification(
                id = "",
                title = "Pengingat Servis",
                message = "Jadwal servis Honda HR-V kamu sudah dekat.",
                category = "servis",
                date = "09.30",
                isRead = false
            ),
            Notification(
                id = "",
                title = "Booking Servis",
                message = "Pemesanan servis berhasil dikonfirmasi.",
                category = "booking",
                date = "08.15",
                isRead = false
            ),
            Notification(
                id = "",
                title = "Servis Selesai",
                message = "Kendaraan kamu telah selesai diservis.",
                category = "servis",
                date = "Kemarin, 15.00",
                isRead = true
            ),
            Notification(
                id = "",
                title = "Promo Spesial",
                message = "Nikmati penawaran spesial dari AutoMate.",
                category = "promo",
                date = "Kemarin, 10.00",
                isRead = true
            )
        )

        dummyNotifications.reversed().forEach {
            NotificationStorage.addNotification(this, it)
        }
    }
}
