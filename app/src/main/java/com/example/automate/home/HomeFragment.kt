package com.example.automate.home

import com.example.automate.chat.ChatLauncher
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.ui.AmSheets
import com.example.automate.booking.BookingActivity
import com.example.automate.chat.ChatActivity
import com.example.automate.chat.ChatRepository
import com.example.automate.notification.NotificationActivity
import com.example.automate.profile.ProfileActivity
import com.example.automate.profile.ProfileStorage
import com.example.automate.data.repository.ProfileRepository
import com.example.automate.promotion.Promotion
import com.example.automate.promotion.PromotionAdapter
import com.example.automate.promotion.PromotionDestination
import com.example.automate.R
import com.example.automate.reservation.ReservationAdapter
import com.example.automate.reservation.ReservationRepository
import com.example.automate.reservation.ReservationTab
import com.example.automate.service.Service
import com.example.automate.service.ServiceAdapter
import com.example.automate.vehicle.VehicleActivity
import com.example.automate.vehicle.VehicleStorage
import com.example.automate.vehicle.VehicleSync
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.automate.workshop.Workshop
import com.example.automate.workshop.WorkshopAction
import com.example.automate.workshop.WorkshopAdapter
import com.example.automate.workshop.WorkshopDetailActivity
import com.example.automate.reservation.ReservasiFragment
import com.example.automate.fragments.WorkshopFragment
import com.example.automate.fragments.TowingFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.imageview.ShapeableImageView

