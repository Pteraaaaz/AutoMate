package com.example.automate.fragments

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.AmSheets
import com.example.automate.ChatActivity
import com.example.automate.R
import com.example.automate.ReservationAdapter
import com.example.automate.ReservationRepository
import com.example.automate.ReservationTab

class ReservasiFragment : Fragment(R.layout.fragment_reservasi) {

    private var selectedTab = ReservationTab.IN_PROGRESS

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        savedInstanceState?.getString(KEY_TAB)?.let {
            selectedTab = ReservationTab.valueOf(it)
        }

        view.findViewById<TextView>(R.id.txtHeaderTitle).text = "Reservasi"
        view.findViewById<View>(R.id.btnHeaderSearch).visibility = View.GONE
        view.findViewById<View>(R.id.btnHeaderFilter).visibility = View.GONE
        view.findViewById<View>(R.id.btnHeaderBell).setOnClickListener {
            AmSheets.notifications(requireContext())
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
                count.text = ReservationRepository.byTab(tab).size.toString()
                count.backgroundTintList =
                    colorList(if (active) R.color.am_orange else R.color.am_blue_track)
            }

            val items = ReservationRepository.byTab(selectedTab)
            adapter.submit(items)
            empty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }

        tabs.forEach { (tab, tabView) ->
            tabView.setOnClickListener {
                selectedTab = tab
                render()
            }
        }

        view.findViewById<View>(R.id.btnCallTowing).setOnClickListener {
            AmSheets.towing(requireContext())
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
    }
}
