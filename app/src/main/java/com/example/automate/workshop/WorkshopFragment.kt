
package com.example.automate.fragments

<<<<<<< Updated upstream
import com.example.automate.chat.ChatLauncher
import androidx.lifecycle.lifecycleScope
=======
import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.automate.data.repository.WorkshopRepository
import com.example.automate.data.model.WorkshopResponse
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
>>>>>>> Stashed changes
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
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


    private val workshopRepository = WorkshopRepository()

    private var customerLatitude: Double? = null
    private var customerLongitude: Double? = null

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            val coarseGranted =
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (fineGranted || coarseGranted) {
                getCustomerLocation()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Location permission denied. Showing all workshops.",
                    Toast.LENGTH_LONG
                ).show()

                fetchWorkshops()
            }
        }


//    private val filters = listOf(
//        "Semua",
//        "Terdekat",
//        "Bengkel Resmi",
//        "24 Jam",
//        "Home Service",
//        "Servis Rutin",
//        "Oli & Filter",
//        "Rem & Ban",
//        "AC & Listrik",
//        "Body & Cat",
//        "Tune Up"
//    )

    private val filters = listOf(
        "Semua",
        "Terdekat",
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

        setupWorkshopList(view)
        setupWorkshopFilters(view)
        setupSearchBar(view)

        setupProfileButton(view)

// Fetch the customer's location and then load workshops.
        requestLocationPermission()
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
                        putExtra("workshop_id", workshop.id)
                        putExtra("workshop_name", workshop.name)
                        putExtra("workshop_image", workshop.imageRes)
                        putExtra("workshop_rating", workshop.rating.toFloat())
                        putExtra("workshop_review_count", workshop.reviewCount)
                        putExtra("workshop_distance", workshop.distance)
                        putExtra("workshop_is_open", workshop.isOpen ?: false)
                        putExtra("workshop_has_open_status", workshop.isOpen != null)
                        putExtra("workshop_hours", workshop.openingHours)
                        putStringArrayListExtra(
                            "workshop_facilities",
                            ArrayList(workshop.facilities)
                        )
                    }

                    startActivity(intent)
                }

                WorkshopAction.CHAT -> {
                    ChatLauncher.open(
                        requireContext(),
                        viewLifecycleOwner.lifecycleScope,
                        workshop.name
                    )
                }

                WorkshopAction.BOOKING -> {
                    val intent = Intent(
                        requireContext(),
                        BookingActivity::class.java
                    ).apply {
                        putExtra("workshop_id", workshop.id)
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

        // Convert the Indonesian filter labels into backend service enums.
        val serviceMapping = mapOf(
            "Servis Rutin" to "ROUTINE",
            "Oli & Filter" to "OIL_FILTER",
            "Rem & Ban" to "BRAKES",
            "AC & Listrik" to "ELECTRICAL",
            "Body & Cat" to "BODY_PAINT",
            "Tune Up" to "TUNE_UP"
        )

        val selectedService = serviceMapping[filter]

        // First, apply the category filter.
        val categoryFiltered = when (filter) {
            "Semua" -> allWorkshops.toList()

            "Terdekat" -> allWorkshops.sortedBy {
                it.distance.removeSuffix(" km").toDoubleOrNull()
                    ?: Double.MAX_VALUE
            }

            else -> {
                if (selectedService == null) {
                    emptyList()
                } else {
                    allWorkshops.filter { workshop ->
                        workshop.facilities.any { service ->
                            service.trim()
                                .uppercase()
                                .replace(" ", "_") == selectedService
                        }
                    }
                }
            }
        }

        // Then, apply the search query to the category-filtered results.
        val searchFiltered = categoryFiltered.filter { workshop ->
            searchQuery.isBlank() ||
                    workshop.name.contains(searchQuery, ignoreCase = true) ||
                    workshop.tag.contains(searchQuery, ignoreCase = true) ||
                    workshop.category.contains(searchQuery, ignoreCase = true) ||
                    workshop.facilities.any { service ->
                        service.contains(searchQuery, ignoreCase = true)
                    }
        }

        Log.d("WorkshopDebug", "Selected filter: $filter")
        Log.d("WorkshopDebug", "Search query: $searchQuery")
        Log.d("WorkshopDebug", "Results: ${searchFiltered.size}")

        workshopAdapter.updateData(searchFiltered)
    }

    private fun fetchWorkshops(
        search: String? = null,
        service: String? = null
    ) {
        viewLifecycleOwner.lifecycleScope.launch {

            try {
                val workshops = workshopRepository.getWorkshops(
                    search = search,
                    service = service,
                    latitude = customerLatitude,
                    longitude = customerLongitude
                )

                Log.d("WorkshopDebug", "API returned: ${workshops.size} workshops")

                allWorkshops.clear()
                allWorkshops.addAll(workshops.map { mapWorkshop(it) })

                Log.d("WorkshopDebug", "List contains: ${allWorkshops.size} workshops")

                applyWorkshopFilter(selectedFilter)
                applyWorkshopFilter(selectedFilter)

            } catch (e: Exception) {

                Toast.makeText(
                    requireContext(),
                    "Failed to load workshops: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }



    private fun setupSearchBar(view: View) {
        val searchBar = view.findViewById<EditText>(R.id.edtSearchWorkshop)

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
                searchQuery = s?.toString()?.trim() ?: ""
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


    private fun mapWorkshop(
        response: WorkshopResponse
    ): Workshop {

        val serviceNames = response.services.map {
            it.service
        }

        val category = serviceNames.firstOrNull()?.let {
            when (it) {
                "ROUTINE" -> "Servis Rutin"
                "OIL_FILTER" -> "Oli & Filter"
                "BRAKES" -> "Rem & Ban"
                "ELECTRICAL" -> "AC & Listrik"
                "BODY_PAINT" -> "Body & Cat"
                "TUNE_UP" -> "Tune Up"
                else -> it
            }
        } ?: "Layanan Bengkel"

        val lowestPrice = response.services
            .minOfOrNull { it.price }

        val priceText = lowestPrice?.let {
            "Rp${"%,.0f".format(java.util.Locale("in", "ID"), it)}"
        } ?: "Belum tersedia"

        val distanceText = response.distanceKm?.let {
            String.format(java.util.Locale.US, "%.2f km", it)
        } ?: "Jarak tidak tersedia"

        return Workshop(
            id = response.id,
            name = response.name,
            imageRes = R.drawable.workshop_bosch,
            tag = response.description ?: "Bengkel AutoMate",
            rating = response.rating ?: 0.0,
            reviewCount = 0,
            distance = distanceText,
            startingPrice = priceText,
            isOpen = null,
            openingHours = "Informasi jam operasional belum tersedia",
            facilities = serviceNames,
            category = category
        )
    }


    private fun requestLocationPermission() {

        val fineGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            getCustomerLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCustomerLocation() {

        val locationClient =
            LocationServices.getFusedLocationProviderClient(
                requireContext()
            )

        locationClient.getCurrentLocation(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            CancellationTokenSource().token
        )
            .addOnSuccessListener { location ->

                if (location != null) {
                    customerLatitude = location.latitude
                    customerLongitude = location.longitude

                    fetchWorkshops()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Unable to determine your location.",
                        Toast.LENGTH_LONG
                    ).show()

                    fetchWorkshops()
                }
            }
            .addOnFailureListener { error ->

                Toast.makeText(
                    requireContext(),
                    "Location error: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()

                fetchWorkshops()
            }
    }



}
