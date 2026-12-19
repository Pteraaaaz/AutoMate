package com.example.automate.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.ChatActivity
import com.example.automate.ChatRepository
import com.example.automate.NotificationActivity
import com.example.automate.ProfileActivity
import com.example.automate.ProfileStorage
import com.example.automate.R
import com.example.automate.Towing
import com.example.automate.TowingDetailActivity
import com.example.automate.adapters.TowingAdapter
import com.google.android.material.imageview.ShapeableImageView

class TowingFragment : Fragment(R.layout.fragment_towing) {

    private lateinit var towingAdapter: TowingAdapter

    private lateinit var towingList: List<Towing>

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val profileImage = view.findViewById<ImageView>(R.id.btnProfileTowing)

        val savedImage = ProfileStorage.getProfileImage(requireContext())

        if (savedImage != null) {
            profileImage.setImageURI(savedImage)
        } else {
            profileImage.setImageResource(R.drawable.am_profile)
        }

        profileImage.setOnClickListener {
            startActivity(Intent(requireContext(), ProfileActivity::class.java))
        }

        setupRecyclerView(view)
        loadDummyTowing()
        setupSearch(view)

        view.findViewById<View>(R.id.btnNotificationTowing)
            .setOnClickListener {
                startActivity(
                    Intent(requireContext(), NotificationActivity::class.java)
                )
            }

        view.findViewById<View>(R.id.btnProfileTowing)
            .setOnClickListener {
                startActivity(
                    Intent(requireContext(), ProfileActivity::class.java)
                )
            }
    }


    private fun setupRecyclerView(view: View) {
        val rvTowing = view.findViewById<RecyclerView>(R.id.rvTowing)

        towingAdapter = TowingAdapter(
            onCall = { towing ->
                val conversationId =
                    ChatRepository.createTowingConversation(towing)

                val intent = ChatActivity.newIntent(
                    requireContext(),
                    conversationId
                ).apply {
                    putExtra("show_towing_form", true)
                }

                startActivity(intent)
            },

            onDetail = { towing ->
                val intent = Intent(
                    requireContext(),
                    TowingDetailActivity::class.java
                ).apply {
                    putExtra("towing_id", towing.id)
                    putExtra("towing_name", towing.name)
                    putExtra("towing_image", towing.imageRes)
                    putExtra("towing_rating", towing.rating.toFloat())
                    putExtra("towing_review_count", towing.reviewCount)
                    putExtra("towing_distance", towing.distance)
                    putExtra("towing_price", towing.startingPrice)
                    putExtra("towing_available", towing.isAvailable)
                    putExtra("towing_24_hours", towing.isOpen24Hours)
                    putExtra("towing_eta", towing.estimatedArrival)
                    putStringArrayListExtra(
                        "towing_services",
                        ArrayList(towing.services)
                    )
                }

                startActivity(intent)
            }
        )

        rvTowing.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = towingAdapter
            isNestedScrollingEnabled = false
            setHasFixedSize(true)
        }
    }


    private fun loadDummyTowing() {
        towingList = listOf(
            Towing(
                id = 1,
                name = "Auto Rescue Express",
                imageRes = R.drawable.ic_towing,
                rating = 4.9,
                reviewCount = 128,
                distance = "1.2 km",
                startingPrice = "Rp150.000",
                isAvailable = true,
                isOpen24Hours = true,
                estimatedArrival = "10-15 menit",
                services = listOf("Derek Mobil", "Bantuan Darurat")
            ),
            Towing(
                id = 2,
                name = "Bengkel Towing Sejahtera",
                imageRes = R.drawable.ic_towing,
                rating = 4.7,
                reviewCount = 86,
                distance = "2.5 km",
                startingPrice = "Rp175.000",
                isAvailable = true,
                isOpen24Hours = true,
                estimatedArrival = "15-20 menit",
                services = listOf("Derek Mobil", "Derek Motor")
            ),
            Towing(
                id = 3,
                name = "Mitra Derek Indonesia",
                imageRes = R.drawable.ic_towing,
                rating = 4.6,
                reviewCount = 54,
                distance = "3.8 km",
                startingPrice = "Rp200.000",
                isAvailable = false,
                isOpen24Hours = true,
                estimatedArrival = "20-30 menit",
                services = listOf("Derek Mobil")
            )
        )

        towingAdapter.submitList(towingList)
    }

    private fun setupSearch(view: View) {
        val search = view.findViewById<EditText>(
            R.id.edtSearchTowing
        )

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                val keyword = s.toString().trim()

                val filteredList = towingList.filter {
                    it.name.contains(keyword, ignoreCase = true)
                }

                towingAdapter.submitList(filteredList)
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()

        view?.findViewById<ImageView>(R.id.btnProfileTowing)?.let {
            val savedImage = ProfileStorage.getProfileImage(requireContext())

            if (savedImage != null) {
                it.setImageURI(savedImage)
            } else {
                it.setImageResource(R.drawable.am_profile)
            }
        }
    }
}
