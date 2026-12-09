
package com.example.automate.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R
import com.example.automate.ScheduleActivity
import com.example.automate.ScheduleAdapter
import com.example.automate.ScheduleRepository
import com.example.automate.Service
import com.example.automate.ServiceAdapter
import com.example.automate.WorkshopActivity
import com.example.automate.PromotionAdapter
import java.time.LocalDateTime

class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        setupUpcomingSchedule(view)
        setupServices(view)
        setupPromotions(view)
    }

    // =====================================
    // UPCOMING SCHEDULE
    // =====================================

    private fun setupUpcomingSchedule(view: View) {

        val upcomingSchedules = ScheduleRepository.schedules
            .filter {
                it.dateTime.isAfter(LocalDateTime.now())
            }
            .sortedBy {
                it.dateTime
            }

        val nearestSchedule = upcomingSchedules.firstOrNull()

        val recyclerView = view.findViewById<RecyclerView>(
            R.id.rvUpcomingSchedule
        )

        recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerView.adapter = ScheduleAdapter(
            nearestSchedule?.let {
                listOf(it)
            } ?: emptyList()
        )

        val detailsButton = view.findViewById<TextView>(
            R.id.btnScheduleDetails
        )

        detailsButton.setOnClickListener {

            val intent = Intent(
                requireContext(),
                ScheduleActivity::class.java
            )

            startActivity(intent)
        }
    }

    // =====================================
    // AUTOMOTIVE SERVICES
    // =====================================

    private fun setupServices(view: View) {

        val services = listOf(

            Service(
                1,
                "Servis Rutin",
                R.drawable.ic_service_rutin
            ),

            Service(
                2,
                "Oli & Filter",
                R.drawable.ic_oil
            ),

            Service(
                3,
                "Rem & Ban",
                R.drawable.ic_brakes
            ),

            Service(
                4,
                "AC & Listrik",
                R.drawable.ic_ac
            ),

            Service(
                5,
                "Body & Cat",
                R.drawable.ic_body
            ),

            Service(
                6,
                "Tune Up",
                R.drawable.ic_tuneup
            ),

            Service(
                7,
                "Derek 24/7",
                R.drawable.ic_towing,
                isEmergency = true
            ),

            Service(
                8,
                "Tanya Montir",
                R.drawable.ic_mechanic
            )

        )

        val recyclerView = view.findViewById<RecyclerView>(
            R.id.rvServices
        )

        recyclerView.layoutManager = GridLayoutManager(
            requireContext(),
            4
        )

        recyclerView.adapter = ServiceAdapter(services) { service ->

            when (service.id) {

                1, 2, 3, 4, 5, 6, 7, 8 -> {

                    val intent = Intent(
                        requireContext(),
                        WorkshopActivity::class.java
                    )

                    startActivity(intent)
                }
            }
        }
    }

    // =====================================
    // PROMOTIONS
    // =====================================

    private fun setupPromotions(view: View) {

        val promotions = listOf(
            R.drawable.promo_1,
            R.drawable.promo_2,
            R.drawable.promo_3
        )

        val recyclerView = view.findViewById<RecyclerView>(
            R.id.rvPromotions
        )

        recyclerView.layoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )

        recyclerView.adapter = PromotionAdapter(promotions)
    }
}
