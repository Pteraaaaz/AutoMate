package com.example.automate.reservation

import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RatingBar
import androidx.appcompat.app.AlertDialog
import com.example.automate.data.repository.ReviewRepository
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.ui.AmSheets
import com.example.automate.R
import com.example.automate.chat.ChatActivity
import com.example.automate.chat.ChatLauncher
import com.example.automate.chat.ChatRepository
import com.example.automate.ui.AmSheet
import com.example.automate.notification.NotificationActivity
import com.example.automate.profile.ProfileActivity
import com.example.automate.profile.ProfileStorage
import com.google.android.material.imageview.ShapeableImageView
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ReservasiFragment : Fragment(R.layout.fragment_reservasi) {

    private var selectedTab = ReservationTab.IN_PROGRESS

    private var refreshReservations: (() -> Unit)? = null


    private val mitraPartnerId: String?
        get() = arguments?.getString(ARG_PARTNER_ID)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        savedInstanceState?.getString(KEY_TAB)?.let {
            selectedTab = ReservationTab.valueOf(it)
        }

        if (savedInstanceState == null) {
            arguments?.getString(ARG_TAB)?.let {
                selectedTab = ReservationTab.valueOf(it)
            }
        }

        view.findViewById<View>(R.id.btnHeaderBell).setOnClickListener {
            startActivity(
                Intent(requireContext(), NotificationActivity::class.java)
            )
        }

        val profileImage = view.findViewById<ShapeableImageView>(R.id.btnHeaderProfile)

        // Tampilkan foto profil yang tersimpan
        ProfileStorage.getProfileImage(requireContext())?.let {
            profileImage.setImageURI(it)
        }

        // Buka halaman Account ketika foto profil diklik
        profileImage.setOnClickListener {
            startActivity(Intent(requireContext(), ProfileActivity::class.java))
        }

        val adapter = ReservationAdapter(
            onCostClick = { reservation ->
                viewLifecycleOwner.lifecycleScope.launch {
                    // Estimasi tambahan yang disetujui di chat ikut dihitung
                    reservation.conversationId?.let { ChatRepository.loadMessages(it) }
                    if (mitraPartnerId == null) {
                        AmSheets.cost(requireContext(), reservation) { confirmCancel(reservation) }
                    } else {
                        // Mitra tidak boleh membatalkan reservasi milik Customer
                        AmSheets.cost(requireContext(), reservation)
                    }
                }
            },
            onChatClick = { reservation ->
                val id = reservation.conversationId
                if (id != null) {
                    startActivity(ChatActivity.newIntent(requireContext(), id))
                } else {
                    ChatLauncher.open(
                        requireContext(),
                        viewLifecycleOwner.lifecycleScope,
                        reservation.workshopName
                    )
                }
            },
            onTrackClick = { AmSheets.tracking(requireContext(), it) },
            onCallClick = {
                AmSheets.call(requireContext(), "Montir", it.workshopName)
            },
            isMitra = mitraPartnerId != null,
            onMitraAction = { reservation ->
                val nextStatus = when (reservation.status) {
                    ReservationStatus.PENDING -> ReservationStatus.CONFIRMED
                    ReservationStatus.CONFIRMED -> ReservationStatus.IN_PROGRESS
                    ReservationStatus.IN_PROGRESS -> ReservationStatus.COMPLETED
                    else -> null
                }
                if (nextStatus != null) changeStatus(reservation, nextStatus)
            },
            onDetailClick = { reservation ->
                AmSheets.reservationDetail(
                    requireContext(),
                    reservation,
                    onReject = { changeStatus(reservation, ReservationStatus.REJECTED) },
                    onChat = { openCustomerChat(reservation) }
                )
            },
            onReviewClick = { reservation ->
                showReviewDialog(reservation)
            },
            onCustomerDetailClick = { reservation ->
                AmSheets.customerReservationDetail(
                    context = requireContext(),
                    reservation = reservation,
                    onCancel = {
                        confirmCancel(reservation)
                    },
                    onChat = {
                        val id = reservation.conversationId

                        if (id != null) {
                            startActivity(ChatActivity.newIntent(requireContext(), id))
                        } else {
                            ChatLauncher.open(
                                requireContext(),
                                viewLifecycleOwner.lifecycleScope,
                                reservation.workshopName
                            )
                        }
                    }
                )
            }
        )

        val recyclerView = view.findViewById<RecyclerView>(R.id.rvReservations)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        val tabs = mapOf(
            ReservationTab.UPCOMING to view.findViewById<View>(R.id.tabUpcoming),
            ReservationTab.IN_PROGRESS to view.findViewById<View>(R.id.tabInProgress),
            ReservationTab.COMPLETED to view.findViewById<View>(R.id.tabCompleted)
        )
        val labels = mapOf(
            ReservationTab.UPCOMING to "Mendatang",
            ReservationTab.IN_PROGRESS to "Dalam Proses",
            ReservationTab.COMPLETED to "Selesai"
        )
        val empty = view.findViewById<TextView>(R.id.txtReservationEmpty)

        fun color(id: Int) = ContextCompat.getColor(requireContext(), id)
        fun colorList(id: Int) = ContextCompat.getColorStateList(requireContext(), id)


        fun render() {
            tabs.forEach { (tab, tabView) ->
                val active = tab == selectedTab

                tabView.backgroundTintList =
                    colorList(if (active) R.color.am_orange_dark else R.color.am_blue_soft)

                val dotId = when (tab) {
                    ReservationTab.UPCOMING -> R.id.dotTabUpcoming
                    ReservationTab.IN_PROGRESS -> R.id.dotTabInProgress
                    ReservationTab.COMPLETED -> R.id.dotTabCompleted
                }

                val labelId = when (tab) {
                    ReservationTab.UPCOMING -> R.id.txtTabLabelUpcoming
                    ReservationTab.IN_PROGRESS -> R.id.txtTabLabelInProgress
                    ReservationTab.COMPLETED -> R.id.txtTabLabelCompleted
                }

                val countId = when (tab) {
                    ReservationTab.UPCOMING -> R.id.txtTabCountUpcoming
                    ReservationTab.IN_PROGRESS -> R.id.txtTabCountInProgress
                    ReservationTab.COMPLETED -> R.id.txtTabCountCompleted
                }

                tabView.findViewById<View>(dotId).visibility =
                    if (active) View.VISIBLE else View.GONE

                val label = tabView.findViewById<TextView>(labelId)
                label.text = labels[tab]
                label.setTextColor(
                    color(if (active) R.color.white else R.color.am_text)
                )

                val count = tabView.findViewById<TextView>(countId)
                val countValue = if (mitraPartnerId != null) {
                    ReservationRepository.byTabForPartner(
                        mitraPartnerId!!,
                        tab
                    ).size
                } else {
                    ReservationRepository.byTab(tab).size
                }

                count.text = countValue.toString()
                count.backgroundTintList =
                    colorList(if (active) R.color.am_orange else R.color.am_blue_track)
            }

            val items = if (mitraPartnerId != null) {
                ReservationRepository.byTabForPartner(
                    mitraPartnerId!!,
                    selectedTab
                )
            } else {
                ReservationRepository.byTab(selectedTab)
            }
            adapter.submit(items)
            empty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }

        val initialTab = arguments?.getString("initial_tab")

        if (initialTab == "UPCOMING") {
            selectedTab = ReservationTab.UPCOMING
        }

        refreshReservations = {
            render()
        }

        tabs.forEach { (tab, tabView) ->
            tabView.setOnClickListener {
                selectedTab = tab
                render()
            }
        }

        render()

        // Tarik ke bawah untuk memuat ulang
        view.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh).apply {
            setColorSchemeResources(R.color.am_orange)
            setOnRefreshListener {
                viewLifecycleOwner.lifecycleScope.launch {
                    coroutineScope {
                        launch { ChatRepository.refreshConversations() }
                        launch { ReservationRepository.refresh() }
                    }
                    render()
                    isRefreshing = false
                }
            }
        }

        // Ambil data terbaru dari server selama halaman terlihat (Customer dan Mitra)
        run {
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    var cycle = 0
                    while (true) {
                        // Reservasi diambil tiap putaran; daftar chat (hanya untuk tautan
                        // ke chat) cukup tiap tiga putaran supaya server tidak terbebani
                        coroutineScope {
                            if (cycle % 3 == 0) launch { ChatRepository.refreshConversations() }
                            launch { ReservationRepository.refresh() }
                        }
                        cycle++
                        render()
                        delay(POLL_INTERVAL_MS)
                    }
                }
            }
        }
    }

    // Mitra: buka chat dengan Customer pemilik reservasi (dibuat bila belum ada)
    private fun openCustomerChat(reservation: Reservation) {
        viewLifecycleOwner.lifecycleScope.launch {
            val id = reservation.conversationId
                ?: ChatRepository.openCustomer(reservation.customerId)
            if (id != null) {
                startActivity(ChatActivity.newIntent(requireContext(), id))
            } else {
                showMessage("Chat belum bisa dibuka. Periksa koneksi ke server.")
            }
        }
    }

    // Mitra: konfirmasi / tolak / mulai / selesaikan reservasi lewat server
    private fun changeStatus(reservation: Reservation, newStatus: ReservationStatus) {
        viewLifecycleOwner.lifecycleScope.launch {
            if (ReservationRepository.mitraAction(reservation.id, newStatus)) {
                showMessage(
                    when (newStatus) {
                        ReservationStatus.CONFIRMED -> "Reservasi dikonfirmasi"
                        ReservationStatus.REJECTED -> "Reservasi ditolak"
                        ReservationStatus.IN_PROGRESS -> "Pengerjaan dimulai"
                        else -> "Reservasi selesai"
                    }
                )
                refreshReservations?.invoke()
            } else {
                showMessage("Gagal memperbarui reservasi. Periksa koneksi ke server.")
            }
        }
    }

    private fun confirmCancel(reservation: Reservation) {
        AmSheet(
            requireContext(), R.drawable.am_ic_help,
            "Batalkan reservasi?", "Reservasi yang dibatalkan tidak bisa dipulihkan"
        )
            .row(reservation.workshopName, reservation.serviceName)
            .primary("Ya, Batalkan") {
                viewLifecycleOwner.lifecycleScope.launch {
                    if (ReservationRepository.cancel(reservation.id)) {
                        showMessage("Reservasi dibatalkan")
                        refreshReservations?.invoke()
                    } else {
                        showMessage("Reservasi tidak bisa dibatalkan")
                    }
                }
            }
            .secondary("Tidak")
            .show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_TAB, selectedTab.name)
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val KEY_TAB = "selected_tab"
        private const val POLL_INTERVAL_MS = 8000L
        private const val ARG_TAB = "initial_tab"

        private const val ARG_PARTNER_ID = "partner_id"
        fun newInstance(tab: String?): ReservasiFragment {
            return ReservasiFragment().apply {
                arguments = Bundle().apply {
                    putString("initial_tab", tab)
                }
            }
        }

        fun newMitraInstance(partnerId: String): ReservasiFragment {
            return ReservasiFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARTNER_ID, partnerId)
                }
            }
        }
    }


    private fun showReviewDialog(reservation: Reservation) {
        if (reservation.status != ReservationStatus.COMPLETED) {
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            // Check whether this booking already has a review.
            val existing = ReviewRepository.getBookingReview(reservation.id)

            if (existing.isSuccess && existing.getOrDefault(false)) {
                Toast.makeText(
                    requireContext(),
                    "Anda sudah memberikan ulasan untuk reservasi ini.",
                    Toast.LENGTH_LONG
                ).show()
                return@launch
            }

            if (existing.isFailure) {
                Toast.makeText(
                    requireContext(),
                    existing.exceptionOrNull()?.message
                        ?: "Gagal memeriksa ulasan reservasi",
                    Toast.LENGTH_LONG
                ).show()
                return@launch
            }

            if (!isAdded) return@launch

            val context = requireContext()

            val container = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 16, 48, 8)
            }

            val explanation = TextView(context).apply {
                text = "Bagaimana pengalaman Anda di ${reservation.workshopName}?"
                textSize = 14f
            }

            val ratingBar = RatingBar(context).apply {
                numStars = 5
                stepSize = 1f
                rating = 5f
                setIsIndicator(false)
            }

            val commentInput = EditText(context).apply {
                hint = "Tulis ulasan Anda (opsional)"
                minLines = 3
                maxLines = 5
                gravity = android.view.Gravity.TOP
                setPadding(20, 16, 20, 16)
            }

            container.addView(explanation)

            container.addView(
                ratingBar,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = 20
                    bottomMargin = 12
                }
            )

            container.addView(
                commentInput,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            val dialog = AlertDialog.Builder(context)
                .setTitle("Beri Ulasan")
                .setView(container)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Kirim", null)
                .create()

            dialog.setOnShowListener {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener {
                        val rating = ratingBar.rating.toInt()
                        val comment = commentInput.text.toString().trim()

                        if (rating !in 1..5) {
                            Toast.makeText(
                                context,
                                "Pilih rating dari 1 sampai 5",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@setOnClickListener
                        }

                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false

                        viewLifecycleOwner.lifecycleScope.launch {
                            val result = ReviewRepository.submitReview(
                                bookingId = reservation.id,
                                rating = rating,
                                comment = comment.ifBlank { null }
                            )

                            if (result.isSuccess) {
                                Toast.makeText(
                                    context,
                                    "Ulasan berhasil dikirim!",
                                    Toast.LENGTH_LONG
                                ).show()

                                dialog.dismiss()
                            } else {
                                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                                    .isEnabled = true

                                Toast.makeText(
                                    context,
                                    result.exceptionOrNull()?.message
                                        ?: "Gagal mengirim ulasan",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
            }

            dialog.show()
        }
    }


    override fun onResume() {
        super.onResume()

        refreshReservations?.invoke()

        view?.findViewById<ShapeableImageView>(R.id.btnHeaderProfile)?.let { image ->
            val savedImage = ProfileStorage.getProfileImage(requireContext())

            if (savedImage != null) {
                image.setImageURI(savedImage)
            } else {
                image.setImageResource(R.drawable.am_profile)
            }
        }
    }
}