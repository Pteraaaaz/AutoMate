package com.example.automate.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R

class ChatAdapter(
    private val messages: List<ChatMessage>,
    private val onEstimateAnswer: (ChatMessage.Estimate, Boolean) -> Unit,
    // Hanya Customer yang boleh menyetujui / menunda estimasi
    private val canAnswerEstimate: Boolean = true
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    class MessageViewHolder(view: View) : RecyclerView.ViewHolder(view)

    override fun getItemViewType(position: Int): Int = when (messages[position]) {
        is ChatMessage.Info -> R.layout.item_chat_info
        is ChatMessage.Incoming -> R.layout.item_chat_incoming
        is ChatMessage.Outgoing -> R.layout.item_chat_outgoing
        is ChatMessage.Findings -> R.layout.item_chat_findings
        is ChatMessage.Estimate -> R.layout.item_chat_estimate
    }

    // viewType sama dengan id layout-nya
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        return MessageViewHolder(view)
    }

    override fun getItemCount(): Int = messages.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val view = holder.itemView

        when (val message = messages[position]) {
            is ChatMessage.Info -> view.text(R.id.txtChatInfo, message.text)

            is ChatMessage.Incoming -> {
                view.findViewById<ImageView>(R.id.imgSenderAvatar)
                    .setImageResource(message.avatarRes)
                view.text(R.id.txtChatMeta, "${message.sender} • ${message.time}")
                view.text(R.id.txtChatText, message.text)
            }

            is ChatMessage.Outgoing -> {
                view.text(R.id.txtChatMeta, "Anda • ${message.time}")
                view.text(R.id.txtChatText, message.text)
                view.text(R.id.txtChatStatusLine, message.status)
            }

            is ChatMessage.Findings -> {
                view.findViewById<ImageView>(R.id.imgFindings).setImageResource(message.imageRes)
                view.text(R.id.txtFindingsTitle, message.title)
                view.text(R.id.txtFindingsNote, message.note)
                view.text(R.id.txtFindingsCount, "2 Foto")
            }

            is ChatMessage.Estimate -> bindEstimate(view, message)
        }
    }

    private fun bindEstimate(view: View, estimate: ChatMessage.Estimate) {
        view.text(R.id.txtEstimateTitle, estimate.title)
        view.text(R.id.txtEstimateDescription, estimate.description)
        view.text(R.id.txtEstimatePrice, estimate.price)
        view.text(R.id.txtEstimateNote, estimate.note)
        view.text(
            R.id.txtEstimateStatus,
            when (estimate.status) {
                EstimateStatus.WAITING -> "Menunggu Konfirmasi"
                EstimateStatus.APPROVED -> "Disetujui"
                EstimateStatus.REJECTED -> "Ditunda"
            }
        )

        view.findViewById<View>(R.id.estimateActions).visibility =
            if (estimate.status == EstimateStatus.WAITING && canAnswerEstimate) View.VISIBLE else View.GONE

        view.findViewById<View>(R.id.btnReject).setOnClickListener {
            onEstimateAnswer(estimate, false)
        }
        view.findViewById<View>(R.id.btnApprove).setOnClickListener {
            onEstimateAnswer(estimate, true)
        }
    }

    private fun View.text(id: Int, value: String) {
        findViewById<TextView>(id).text = value
    }
}
