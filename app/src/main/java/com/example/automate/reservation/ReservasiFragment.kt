package com.example.automate.reservation

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.ui.AmSheets
import com.example.automate.R
import com.example.automate.chat.ChatActivity
import com.example.automate.notification.NotificationActivity
import com.example.automate.profile.ProfileActivity
import com.example.automate.profile.ProfileStorage
import com.google.android.material.imageview.ShapeableImageView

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
            onCostClick = { AmSheets.cost(requireContext(), it) },
            onChatClick = { reservation ->
                val id = reservation.conversationId
                if (id != null) {
                    startActivity(ChatActivity.newIntent(requireContext(), id))
                } else {
                    showMessage("Belum ada percakapan untuk reservasi ini")
                }
            },
            onTrackClick = { AmSheets.tracking(requireContext(), it) },
            onCallClick = {
                AmSheets.call(requireContext(), "Montir", it.workshopName)
            },
            isMitra = mitraPartnerId != null,
            onMitraAction = { reservation ->

                val nextStatus = when (reservation.status) {
                    ReservationStatus.CONFIRMED ->
                        ReservationStatus.IN_PROGRESS

                    ReservationStatus.IN_PROGRESS ->
                        ReservationStatus.COMPLETED

                    else -> null
                }

                if (nextStatus != null) {
                    val updated = ReservationRepository.updateStatus(
                        reservation.id,
                        nextStatus
                    )

                    if (updated) {
                        showMessage(
                            if (nextStatus == ReservationStatus.IN_PROGRESS) {
                                "Pengerjaan dimulai"
                            } else {
                                "Reservasi selesai"
                            }
                        )
                        refreshReservations?.invoke()
                    }
                }
            },
            onDetailClick = { reservation ->
                AmSheets.reservationDetail(requireContext(), reservation)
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