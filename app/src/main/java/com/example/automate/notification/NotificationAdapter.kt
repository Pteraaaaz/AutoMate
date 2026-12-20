package com.example.automate.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.notification.Notification
import com.example.automate.R

class NotificationAdapter(
    private val onClick: (Notification) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    private val notifications = mutableListOf<Notification>()

    class NotificationViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val imgIcon: ImageView =
            view.findViewById(R.id.imgNotificationIcon)

        val txtTitle: TextView =
            view.findViewById(R.id.txtNotificationTitle)

        val txtMessage: TextView =
            view.findViewById(R.id.txtNotificationMessage)

        val txtDate: TextView =
            view.findViewById(R.id.txtNotificationDate)

        val unreadIndicator: View =
            view.findViewById(R.id.viewUnreadIndicator)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)

        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: NotificationViewHolder,
        position: Int
    ) {
        val notification = notifications[position]

        holder.txtTitle.text = notification.title
        holder.txtMessage.text = notification.message
        holder.txtDate.text = notification.date

        // Menentukan ikon berdasarkan kategori
        val icon = when (notification.category.lowercase()) {
            "servis", "pengingat servis" ->
                R.drawable.ic_notification

            "booking" ->
                R.drawable.ic_notification

            "promo" ->
                R.drawable.ic_notification

            else ->
                R.drawable.ic_notification
        }

        holder.imgIcon.setImageResource(icon)

        // Indikator notifikasi belum dibaca
        holder.unreadIndicator.visibility =
            if (notification.isRead) View.GONE else View.VISIBLE

        // Mengatur tampilan berdasarkan status notifikasi
        holder.itemView.alpha =
            if (notification.isRead) 0.75f else 1f

        holder.itemView.setOnClickListener {
            onClick(notification)
        }
    }

    override fun getItemCount(): Int = notifications.size

    fun submitList(newNotifications: List<Notification>) {
        notifications.clear()
        notifications.addAll(newNotifications)
        notifyDataSetChanged()
    }
}