class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        setupUpcomingSchedule(view)
        setupServices(view)
        setupPromotions()

        setupNearbyWorkshops(view)

        val profileButton =
            view.findViewById<ShapeableImageView>(
                R.id.profile
            )

        profileButton.setOnClickListener {
            val intent = Intent(
                requireContext(),
                ProfileActivity::class.java
            )

            startActivity(intent)
        }

        view.findViewById<View>(R.id.notificationBtn)
            .setOnClickListener {
                startActivity(
                    Intent(
                        requireContext(),
                        NotificationActivity::class.java
                    )
                )
            }

        view.findViewById<TextView>(R.id.btnChooseVehicle)
            .setOnClickListener {
                startActivity(
                    Intent(requireContext(), VehicleActivity::class.java)
                )
            }

        view.findViewById<MaterialButton>(R.id.btnScheduleService)
            .setOnClickListener {
                openWorkshop("Servis Rutin")
            }
    }

    private val promotionHandler = Handler(Looper.getMainLooper())

    private var promotionRecyclerView: RecyclerView? = null
    private var promotionSnapHelper: PagerSnapHelper? = null

    private var promotionRunnable: Runnable? = null

    private val SLIDE_INTERVAL = 5_000L

    // =====================================
    // UPCOMING SCHEDULE
    // =====================================


    private fun setupUpcomingSchedule(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(
            R.id.rvUpcomingSchedule
        )

        val emptySchedule = view.findViewById<View>(
            R.id.emptySchedule
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val adapter = ReservationAdapter(
            onCostClick = {
                AmSheets.cost(requireContext(), it)
            },
            onChatClick = { reservation ->
                val id = reservation.conversationId
                if (id != null) {
                    startActivity(
                        ChatActivity.newIntent(requireContext(), id)
                    )
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Belum ada percakapan untuk reservasi ini",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onTrackClick = {
                AmSheets.tracking(requireContext(), it)
            },
            onCallClick = {
                AmSheets.call(
                    requireContext(),
                    "Montir",
                    it.workshopName
                )
            }
        )

        recyclerView.adapter = adapter

        // Tampilkan reservasi mendatang terdekat; datanya diperbarui dari server
        fun renderUpcoming() {
            val upcomingReservations = ReservationRepository
                .byTab(ReservationTab.UPCOMING)
                .take(1)

            adapter.submit(upcomingReservations)

            recyclerView.visibility =
                if (upcomingReservations.isEmpty()) View.GONE else View.VISIBLE

            emptySchedule.visibility =
                if (upcomingReservations.isEmpty()) View.VISIBLE else View.GONE
        }

        renderUpcoming()

        viewLifecycleOwner.lifecycleScope.launch {
            if (ReservationRepository.refresh()) renderUpcoming()
        }

        // Tombol Rincian
        view.findViewById<TextView>(R.id.btnScheduleDetails)
            .setOnClickListener {
                openUpcomingReservations()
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
                1 -> openWorkshop("Servis Rutin")
                2 -> openWorkshop("Oli & Filter")
                3 -> openWorkshop("Rem & Ban")
                4 -> openWorkshop("AC & Listrik")
                5 -> openWorkshop("Body & Cat")
                6 -> openWorkshop("Tune Up")

                7 -> {
                    requireActivity()
                        .findViewById<BottomNavigationView>(R.id.bottomNavigation)
                        .selectedItemId = R.id.nav_towing
                }

                8 -> {
                    requireActivity()
                        .findViewById<BottomNavigationView>(R.id.bottomNavigation)
                        .selectedItemId = R.id.nav_message
                }
            }
        }
    }

    // =====================================
    // PROMOTIONS
    // =====================================



    private fun setupPromotions() {

        val promotions = listOf(
            Promotion(
                R.drawable.promo_1,
                PromotionDestination.WORKSHOP
            ),
            Promotion(
                R.drawable.promo_2,
                PromotionDestination.TOWING
            ),
            Promotion(
                R.drawable.promo_3,
                null
            )
        )

        val recyclerView = view?.findViewById<RecyclerView>(
            R.id.rvPromotions
        ) ?: return

        recyclerView.layoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )

        recyclerView.adapter = PromotionAdapter(promotions) { destination ->

            when (destination) {

                PromotionDestination.SCHEDULE -> {
                    // Navigasi ke Schedule
                }

                PromotionDestination.TOWING -> {
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, TowingFragment())
                        .commit()

                    requireActivity()
                        .findViewById<BottomNavigationView>(
                            R.id.bottomNavigation
                        )
                        .selectedItemId = R.id.nav_workshop
                }

                PromotionDestination.WORKSHOP -> {

                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, WorkshopFragment())
                        .commit()

                    requireActivity()
                        .findViewById<BottomNavigationView>(
                            R.id.bottomNavigation
                        )
                        .selectedItemId = R.id.nav_workshop
                }
            }
        }

        promotionRecyclerView = recyclerView

        // Add spacing only to first and last banner

        val density = resources.displayMetrics.density
        val gap = (12 * density).toInt()
        val sideSpace = (8 * density).toInt()

        recyclerView.addItemDecoration(
            object : RecyclerView.ItemDecoration() {

                override fun getItemOffsets(
                    outRect: Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State
                ) {
                    val position = parent.getChildAdapterPosition(view)
                    val itemCount = state.itemCount

                    // Gap simetris
                    outRect.left = gap / 2
                    outRect.right = gap / 2

                    // Padding slide pertama
                    if (position == 0) {
                        outRect.left += sideSpace
                    }

                    // Padding slide terakhir
                    if (position == itemCount - 1) {
                        outRect.right += sideSpace
                    }
                }
            }
        )


        promotionSnapHelper = PagerSnapHelper()
        promotionSnapHelper?.attachToRecyclerView(recyclerView)
    }


    private fun startAutoSlide() {

        stopAutoSlide()

        val recyclerView = promotionRecyclerView ?: return

        promotionRunnable = object : Runnable {

            override fun run() {

                val adapter = recyclerView.adapter ?: return
                val layoutManager =
                    recyclerView.layoutManager as? LinearLayoutManager
                        ?: return

                if (adapter.itemCount <= 1) return

                // Cari posisi slide yang sedang aktif
                val currentView =
                    promotionSnapHelper?.findSnapView(layoutManager)

                val currentPosition = currentView?.let {
                    layoutManager.getPosition(it)
                } ?: 0

                // Pindah ke slide berikutnya
                val nextPosition =
                    (currentPosition + 1) % adapter.itemCount

                // Smooth scrolling menuju tengah slide berikutnya
                val smoothScroller =
                    object : LinearSmoothScroller(requireContext()) {

                        override fun calculateDtToFit(
                            viewStart: Int,
                            viewEnd: Int,
                            boxStart: Int,
                            boxEnd: Int,
                            snapPreference: Int
                        ): Int {
                            return (boxStart + boxEnd) / 2 -
                                    (viewStart + viewEnd) / 2
                        }
                    }

                smoothScroller.targetPosition = nextPosition

                layoutManager.startSmoothScroll(smoothScroller)

                // Jadwalkan perpindahan berikutnya
                promotionHandler.postDelayed(
                    this,
                    SLIDE_INTERVAL
                )
            }
        }

        promotionHandler.postDelayed(
            promotionRunnable!!,
            SLIDE_INTERVAL
        )
    }

    private fun stopAutoSlide() {
        promotionRunnable?.let {
            promotionHandler.removeCallbacks(it)
        }
    }

    private fun showGreeting() {
        val greeting = view?.findViewById<TextView>(R.id.txtGreeting) ?: return
        val ctx = context ?: return
        val firstName = ProfileStorage.getNameOrNull(ctx)
            ?.trim()
            ?.split("\\s+".toRegex())
            ?.firstOrNull()
        greeting.text = if (firstName.isNullOrBlank()) "Halo!" else "Halo, $firstName!"
    }

    private fun loadUserName(onDone: () -> Unit = {}) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val profile = ProfileRepository().getProfile()
                val ctx = context ?: return@launch
                ProfileStorage.saveProfile(
                    ctx,
                    profile.name,
                    profile.email,
                    profile.phoneNumber.orEmpty()
                )
                showGreeting()
                // Kendaraan juga diambil dari server
                if (VehicleSync.pull(ctx)) showVehicle()
            } catch (_: Exception) {
                // Tanpa koneksi, sapaan tetap memakai nama yang tersimpan
            } finally {
                onDone()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        startAutoSlide()

        val profileButton = view?.findViewById<
                ShapeableImageView
                >(R.id.profile) ?: return

        val savedImage = ProfileStorage.getProfileImage(requireContext())

        if (savedImage != null) {
            profileButton.setImageURI(savedImage)
        } else {
            profileButton.setImageResource(R.drawable.ic_profile_default)
        }

        // Sapaan memakai nama akun yang login (tersimpan, lalu diperbarui dari server)
        showGreeting()
        view?.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)?.let { swipe ->
            swipe.setColorSchemeResources(R.color.am_orange)
            swipe.setOnRefreshListener { loadUserName { swipe.isRefreshing = false } }
        }
        loadUserName()

        showVehicle()
    }

    private fun showVehicle() {
        val ctx = context ?: return
        val activeVehicle = VehicleStorage.getActiveVehicle(ctx)

        val txtVehicleName =
            view?.findViewById<TextView>(R.id.txtVehicleName)

        val txtVehicleDetails =
            view?.findViewById<TextView>(R.id.txtVehicleDetails)

        if (activeVehicle != null) {
            txtVehicleName?.text = activeVehicle.getDisplayName()
            txtVehicleDetails?.text = activeVehicle.getDisplayDetails()
        } else {
            txtVehicleName?.text = "Belum ada kendaraan"
            txtVehicleDetails?.text = "Tambahkan kendaraan untuk memulai"
        }
    }

    override fun onPause() {
        stopAutoSlide()
        super.onPause()
    }

    override fun onDestroyView() {
        stopAutoSlide()
        promotionRecyclerView = null
        promotionSnapHelper = null
        super.onDestroyView()
    }

    private fun setupNearbyWorkshops(root: View) {

        val workshops = listOf(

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
                category = "Servis Rutin",
                isOfficial = true,
                isOpen24Hours = false,
                hasHomeService = false
            ),

            Workshop(
                id = 2,
                name = "Auto2000 BSD",
                imageRes = R.drawable.workshop_auto2000,
                tag = "Garasi Resmi",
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
                category = "Servis Rutin",
                isOfficial = true,
                isOpen24Hours = false,
                hasHomeService = false
            ),

            Workshop(
                id = 3,
                name = "Nawilis Quick Service",
                imageRes = R.drawable.workshop_nawilis,
                tag = "Spesialis Ban",
                rating = 4.8,
                reviewCount = 180,
                distance = "3.1 km",
                startingPrice = "Rp100.000",
                isOpen = false,
                openingHours = "Tutup • Buka besok 08:00 WIB",
                facilities = listOf(
                    "Ganti Ban",
                    "Balancing",
                    "Spooring"
                ),
                category = "Rem & Ban",
                isOfficial = false,
                isOpen24Hours = false,
                hasHomeService = false
            )

        )

        val recyclerView = root.findViewById<RecyclerView>(
            R.id.rvNearbyWorkshops
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        recyclerView.isNestedScrollingEnabled = false

        recyclerView.adapter = WorkshopAdapter(
            workshops = workshops,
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
                    )

                    intent.putExtra("workshop_name", workshop.name)

                    startActivity(intent)
                }
            }
        }

        // Lihat semua bengkel
        root.findViewById<TextView>(
            R.id.btnSeeAllWorkshops
        ).setOnClickListener {

            requireActivity()
                .findViewById<BottomNavigationView>(R.id.bottomNavigation)
                .selectedItemId = R.id.nav_workshop

            parentFragmentManager.beginTransaction()
                .replace(
                    R.id.fragmentContainer,
                    WorkshopFragment.newInstance("Terdekat")
                )
                .commit()
        }


    }
    private fun openWorkshop(category: String) {

        // Pilih menu Bengkel di bottom navigation
        requireActivity()
            .findViewById<BottomNavigationView>(R.id.bottomNavigation)
            .selectedItemId = R.id.nav_workshop

        // Buka WorkshopFragment dengan kategori pilihan
        parentFragmentManager.beginTransaction()
            .replace(
                R.id.fragmentContainer,
                WorkshopFragment.newInstance(category)
            )
            .addToBackStack(null)
            .commit()
    }

    private fun openUpcomingReservations() {
        requireActivity()
            .findViewById<BottomNavigationView>(R.id.bottomNavigation)
            .selectedItemId = R.id.nav_reservation

        parentFragmentManager.beginTransaction()
            .replace(
                R.id.fragmentContainer, ReservasiFragment.newInstance(
                    ReservationTab.UPCOMING.name
                )
            )
            .commit()
    }

}
