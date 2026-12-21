package com.example.automate.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R

class ConversationAdapter(
    private val onClick: (Conversation) -> Unit
) : RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder>() {

    private var conversations: List<Conversation> = emptyList()

    fun submit(items: List<Conversation>) {
        conversations = items
        notifyDataSetChanged()
    }

    class ConversationViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val avatar: ImageView = view.findViewById(R.id.imgAvatar)
        val avatarStatus: ImageView = view.findViewById(R.id.imgAvatarStatus)
        val name: TextView = view.findViewById(R.id.txtConversationName)
        val time: TextView = view.findViewById(R.id.txtConversationTime)
        val badge: TextView = view.findViewById(R.id.txtConversationBadge)
        val subtitle: TextView = view.findViewById(R.id.txtConversationSubtitle)
        val preview: TextView = view.findViewById(R.id.txtConversationPreview)
        val tag: TextView = view.findViewById(R.id.txtConversationTag)
        val detail: TextView = view.findViewById(R.id.txtConversationDetail)
        val unread: TextView = view.findViewById(R.id.txtUnread)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_conversation, parent, false)
        return ConversationViewHolder(view)
    }

    override fun getItemCount(): Int = conversations.size

    override fun onBindViewHolder(holder: ConversationViewHolder, position: Int) {
        val item = conversations[position]
        val style = item.style
        val context = holder.itemView.context
        val unread = item.unread > 0

        holder.avatar.setImageResource(item.avatarRes)
        holder.avatarStatus.setImageResource(style.statusIcon)
        holder.avatarStatus.backgroundTintList =
            ContextCompat.getColorStateList(context, style.statusColor)

        holder.name.text = item.name
        holder.subtitle.text = item.subtitle
        holder.subtitle.setTextColor(ContextCompat.getColor(context, style.subtitleColor))
        holder.subtitle.setCompoundDrawablesRelativeWithIntrinsicBounds(style.subtitleIcon, 0, 0, 0)
        holder.preview.text = item.preview

        // Waktu berwarna oranye jika ada pesan baru, selain itu ada tanda sudah dibaca
        holder.time.text = item.time
        holder.time.setTextColor(
            ContextCompat.getColor(
                context,
                if (unread) R.color.am_orange_dark else R.color.am_muted
            )
        )
        holder.time.setCompoundDrawablesRelativeWithIntrinsicBounds(
            if (unread) 0 else R.drawable.am_ic_read_small, 0, 0, 0
        )

        holder.badge.text = item.badge
        holder.badge.visibility = if (item.badge == null) View.GONE else View.VISIBLE
        holder.badge.backgroundTintList = ContextCompat.getColorStateList(
            context,
            if (item.isSupport) R.color.am_peach else R.color.am_blue_soft
        )

        holder.tag.text = item.tag
        holder.tag.setCompoundDrawablesRelativeWithIntrinsicBounds(style.tagIcon, 0, 0, 0)
        holder.tag.backgroundTintList = ContextCompat.getColorStateList(context, style.tagColor)
        holder.tag.setTextColor(ContextCompat.getColor(context, style.tagTextColor))
        holder.detail.text = item.detail
        holder.tag.visibility = if (item.tag.isBlank()) View.GONE else View.VISIBLE
        holder.detail.visibility = if (item.detail.isBlank()) View.GONE else View.VISIBLE
        holder.itemView.findViewById<View>(R.id.txtConversationDot).visibility =
            if (item.tag.isBlank() || item.detail.isBlank()) View.GONE else View.VISIBLE

        holder.unread.text = item.unread.toString()
        holder.unread.visibility = if (unread) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener { onClick(item) }
    }
}
