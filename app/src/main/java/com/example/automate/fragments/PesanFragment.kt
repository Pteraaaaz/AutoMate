package com.example.automate.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.AmSheet
import com.example.automate.AmSheets
import com.example.automate.ChatActivity
import com.example.automate.ChatRepository
import com.example.automate.ConversationAdapter
import com.example.automate.ConversationFilter
import com.example.automate.MainActivity
import com.example.automate.NotificationActivity
import com.example.automate.ProfileActivity
import com.example.automate.ProfileStorage
import com.example.automate.R
import com.google.android.material.imageview.ShapeableImageView

class PesanFragment : Fragment(R.layout.fragment_pesan) {

    private var selectedFilter = ConversationFilter.ALL
    private var query = ""
    private lateinit var adapter: ConversationAdapter

    private val chips = mapOf(
        ConversationFilter.ALL to (R.id.chipAll to "Semua"),
        ConversationFilter.ACTIVE_SERVICE to (R.id.chipActive to "Servis Aktif"),
        ConversationFilter.PARTNER to (R.id.chipPartner to "Bengkel Rekanan"),
        ConversationFilter.UNREAD to (R.id.chipUnread to "Belum Dibaca"),
        ConversationFilter.SUPPORT to (R.id.chipSupport to "Customer Care")
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.txtHeaderTitle).text = "Pesan & Diskusi"

        val search = view.findViewById<EditText>(R.id.edtSearch)

        view.findViewById<View>(R.id.btnHeaderBell).setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }
        val profileImage =
            view.findViewById<ShapeableImageView>(R.id.btnHeaderProfile)

        ProfileStorage.getProfileImage(requireContext())?.let {
            profileImage.setImageURI(it)
        }

        profileImage.setOnClickListener {
            startActivity(Intent(requireContext(), ProfileActivity::class.java))
        }

        view.findViewById<View>(R.id.btnVoice).setOnClickListener {
            showMessage("Pencarian suara belum tersedia")
        }

        adapter = ConversationAdapter { openChat(it.id) }

        val recyclerView = view.findViewById<RecyclerView>(R.id.rvConversations)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        view.findViewById<EditText>(R.id.edtSearch).doAfterTextChanged {
            query = it?.toString().orEmpty()
            render()
        }

        chips.forEach { (filter, chip) ->
            view.findViewById<View>(chip.first).setOnClickListener {
                selectedFilter = filter
                render()
            }
        }

        view.findViewById<View>(R.id.liveCard).setOnClickListener {
            openChat(ChatRepository.LIVE_CONVERSATION_ID)
        }

        view.findViewById<TextView>(R.id.btnMarkAllRead).setOnClickListener {
            ChatRepository.markAllRead()
            render()
        }

        view.findViewById<View>(R.id.btnAskMechanic).setOnClickListener {
            openChat(ChatRepository.LIVE_CONVERSATION_ID)
        }
    }

    // Dipanggil lagi setelah kembali dari halaman chat
    override fun onResume() {
        super.onResume()
        render()

        view?.findViewById<ShapeableImageView>(R.id.btnHeaderProfile)?.let {
            val savedImage = ProfileStorage.getProfileImage(requireContext())

            if (savedImage != null) {
                it.setImageURI(savedImage)
            } else {
                it.setImageResource(R.drawable.am_profile)
            }
        }
    }

    private fun openChat(conversationId: Int) {
        startActivity(ChatActivity.newIntent(requireContext(), conversationId))
    }

    private fun showFilterSheet() {
        val sheet = AmSheet(
            requireContext(), R.drawable.am_ic_header_filter,
            "Filter Pesan", "Pilih percakapan yang ditampilkan"
        )
        chips.forEach { (filter, chip) ->
            sheet.row(
                chip.second,
                value = if (filter == selectedFilter) "Γ£ô" else null
            ) {
                selectedFilter = filter
                render()
            }
        }
        sheet.show()
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun render() {
        val view = view ?: return

        chips.forEach { (filter, chip) ->
            val chipView = view.findViewById<View>(chip.first)
            val active = filter == selectedFilter
            chipView.backgroundTintList = ContextCompat.getColorStateList(
                requireContext(),
                if (active) R.color.am_black else R.color.white
            )

            val label = chipView.findViewById<TextView>(R.id.txtChipLabel)
            label.text = chip.second
            label.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (active) R.color.white else R.color.am_text
                )
            )

            // Sesuai desain: hanya tiga filter yang punya angka
            val count = chipView.findViewById<TextView>(R.id.txtChipCount)
            count.text = ChatRepository.count(filter).toString()
            count.visibility = if (filter in FILTERS_WITH_COUNT) View.VISIBLE else View.GONE

            chipView.findViewById<View>(R.id.dotChip).visibility =
                if (filter == ConversationFilter.ACTIVE_SERVICE) View.VISIBLE else View.GONE
        }

        (activity as? MainActivity)?.updateMessageBadge()

        val live = ChatRepository.liveConversation()
        val showLive = live != null &&
            ChatRepository.matches(live, selectedFilter) &&
            ChatRepository.matchesQuery(live, query)

        view.findViewById<View>(R.id.liveSection).visibility =
            if (showLive) View.VISIBLE else View.GONE

        if (live != null) {
            view.findViewById<TextView>(R.id.txtLiveTime).text = live.time
            view.findViewById<TextView>(R.id.txtLivePreview).text = live.preview
            view.findViewById<TextView>(R.id.txtLiveEstimate).text =
                if (ChatRepository.hasPendingEstimate(live.id)) {
                    "1 Estimasi Menunggu Persetujuan"
                } else {
                    "Tidak ada estimasi yang menunggu"
                }

            val unread = view.findViewById<TextView>(R.id.txtLiveUnread)
            unread.text = live.unread.toString()
            unread.visibility = if (live.unread > 0) View.VISIBLE else View.GONE
        }

        val items = ChatRepository.list(selectedFilter, query)
        adapter.submit(items)

        view.findViewById<View>(R.id.txtConversationEmpty).visibility =
            if (items.isEmpty() && !showLive) View.VISIBLE else View.GONE
    }

    companion object {
        private val FILTERS_WITH_COUNT = setOf(
            ConversationFilter.ALL,
            ConversationFilter.ACTIVE_SERVICE,
            ConversationFilter.UNREAD
        )
    }
}
