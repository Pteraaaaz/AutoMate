
package com.example.automate.reservation

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.automate.R
import com.example.automate.chat.ChatActivity
import com.example.automate.chat.ChatLauncher
import com.example.automate.chat.ChatRepository
import com.example.automate.data.adapter.TowingRequestAdapter
import com.example.automate.data.model.TowingRequestResponse
import com.example.automate.data.repository.TowingRepository
import com.example.automate.data.repository.ReviewRepository
import com.example.automate.notification.NotificationActivity
import com.example.automate.profile.ProfileActivity
import com.example.automate.profile.ProfileStorage
import com.example.automate.ui.AmSheet
import com.example.automate.ui.AmSheets
import com.google.android.material.imageview.ShapeableImageView
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ReservasiFragment : Fragment(R.layout.fragment_reservasi) {

    // ---------------------------------------------------------
    // Views and adapters
    // ---------------------------------------------------------

    private lateinit var reservationsRecyclerView: RecyclerView
    private lateinit var reservationEmptyText: TextView
    private lateinit var swipeRefresh: SwipeRefreshLayout

    private lateinit var reservationAdapter: ReservationAdapter
    private lateinit var towingAdapter: TowingRequestAdapter

    // ---------------------------------------------------------
    // Reservation state
    // ---------------------------------------------------------

    private var selectedTab = ReservationTab.IN_PROGRESS

    private var refreshReservations: (() -> Unit)? = null

    private var statusTabs: Map<ReservationTab, View> = emptyMap()
    private var statusTabLabels: Map<ReservationTab, String> = emptyMap()

    private val mitraPartnerId: String?
        get() = arguments?.getString(ARG_PARTNER_ID)

    // ---------------------------------------------------------
    // Towing state
    // ---------------------------------------------------------

    private enum class ReservationType {
        SERVICE,
        TOWING
    }

    private var selectedType = ReservationType.SERVICE

    private val towingRepository = TowingRepository()

    private var towingRequests: List<TowingRequestResponse> = emptyList()

    // ---------------------------------------------------------
    // Fragment initialization
    // ---------------------------------------------------------

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Restore selected tab.
        savedInstanceState?.getString(KEY_TAB)?.let {
            selectedTab = ReservationTab.valueOf(it)
        }

        // Restore selected category.
        savedInstanceState?.getString(KEY_TYPE)?.let {
            selectedType = ReservationType.valueOf(it)
        }

        if (savedInstanceState == null) {
            arguments?.getString(ARG_TAB)?.let {
                selectedTab = ReservationTab.valueOf(it)
            }
        }

        // -----------------------------------------------------
        // Header
        // -----------------------------------------------------

        view.findViewById<View>(R.id.btnHeaderBell).setOnClickListener {
            startActivity(
                Intent(requireContext(), NotificationActivity::class.java)
            )
        }

        val profileImage =
            view.findViewById<ShapeableImageView>(R.id.btnHeaderProfile)

        ProfileStorage.getProfileImage(requireContext())?.let {
            profileImage.setImageURI(it)
        }

        profileImage.setOnClickListener {
            startActivity(
                Intent(requireContext(), ProfileActivity::class.java)
            )
        }

        // -----------------------------------------------------
        // RecyclerView and empty state
        // -----------------------------------------------------

        reservationsRecyclerView =
            view.findViewById(R.id.rvReservations)

        reservationEmptyText =
            view.findViewById(R.id.txtReservationEmpty)

        swipeRefresh =
            view.findViewById(R.id.swipeRefresh)

        reservationsRecyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        // -----------------------------------------------------
        // Existing workshop reservation adapter
        // -----------------------------------------------------

        reservationAdapter = ReservationAdapter(

            onCostClick = { reservation ->

                viewLifecycleOwner.lifecycleScope.launch {

                    reservation.conversationId?.let {
                        ChatRepository.loadMessages(it)
                    }

                    if (mitraPartnerId == null) {
                        AmSheets.cost(requireContext(), reservation) {
                            confirmCancel(reservation)
                        }
                    } else {
                        AmSheets.cost(requireContext(), reservation)
                    }
                }
            },

            onChatClick = { reservation ->

                val id = reservation.conversationId

                if (id != null) {
                    startActivity(
                        ChatActivity.newIntent(requireContext(), id)
                    )
                } else {
                    ChatLauncher.open(
                        requireContext(),
                        viewLifecycleOwner.lifecycleScope,
                        reservation.workshopName
                    )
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
            },

            isMitra = mitraPartnerId != null,

            onMitraAction = { reservation ->

                val nextStatus = when (reservation.status) {
                    ReservationStatus.PENDING ->
                        ReservationStatus.CONFIRMED

                    ReservationStatus.CONFIRMED ->
                        ReservationStatus.IN_PROGRESS

                    ReservationStatus.IN_PROGRESS ->
                        ReservationStatus.COMPLETED

                    else -> null
                }

                if (nextStatus != null) {
                    changeStatus(reservation, nextStatus)
                }
            },

            onDetailClick = { reservation ->

                AmSheets.reservationDetail(
                    requireContext(),
                    reservation,
                    onReject = {
                        changeStatus(
                            reservation,
                            ReservationStatus.REJECTED
                        )
                    },
                    onChat = {
                        openCustomerChat(reservation)
                    }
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
                            startActivity(
                                ChatActivity.newIntent(
                                    requireContext(),
                                    id
                                )
                            )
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

        // -----------------------------------------------------
        // Towing adapter
        // -----------------------------------------------------


        towingAdapter = TowingRequestAdapter(

            onDetailClick = { request ->
                showTowingDetails(request)
            },

            onCancelClick = { request ->
                cancelTowingRequest(request)
            },

            isMitra = mitraPartnerId != null,

            onMitraAction = { request ->
                showMitraTowingAction(request)
            }
        )


        // -----------------------------------------------------
        // Initial adapter
        // -----------------------------------------------------

        reservationsRecyclerView.adapter = reservationAdapter

        // -----------------------------------------------------
        // Service / Towing selector
        // -----------------------------------------------------

        val btnServiceType =
            view.findViewById<TextView>(R.id.btnServiceType)

        val btnTowingType =
            view.findViewById<TextView>(R.id.btnTowingType)

        val layoutReservationType =
            view.findViewById<View>(R.id.layoutReservationType)

        // Hide selector for Mitra.
        // Show Service / Towing selector for both roles.
        layoutReservationType.visibility = View.VISIBLE

        fun updateTypeSelector() {

            val serviceSelected =
                selectedType == ReservationType.SERVICE

            btnServiceType.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (serviceSelected) R.color.am_text
                    else R.color.am_muted
                )
            )

            btnTowingType.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (!serviceSelected) R.color.am_text
                    else R.color.am_muted
                )
            )

            btnServiceType.backgroundTintList =
                ColorStateList.valueOf(
                    ContextCompat.getColor(
                        requireContext(),
                        if (serviceSelected) R.color.am_blue_track
                        else R.color.am_blue_soft
                    )
                )

            btnTowingType.backgroundTintList =
                ColorStateList.valueOf(
                    ContextCompat.getColor(
                        requireContext(),
                        if (!serviceSelected) R.color.am_blue_track
                        else R.color.am_blue_soft
                    )
                )
        }

        btnServiceType.setOnClickListener {

            selectedType = ReservationType.SERVICE

            updateTypeSelector()

            render()
        }

        btnTowingType.setOnClickListener {

            selectedType = ReservationType.TOWING

            updateTypeSelector()

            loadTowingRequests()
        }

        updateTypeSelector()

        // -----------------------------------------------------
        // Status tabs
        // -----------------------------------------------------

//        val tabs = mapOf(
//            ReservationTab.UPCOMING to
//                    view.findViewById<View>(R.id.tabUpcoming),
//
//            ReservationTab.IN_PROGRESS to
//                    view.findViewById<View>(R.id.tabInProgress),
//
//            ReservationTab.COMPLETED to
//                    view.findViewById<View>(R.id.tabCompleted)
//        )

        statusTabs = mapOf(
            ReservationTab.UPCOMING to
                    view.findViewById(R.id.tabUpcoming),

            ReservationTab.IN_PROGRESS to
                    view.findViewById(R.id.tabInProgress),

            ReservationTab.COMPLETED to
                    view.findViewById(R.id.tabCompleted)
        )

        statusTabLabels = mapOf(
            ReservationTab.UPCOMING to "Upcoming",
            ReservationTab.IN_PROGRESS to "Current",
            ReservationTab.COMPLETED to "Completed"
        )


        fun color(id: Int) =
            ContextCompat.getColor(requireContext(), id)

        fun colorList(id: Int) =
            ContextCompat.getColorStateList(requireContext(), id)

        // -----------------------------------------------------
        // Render workshop reservations
        // -----------------------------------------------------

        // -----------------------------------------------------
        // Status tab click listeners
        // -----------------------------------------------------

        statusTabs.forEach { (tab, tabView) ->

            tabView.setOnClickListener {

                selectedTab = tab

                if (selectedType == ReservationType.TOWING) {
                    renderTowingHistory()
                } else {
                    render()
                }
            }
        }

        // -----------------------------------------------------
        // Initial tab
        // -----------------------------------------------------

        val initialTab = arguments?.getString(ARG_TAB)

        if (initialTab == "UPCOMING") {
            selectedTab = ReservationTab.UPCOMING
        }

        refreshReservations = {
            render()
        }

        render()

        // -----------------------------------------------------
        // Pull to refresh
        // -----------------------------------------------------

        swipeRefresh.apply {

            setColorSchemeResources(R.color.am_orange)

            setOnRefreshListener {

                viewLifecycleOwner.lifecycleScope.launch {

                    try {

                        if (selectedType == ReservationType.TOWING) {

                            towingRequests = if (mitraPartnerId != null) {
                                towingRepository.getProviderRequests()
                            } else {
                                towingRepository.getMyRequests()
                            }

                            renderTowingHistory()

                        } else {

                            coroutineScope {
                                launch {
                                    ChatRepository.refreshConversations()
                                }

                                launch {
                                    ReservationRepository.refresh()
                                }
                            }

                            render()
                        }

                    } catch (e: Exception) {

                        if (isAdded) {
                            showMessage(
                                e.message
                                    ?: "Gagal memperbarui data"
                            )
                        }

                    } finally {
                        isRefreshing = false
                    }
                }
            }
        }

        // -----------------------------------------------------
        // Automatic refresh while Fragment is visible
        // -----------------------------------------------------

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                var cycle = 0

                while (true) {

                    try {

                        if (selectedType == ReservationType.TOWING) {

                            towingRequests = if (mitraPartnerId != null) {
                                towingRepository.getProviderRequests()
                            } else {
                                towingRepository.getMyRequests()
                            }

                            renderTowingHistory()
                        } else {

                            coroutineScope {

                                if (cycle % 3 == 0) {
                                    launch {
                                        ChatRepository.refreshConversations()
                                    }
                                }

                                launch {
                                    ReservationRepository.refresh()
                                }
                            }

                            render()
                        }

                    } catch (e: Exception) {
                        // Keep the current screen data if refresh fails.
                    }

                    cycle++

                    delay(POLL_INTERVAL_MS)
                }
            }
        }
    }

    private fun render() {

        if (!isAdded || !::reservationAdapter.isInitialized) return

        if (selectedType == ReservationType.TOWING) {
            renderTowingHistory()
            return
        }

        reservationsRecyclerView.adapter = reservationAdapter

        statusTabs.forEach { (tab, tabView) ->

            val active = tab == selectedTab

            tabView.backgroundTintList =
                ContextCompat.getColorStateList(
                    requireContext(),
                    if (active) R.color.am_orange_dark
                    else R.color.am_blue_soft
                )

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

// Set the status tab text.
            label.text = statusTabLabels[tab] ?: ""

            label.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (active) R.color.white else R.color.am_text
                )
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
                ContextCompat.getColorStateList(
                    requireContext(),
                    if (active) R.color.am_orange
                    else R.color.am_blue_track
                )
        }

        val items = if (mitraPartnerId != null) {
            ReservationRepository.byTabForPartner(
                mitraPartnerId!!,
                selectedTab
            )
        } else {
            ReservationRepository.byTab(selectedTab)
        }

        reservationAdapter.submit(items)

        reservationEmptyText.text = "Belum ada reservasi"

        reservationEmptyText.visibility =
            if (items.isEmpty()) View.VISIBLE else View.GONE
    }

    // =========================================================
    // TOWING HISTORY
    // =========================================================


    private fun loadTowingRequests() {

        viewLifecycleOwner.lifecycleScope.launch {

            try {

                towingRequests = if (mitraPartnerId != null) {

                    // Mitra: incoming requests for their provider.
                    towingRepository.getProviderRequests()

                } else {

                    // Customer: their own towing history.
                    towingRepository.getMyRequests()
                }

                renderTowingHistory()

            } catch (e: Exception) {

                if (!isAdded) return@launch

                showMessage(
                    "Gagal memuat permintaan towing: ${e.message}"
                )

                renderTowingHistory()
            }
        }
    }



    private fun renderTowingHistory() {

        if (!isAdded || !::towingAdapter.isInitialized) {
            return
        }

        // Define which towing statuses belong to each tab.
        val statusGroups = mapOf(
            ReservationTab.UPCOMING to listOf(
                "REQUESTED",
                "ACCEPTED"
            ),

            ReservationTab.IN_PROGRESS to listOf(
                "DRIVER_EN_ROUTE",
                "ARRIVED",
                "IN_PROGRESS"
            ),

            ReservationTab.COMPLETED to listOf(
                "COMPLETED",
                "CANCELLED",
                "REJECTED"
            )
        )

        // Update the status tab appearance and counts for TOWING.
        statusTabs.forEach { (tab, tabView) ->

            val active = tab == selectedTab

            // Tab background.
            tabView.backgroundTintList =
                ContextCompat.getColorStateList(
                    requireContext(),
                    if (active) R.color.am_orange_dark
                    else R.color.am_blue_soft
                )

            // Status dot.
            val dotId = when (tab) {
                ReservationTab.UPCOMING -> R.id.dotTabUpcoming
                ReservationTab.IN_PROGRESS -> R.id.dotTabInProgress
                ReservationTab.COMPLETED -> R.id.dotTabCompleted
            }

            tabView.findViewById<View>(dotId).visibility =
                if (active) View.VISIBLE else View.GONE

            // Tab label.
            val labelId = when (tab) {
                ReservationTab.UPCOMING -> R.id.txtTabLabelUpcoming
                ReservationTab.IN_PROGRESS -> R.id.txtTabLabelInProgress
                ReservationTab.COMPLETED -> R.id.txtTabLabelCompleted
            }

            val label = tabView.findViewById<TextView>(labelId)

            label.text = statusTabLabels[tab] ?: ""

            label.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (active) R.color.white else R.color.am_text
                )
            )

            // Towing count (not service reservation count).
            val countId = when (tab) {
                ReservationTab.UPCOMING -> R.id.txtTabCountUpcoming
                ReservationTab.IN_PROGRESS -> R.id.txtTabCountInProgress
                ReservationTab.COMPLETED -> R.id.txtTabCountCompleted
            }

            val count = tabView.findViewById<TextView>(countId)

            val allowedStatuses = statusGroups[tab] ?: emptyList()

            val countValue = towingRequests.count {
                it.status.trim().uppercase() in allowedStatuses
            }

            count.text = countValue.toString()

            count.backgroundTintList =
                ContextCompat.getColorStateList(
                    requireContext(),
                    if (active) R.color.am_orange
                    else R.color.am_blue_track
                )
        }

        // Filter towing requests based on the selected tab.
        val allowedStatuses = statusGroups[selectedTab] ?: emptyList()

        val filtered = towingRequests.filter {
            it.status.trim().uppercase() in allowedStatuses
        }

        // Display towing requests.
        reservationsRecyclerView.adapter = towingAdapter

        towingAdapter.submit(filtered)

        reservationEmptyText.text = when (selectedTab) {

            ReservationTab.UPCOMING ->
                "Belum ada permintaan towing mendatang"

            ReservationTab.IN_PROGRESS ->
                "Tidak ada towing yang sedang berlangsung"

            ReservationTab.COMPLETED ->
                "Belum ada riwayat towing selesai"
        }

        reservationEmptyText.visibility =
            if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }


    private fun showMitraTowingAction(
        request: TowingRequestResponse
    ) {

        when (request.status.uppercase()) {

            "REQUESTED" -> {

                AlertDialog.Builder(requireContext())
                    .setTitle("Permintaan Towing")
                    .setMessage(
                        "Apakah Anda ingin menerima permintaan towing ini?"
                    )
                    .setPositiveButton("Terima") { _, _ ->
                        updateMitraTowingStatus(
                            request,
                            "ACCEPTED"
                        )
                    }
                    .setNegativeButton("Tolak") { _, _ ->
                        updateMitraTowingStatus(
                            request,
                            "REJECTED"
                        )
                    }
                    .setNeutralButton("Batal", null)
                    .show()
            }

            "ACCEPTED" -> {

                confirmMitraStatusUpdate(
                    request,
                    "DRIVER_EN_ROUTE",
                    "Kirim Driver",
                    "Konfirmasi bahwa driver sedang menuju lokasi customer?"
                )
            }

            "DRIVER_EN_ROUTE" -> {

                confirmMitraStatusUpdate(
                    request,
                    "ARRIVED",
                    "Driver Telah Tiba",
                    "Konfirmasi bahwa driver sudah sampai di lokasi?"
                )
            }

            "ARRIVED" -> {

                confirmMitraStatusUpdate(
                    request,
                    "IN_PROGRESS",
                    "Mulai Towing",
                    "Apakah proses towing sudah dimulai?"
                )
            }

            "IN_PROGRESS" -> {

                showCompleteTowingDialog(request)
            }
        }
    }


    private fun confirmMitraStatusUpdate(
        request: TowingRequestResponse,
        nextStatus: String,
        title: String,
        message: String
    ) {

        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Konfirmasi") { _, _ ->

                updateMitraTowingStatus(
                    request,
                    nextStatus
                )
            }
            .show()
    }


    private fun showCompleteTowingDialog(
        request: TowingRequestResponse
    ) {

        val priceInput = EditText(requireContext()).apply {
            hint = "Contoh: 250000"
            inputType =
                android.text.InputType.TYPE_CLASS_NUMBER or
                        android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL

            setPadding(32, 24, 32, 24)
        }

        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 8, 40, 0)

            addView(priceInput)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Selesaikan Towing")
            .setMessage("Masukkan harga akhir towing dalam Rupiah.")
            .setView(container)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Selesaikan", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val priceText =
                        priceInput.text.toString().trim()

                    val finalPrice = priceText.toDoubleOrNull()

                    if (finalPrice == null || finalPrice < 0) {

                        priceInput.error =
                            "Masukkan harga yang valid"

                        return@setOnClickListener
                    }

                    dialog.dismiss()

                    updateMitraTowingStatus(
                        request = request,
                        status = "COMPLETED",
                        finalPrice = finalPrice
                    )
                }
        }

        dialog.show()
    }


    private fun updateMitraTowingStatus(
        request: TowingRequestResponse,
        status: String,
        finalPrice: Double? = null
    ) {

        viewLifecycleOwner.lifecycleScope.launch {

            try {

                towingRepository.updateRequestStatus(
                    id = request.id,
                    status = status,
                    finalPrice = finalPrice
                )

                showMessage(
                    when (status) {

                        "ACCEPTED" ->
                            "Permintaan towing berhasil diterima"

                        "REJECTED" ->
                            "Permintaan towing berhasil ditolak"

                        "DRIVER_EN_ROUTE" ->
                            "Driver sedang menuju lokasi"

                        "ARRIVED" ->
                            "Driver telah tiba"

                        "IN_PROGRESS" ->
                            "Proses towing dimulai"

                        "COMPLETED" ->
                            "Towing berhasil diselesaikan"

                        else ->
                            "Status towing berhasil diperbarui"
                    }
                )

                loadTowingRequests()

            } catch (e: Exception) {

                showMessage(
                    "Gagal memperbarui towing: ${e.message}"
                )
            }
        }
    }



    private fun cancelTowingRequest(
        request: TowingRequestResponse
    ) {

        AlertDialog.Builder(requireContext())

            .setTitle("Batalkan Towing?")

            .setMessage(
                "Apakah kamu yakin ingin membatalkan permintaan towing ini?"
            )

            .setNegativeButton("Tidak", null)

            .setPositiveButton("Ya, Batalkan") { _, _ ->

                viewLifecycleOwner.lifecycleScope.launch {

                    try {

                        towingRepository.cancelRequest(request.id)

                        showMessage(
                            "Permintaan towing berhasil dibatalkan"
                        )

                        loadTowingRequests()

                    } catch (e: Exception) {

                        showMessage(
                            "Gagal membatalkan towing: ${e.message}"
                        )
                    }
                }
            }

            .show()
    }

    private fun showTowingDetails(
        request: TowingRequestResponse
    ) {

        val amount =
            request.finalPrice ?: request.estimatedPrice

        val priceText = amount?.let {
            "Rp ${String.format("%,.0f", it)}"
        } ?: "Belum tersedia"

        val customerInfo = if (mitraPartnerId != null) {
            """
    Customer:
    ${request.customer?.name ?: "Tidak tersedia"}

    Nomor Telepon:
    ${request.customer?.phoneNumber ?: "-"}
    """
        } else {
            ""
        }

        val message = """
    Status: ${request.status}

    $customerInfo

    Lokasi Penjemputan:
    ${request.pickupAddress}

    Tujuan:
    ${request.destinationAddress ?: "Belum ditentukan"}

    Kendaraan:
    ${request.vehicleDescription}

    Catatan:
    ${request.notes ?: "-"}

    Harga:
    $priceText

    Dibuat:
    ${request.createdAt}
""".trimIndent()

        AlertDialog.Builder(requireContext())

            .setTitle("Detail Permintaan Towing")

            .setMessage(message)

            .setPositiveButton("Tutup", null)

            .show()
    }

    // =========================================================
    // EXISTING MITRA CHAT AND RESERVATION ACTIONS
    // =========================================================

    private fun openCustomerChat(reservation: Reservation) {

        viewLifecycleOwner.lifecycleScope.launch {

            val id = reservation.conversationId
                ?: ChatRepository.openCustomer(reservation.customerId)

            if (id != null) {

                startActivity(
                    ChatActivity.newIntent(requireContext(), id)
                )

            } else {

                showMessage(
                    "Chat belum bisa dibuka. Periksa koneksi ke server."
                )
            }
        }
    }

    private fun changeStatus(
        reservation: Reservation,
        newStatus: ReservationStatus
    ) {

        viewLifecycleOwner.lifecycleScope.launch {

            if (
                ReservationRepository.mitraAction(
                    reservation.id,
                    newStatus
                )
            ) {

                showMessage(
                    when (newStatus) {

                        ReservationStatus.CONFIRMED ->
                            "Reservasi dikonfirmasi"

                        ReservationStatus.REJECTED ->
                            "Reservasi ditolak"

                        ReservationStatus.IN_PROGRESS ->
                            "Pengerjaan dimulai"

                        else ->
                            "Reservasi selesai"
                    }
                )

                refreshReservations?.invoke()

            } else {

                showMessage(
                    "Gagal memperbarui reservasi. Periksa koneksi ke server."
                )
            }
        }
    }

    private fun confirmCancel(reservation: Reservation) {

        AmSheet(
            requireContext(),
            R.drawable.am_ic_help,
            "Batalkan reservasi?",
            "Reservasi yang dibatalkan tidak bisa dipulihkan"
        )

            .row(
                reservation.workshopName,
                reservation.serviceName
            )

            .primary("Ya, Batalkan") {

                viewLifecycleOwner.lifecycleScope.launch {

                    if (ReservationRepository.cancel(reservation.id)) {

                        showMessage("Reservasi dibatalkan")

                        refreshReservations?.invoke()

                    } else {

                        showMessage(
                            "Reservasi tidak bisa dibatalkan"
                        )
                    }
                }
            }

            .secondary("Tidak")

            .show()
    }

    // =========================================================
    // REVIEW DIALOG
    // =========================================================

    private fun showReviewDialog(reservation: Reservation) {

        if (reservation.status != ReservationStatus.COMPLETED) {
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {

            val existing =
                ReviewRepository.getBookingReview(reservation.id)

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
                text =
                    "Bagaimana pengalaman Anda di ${reservation.workshopName}?"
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

                        val comment =
                            commentInput.text.toString().trim()

                        if (rating !in 1..5) {

                            Toast.makeText(
                                context,
                                "Pilih rating dari 1 sampai 5",
                                Toast.LENGTH_SHORT
                            ).show()

                            return@setOnClickListener
                        }

                        dialog.getButton(
                            AlertDialog.BUTTON_POSITIVE
                        ).isEnabled = false

                        viewLifecycleOwner.lifecycleScope.launch {

                            val result =
                                ReviewRepository.submitReview(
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

                                dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                                ).isEnabled = true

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

    // =========================================================
    // LIFECYCLE
    // =========================================================

    override fun onSaveInstanceState(outState: Bundle) {

        super.onSaveInstanceState(outState)

        outState.putString(KEY_TAB, selectedTab.name)

        outState.putString(KEY_TYPE, selectedType.name)
    }

    override fun onResume() {

        super.onResume()

        if (selectedType == ReservationType.TOWING) {
            if (view != null) {
                loadTowingRequests()
            }
        } else {
            refreshReservations?.invoke()
        }
    }

    private fun showMessage(message: String) {

        if (!isAdded) return

        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    // =========================================================
    // COMPANION OBJECT
    // =========================================================

    companion object {

        private const val KEY_TAB = "selected_tab"
        private const val KEY_TYPE = "selected_type"

        private const val POLL_INTERVAL_MS = 8000L

        private const val ARG_TAB = "initial_tab"
        private const val ARG_PARTNER_ID = "partner_id"

        fun newInstance(tab: String?): ReservasiFragment {

            return ReservasiFragment().apply {

                arguments = Bundle().apply {
                    putString(ARG_TAB, tab)
                }
            }
        }

        fun newMitraInstance(
            partnerId: String
        ): ReservasiFragment {

            return ReservasiFragment().apply {

                arguments = Bundle().apply {
                    putString(ARG_PARTNER_ID, partnerId)
                }
            }
        }
    }
}
