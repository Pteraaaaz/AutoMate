
package com.example.automate.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.booking.BookingActivity
import com.example.automate.chat.ChatActivity
import com.example.automate.chat.ChatRepository
import com.example.automate.notification.NotificationActivity
import com.example.automate.profile.ProfileActivity
import com.example.automate.profile.ProfileStorage
import com.example.automate.R
import com.example.automate.workshop.Workshop
import com.example.automate.workshop.WorkshopAdapter
import com.example.automate.workshop.WorkshopAction
import com.example.automate.workshop.WorkshopDetailActivity
import com.example.automate.workshop.WorkshopFilterAdapter

class WorkshopFragment : Fragment() {

    private lateinit var workshopAdapter: WorkshopAdapter

    private val filters = listOf(
        "Semua",
        "Terdekat",
        "Bengkel Resmi",
        "24 Jam",
        "Home Service",
        "Servis Rutin",
        "Oli & Filter",
        "Rem & Ban",
        "AC & Listrik",
        "Body & Cat",
        "Tune Up"
    )

    private val allWorkshops = mutableListOf<Workshop>()

    private var selectedFilter = "Semua"
    private var searchQuery = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_workshop,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Notification Button
        view.findViewById<View>(R.id.btnNotification)
            .setOnClickListener {
                startActivity(
                    Intent(
                        requireContext(),
                        NotificationActivity::class.java
                    )
                )
            }

        selectedFilter = arguments?.getString(ARG_SELECTED_CATEGORY) ?: "Semua"

        loadDummyWorkshops()
        setupWorkshopList(view)
        setupWorkshopFilters(view)
        setupSearchBar(view)

        applyWorkshopFilter(selectedFilter)

