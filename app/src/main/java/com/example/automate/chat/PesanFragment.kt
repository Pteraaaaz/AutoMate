package com.example.automate.chat

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.ui.AmSheet
import com.example.automate.R
import com.example.automate.home.MainActivity
import com.example.automate.notification.NotificationActivity
import com.example.automate.profile.ProfileActivity
import com.example.automate.profile.ProfileStorage
import com.google.android.material.imageview.ShapeableImageView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PesanFragment : Fragment(R.layout.fragment_pesan) {

    private var selectedFilter = ConversationFilter.ALL
    private var query = ""
    private lateinit var adapter: ConversationAdapter

    private val mitraPartnerId: String?
        get() = arguments?.getString(ARG_PARTNER_ID)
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

        view.findViewById<View>(R.id.liveCard).setOnClickListener { openLive() }

        view.findViewById<TextView>(R.id.btnMarkAllRead).setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                ChatRepository.markAllRead()
                render()
            }
        }

        view.findViewById<View>(R.id.btnAskMechanic).setOnClickListener { openLive() }

        // Tarik ke bawah untuk memuat ulang
        view.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh).apply {
            setColorSchemeResources(R.color.am_orange)
            setOnRefreshListener {
                viewLifecycleOwner.lifecycleScope.launch {
                    ChatRepository.refreshConversations()
                    render()
                    isRefreshing = false
                }
            }
        }

        // Ambil data terbaru dari server selama halaman terlihat (Customer dan Mitra)
        run {
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    while (true) {
                        ChatRepository.refreshConversations()
                        render()
                        delay(POLL_INTERVAL_MS)
                    }
                }
            }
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

    private fun openLive() {
        val partnerId = mitraPartnerId

        val live = if (mitraPartnerId != null) {
            ChatRepository.liveConversationForPartner(mitraPartnerId!!)
        } else {
            ChatRepository.liveConversation()
        }

        if (live == null) {
            showMessage("Belum ada servis yang sedang berjalan")
        } else {
            openChat(live.id)
        }
    }

    private fun openChat(conversationId: Int) {
        startActivity(ChatActivity.newIntent(requireContext(), conversationId))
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

            val countValue = if (mitraPartnerId != null) {
                ChatRepository.countForPartner(mitraPartnerId!!, filter)
            } else {
                ChatRepository.count(filter)
            }

            count.text = countValue.toString()
            count.visibility = if (filter in FILTERS_WITH_COUNT) View.VISIBLE else View.GONE

            chipView.findViewById<View>(R.id.dotChip).visibility =
                if (filter == ConversationFilter.ACTIVE_SERVICE) View.VISIBLE else View.GONE
        }

        (activity as? MainActivity)?.updateMessageBadge()

        val live = mitraPartnerId?.let {
            ChatRepository.liveConversationForPartner(it)
        } ?: if (arguments?.containsKey(ARG_PARTNER_ID) == false) {
            ChatRepository.liveConversation()
        } else {
            null
        }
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


        val items = if (mitraPartnerId != null) {
            ChatRepository.listForPartner(
                mitraPartnerId!!,
                selectedFilter,
                query
            )
        } else {
            ChatRepository.list(selectedFilter, query)
        }

        adapter.submit(items)
        android.util.Log.d(
            "PesanFragment",
            "Items displayed: ${items.size}"
        )

        android.util.Log.d(
            "PesanFragment",
            "Selected filter: $selectedFilter"
        )

        view.findViewById<View>(R.id.txtConversationEmpty).visibility =
            if (items.isEmpty() && !showLive) View.VISIBLE else View.GONE
    }

    companion object {
        private const val POLL_INTERVAL_MS = 8000L
        private val FILTERS_WITH_COUNT = setOf(
            ConversationFilter.ALL,
            ConversationFilter.ACTIVE_SERVICE,
            ConversationFilter.UNREAD
        )

        private const val ARG_PARTNER_ID = "partner_id"

        fun newMitraInstance(partnerId: String): PesanFragment {
            return PesanFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARTNER_ID, partnerId)
                }
            }
        }
    }
}