        setupProfileButton(view)
    }

    private fun setupWorkshopFilters(root: View) {
        val rvFilters = root.findViewById<RecyclerView>(
            R.id.rvWorkshopFilters
        )

        val layoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )

        rvFilters.layoutManager = layoutManager

        // Jarak antarfilter: 6dp
        val spacing = (6 * resources.displayMetrics.density).toInt()

        rvFilters.addItemDecoration(
            object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(
                    outRect: android.graphics.Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State
                ) {
                    outRect.left = spacing / 2
                    outRect.right = spacing / 2
                }
            }
        )

        val filterAdapter = WorkshopFilterAdapter(
            filters = filters,
            onFilterSelected = { selected ->
                selectedFilter = selected
                applyWorkshopFilter(selected)
            },
            selectedFilter = selectedFilter
        )

        rvFilters.adapter = filterAdapter

        // Geser otomatis ke filter yang dipilih
        val selectedPosition = filters.indexOf(selectedFilter)

        if (selectedPosition != -1) {
            rvFilters.post {
                layoutManager.scrollToPositionWithOffset(
                    selectedPosition,
                    16
                )
            }
        }
    }

    private fun setupWorkshopList(root: View) {

        val rvWorkshops = root.findViewById<RecyclerView>(
            R.id.rvAllWorkshops
        )

        rvWorkshops.layoutManager = LinearLayoutManager(
            requireContext()
        )

        workshopAdapter = WorkshopAdapter(
            emptyList(),
            showChatButton = true,
            showBookingButton = true
        ) { workshop, action ->

            when (action) {
                WorkshopAction.DETAIL -> {
                    val intent = Intent(
                        requireContext(),
                        WorkshopDetailActivity::class.java
                    ).apply {
                        putExtra("workshop_name", workshop.name)
                        putExtra("workshop_image", workshop.imageRes)
                        putExtra("workshop_rating", workshop.rating.toFloat())
                        putExtra("workshop_review_count", workshop.reviewCount)
                        putExtra("workshop_distance", workshop.distance)
                        putExtra("workshop_is_open", workshop.isOpen)
                        putExtra("workshop_hours", workshop.openingHours)
                        putStringArrayListExtra(
                            "workshop_facilities",
                            ArrayList(workshop.facilities)
                        )
                    }

                    startActivity(intent)
                }

                WorkshopAction.CHAT -> {
                    val conversationId = ChatRepository.createConversation(workshop)

                    startActivity(
                        ChatActivity.newIntent(
                            requireContext(),
                            conversationId
                        )
                    )
                }

                WorkshopAction.BOOKING -> {
                    val intent = Intent(
                        requireContext(),
                        BookingActivity::class.java
                    ).apply {
                        putExtra("workshop_name", workshop.name)
                        putExtra("workshop_image", workshop.imageRes)
                    }

                    startActivity(intent)
                }
            }
        }

        rvWorkshops.adapter = workshopAdapter

        // Tampilkan semua bengkel saat pertama kali dibuka
        workshopAdapter.updateData(allWorkshops)
    }

    private fun applyWorkshopFilter(filter: String) {

        selectedFilter = filter

        val filtered = when (filter) {

            "Semua" -> allWorkshops.toList()

            "Terdekat" -> allWorkshops.toList()

            "Bengkel Resmi" ->
                allWorkshops.filter { it.isOfficial }

            "24 Jam" ->
                allWorkshops.filter { it.isOpen24Hours }

            "Home Service" ->
                allWorkshops.filter { it.hasHomeService }

            else ->
                allWorkshops.filter {
                    it.category.equals(filter, ignoreCase = true)
                }
        }

        val result = filtered.filter { workshop ->

            workshop.name.contains(searchQuery, ignoreCase = true) ||
                    workshop.tag.contains(searchQuery, ignoreCase = true) ||
                    workshop.category.contains(searchQuery, ignoreCase = true) ||
                    workshop.facilities.any {
                        it.contains(searchQuery, ignoreCase = true)
                    }
        }

        workshopAdapter.updateData(result)
    }
    private fun loadDummyWorkshops() {
        allWorkshops.clear()

        allWorkshops.addAll(
            listOf(
                Workshop(
                    id = 1,
                    name = "Bosch Car Service Simatupang",
                    imageRes = R.drawable.workshop_bosch,
                    tag = "Spesialis Mesin & Hybrid",
                    rating = 4.9,
                    reviewCount = 428,
                    distance = "1.2 km",
                    startingPrice = "Rp150.000",
                    isOpen = true,
                    openingHours = "Buka • 08:00–17:30 WIB",
                    facilities = listOf(
                        "WiFi",
                        "Ruang Tunggu",
                        "Garansi 30 Hari"
                    ),
                    isOfficial = true,
                    isOpen24Hours = false,
                    hasHomeService = true,
                    category = "Servis Rutin"
                ),

                Workshop(
                    id = 2,
                    name = "Auto2000 BSD",
                    imageRes = R.drawable.workshop_auto2000,
                    tag = "Bengkel Resmi Toyota",
                    rating = 4.8,
                    reviewCount = 320,
                    distance = "2.5 km",
                    startingPrice = "Rp200.000",
                    isOpen = true,
                    openingHours = "Buka • 08:00–17:00 WIB",
                    facilities = listOf(
                        "WiFi",
                        "Ruang Tunggu",
                        "Servis Berkala"
                    ),
                    isOfficial = true,
                    isOpen24Hours = false,
                    hasHomeService = false,
                    category = "Oli & Filter"
                ),

                Workshop(
                    id = 3,
                    name = "Nawilis Quick Service",
                    imageRes = R.drawable.workshop_nawilis,
                    tag = "Spesialis Ban & Spooring",
                    rating = 4.7,
                    reviewCount = 191,
                    distance = "3.1 km",
                    startingPrice = "Rp99.000",
                    isOpen = true,
                    openingHours = "Buka 24 Jam",
                    facilities = listOf(
                        "WiFi",
                        "Ruang Tunggu",
                        "Spooring"
                    ),
                    isOfficial = false,
                    isOpen24Hours = true,
                    hasHomeService = false,
                    category = "Rem & Ban"
                ),

                Workshop(
                    id = 4,
                    name = "AutoCare AC Specialist",
                    imageRes = R.drawable.workshop_bosch,
                    tag = "Spesialis AC & Kelistrikan",
                    rating = 4.8,
                    reviewCount = 150,
                    distance = "3.5 km",
                    startingPrice = "Rp120.000",
                    isOpen = true,
                    openingHours = "Buka • 08:00–17:00 WIB",
                    facilities = listOf("WiFi", "Ruang Tunggu"),
                    isOfficial = false,
                    isOpen24Hours = false,
                    hasHomeService = true,
                    category = "AC & Listrik"
                ),

                Workshop(
                    id = 5,
                    name = "Bengkel Body Repair BSD",
                    imageRes = R.drawable.workshop_auto2000,
                    tag = "Spesialis Body & Cat",
                    rating = 4.7,
                    reviewCount = 120,
                    distance = "4.0 km",
                    startingPrice = "Rp250.000",
                    isOpen = true,
                    openingHours = "Buka • 08:00–17:00 WIB",
                    facilities = listOf("Ruang Tunggu", "Garansi"),
                    isOfficial = false,
                    isOpen24Hours = false,
                    hasHomeService = false,
                    category = "Body & Cat"
                ),

                Workshop(
                    id = 6,
                    name = "Performance Auto Garage",
                    imageRes = R.drawable.workshop_nawilis,
                    tag = "Spesialis Tune Up",
                    rating = 4.8,
                    reviewCount = 98,
                    distance = "5.0 km",
                    startingPrice = "Rp180.000",
                    isOpen = true,
                    openingHours = "Buka • 09:00–18:00 WIB",
                    facilities = listOf("WiFi", "Ruang Tunggu"),
                    isOfficial = false,
                    isOpen24Hours = false,
                    hasHomeService = false,
                    category = "Tune Up"
                )
            )
        )
    }

    private fun setupSearchBar(root: View) {
        val searchBar = root.findViewById<EditText>(
            R.id.edtSearchWorkshop
        )

        searchBar.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                searchQuery = s.toString().trim()
                applyWorkshopFilter(selectedFilter)
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    companion object {
        private const val ARG_SELECTED_CATEGORY = "selected_category"

        fun newInstance(category: String): WorkshopFragment {
            return WorkshopFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_SELECTED_CATEGORY, category)
                }
            }
        }
    }

    private fun setupProfileButton(root: View) {
        val profileButton =
            root.findViewById<com.google.android.material.imageview.ShapeableImageView>(
                R.id.btnProfile
            )

        profileButton.setOnClickListener {
            startActivity(
                Intent(requireContext(), ProfileActivity::class.java)
            )
        }
    }

    override fun onResume() {
        super.onResume()

        val profileButton = view?.findViewById<
                com.google.android.material.imageview.ShapeableImageView
                >(R.id.btnProfile) ?: return

        val savedImage = ProfileStorage.getProfileImage(requireContext())

        if (savedImage != null) {
            profileButton.setImageURI(savedImage)
        } else {
            profileButton.setImageResource(R.drawable.ic_profile_default)
        }
    }
}
