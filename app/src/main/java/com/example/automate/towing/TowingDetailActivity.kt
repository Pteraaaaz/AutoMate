package com.example.automate.towing

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.automate.R
import com.example.automate.chat.ChatLauncher
import com.example.automate.data.repository.TowingRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class TowingDetailActivity : AppCompatActivity() {

    private val repository = TowingRepository()

    private var providerId: Int = -1
    private var towingName = "Penyedia Derek"
    private var isAvailable = false

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                getCurrentPickupLocation()
            } else {
                Toast.makeText(
                    this,
                    "Izin lokasi diperlukan untuk menentukan lokasi penjemputan.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_towing_detail)

        providerId = intent.getIntExtra("towing_id", -1)

        setupButtons()

        if (providerId == -1) {
            Toast.makeText(
                this,
                "ID penyedia derek tidak valid.",
                Toast.LENGTH_LONG
            ).show()
            finish()
            return
        }

        loadProviderDetails()
    }

    private fun loadProviderDetails() {
        lifecycleScope.launch {
            try {
                val provider = repository.getProvider(providerId)

                towingName = provider.name
                isAvailable = provider.isAvailable

                findViewById<ImageView>(R.id.imgTowingDetail)
                    .setImageResource(R.drawable.ic_towing)

                findViewById<TextView>(R.id.txtTowingDetailName)
                    .text = provider.name

                findViewById<TextView>(R.id.txtTowingDetailRating)
                    .text = provider.rating?.let {
                    "★ ${"%.1f".format(it)}"
                } ?: "Belum ada rating"

                findViewById<TextView>(R.id.txtTowingDetailDistance)
                    .text = provider.address

                val availability = findViewById<TextView>(
                    R.id.txtTowingDetailAvailability
                )

                availability.text = when {
                    !provider.isAvailable -> "● Tidak tersedia"
                    provider.isOpen24Hours -> "● Tersedia 24 Jam"
                    else -> "● Tersedia"
                }

                availability.setTextColor(
                    if (provider.isAvailable) {
                        Color.parseColor("#2E7D32")
                    } else {
                        Color.parseColor("#D32F2F")
                    }
                )

                findViewById<TextView>(R.id.txtTowingDetailETA)
                    .apply {
                        text = "Hubungi penyedia untuk estimasi kedatangan"
                    }

                val formattedPrice = NumberFormat
                    .getCurrencyInstance(Locale("id", "ID"))
                    .format(provider.startingPrice)

                findViewById<TextView>(R.id.txtTowingDetailPrice)
                    .text = "Mulai dari $formattedPrice"

                findViewById<TextView>(R.id.txtTowingDetailServices)
                    .text = provider.description
                    ?: "Layanan derek kendaraan"

                findViewById<TextView>(R.id.txtTowingReviewSummary)
                    .text = provider.rating?.let {
                    "${"%.1f".format(it)} dari 5.0"
                } ?: "Belum ada rating"

                findViewById<View>(R.id.rvTowingReviews)
                    .visibility = View.GONE

                findViewById<MaterialButton>(
                    R.id.btnCallTowingDetail
                ).apply {
                    isEnabled = provider.isAvailable
                    text = if (provider.isAvailable) {
                        "Panggil Derek"
                    } else {
                        "Tidak Tersedia"
                    }
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@TowingDetailActivity,
                    e.message ?: "Gagal memuat informasi penyedia.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun setupButtons() {
        findViewById<ImageButton>(R.id.btnBackTowingDetail)
            .setOnClickListener {
                finish()
            }

        findViewById<MaterialButton>(R.id.btnChatTowing)
            .setOnClickListener {
                if (towingName != "Penyedia Derek") {
                    ChatLauncher.open(
                        this,
                        lifecycleScope,
                        towingName,
                        kind = "TOWING",
                        showTowingForm = false
                    )
                } else {
                    Toast.makeText(
                        this,
                        "Tunggu informasi penyedia dimuat.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

        findViewById<MaterialButton>(R.id.btnCallTowingDetail)
            .setOnClickListener {
                if (isAvailable) {
                    requestLocationPermission()
                } else {
                    Toast.makeText(
                        this,
                        "Penyedia derek sedang tidak tersedia.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    private fun requestLocationPermission() {
        val permission = Manifest.permission.ACCESS_FINE_LOCATION

        if (
            ContextCompat.checkSelfPermission(
                this,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            getCurrentPickupLocation()
        } else {
            locationPermissionLauncher.launch(permission)
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentPickupLocation() {
        Toast.makeText(
            this,
            "Mendeteksi lokasi Anda...",
            Toast.LENGTH_SHORT
        ).show()

        val locationClient =
            LocationServices.getFusedLocationProviderClient(this)

        locationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            CancellationTokenSource().token
        ).addOnSuccessListener { location ->

            if (location == null) {
                Toast.makeText(
                    this,
                    "Lokasi tidak ditemukan. Aktifkan GPS dan coba lagi.",
                    Toast.LENGTH_LONG
                ).show()
                return@addOnSuccessListener
            }

            lifecycleScope.launch {
                val pickupAddress = withContext(Dispatchers.IO) {
                    try {
                        @Suppress("DEPRECATION")
                        Geocoder(
                            this@TowingDetailActivity,
                            Locale("id", "ID")
                        ).getFromLocation(
                            location.latitude,
                            location.longitude,
                            1
                        )?.firstOrNull()?.getAddressLine(0)
                    } catch (e: Exception) {
                        null
                    }
                }

                showTowingRequestForm(
                    pickupAddress = pickupAddress
                        ?: "Lokasi saat ini",
                    pickupLatitude = location.latitude,
                    pickupLongitude = location.longitude
                )
            }

        }.addOnFailureListener {
            Toast.makeText(
                this,
                "Gagal mendapatkan lokasi: ${it.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun showTowingRequestForm(
        pickupAddress: String,
        pickupLatitude: Double,
        pickupLongitude: Double
    ) {
        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 16, 48, 8)
        }

        val pickupInput = EditText(this).apply {
            hint = "Lokasi penjemputan"
            setText(pickupAddress)
            isEnabled = false
        }

        val destinationInput = EditText(this).apply {
            hint = "Masukkan alamat tujuan"
            maxLines = 2
        }

        val vehicleInput = EditText(this).apply {
            hint = "Jenis kendaraan (contoh: Toyota Avanza hitam)"
        }

        val notesInput = EditText(this).apply {
            hint = "Catatan tambahan (opsional)"
            maxLines = 3
            isSingleLine = false
        }

        container.addView(pickupInput)
        container.addView(destinationInput)
        container.addView(vehicleInput)
        container.addView(notesInput)

        MaterialAlertDialogBuilder(this)
            .setTitle("Permintaan Derek")
            .setMessage(
                "Lokasi penjemputan diambil secara otomatis dari lokasi Anda saat ini."
            )
            .setView(container)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Kirim Permintaan", null)
            .create()
            .apply {
                setOnShowListener {
                    getButton(
                        android.app.AlertDialog.BUTTON_POSITIVE
                    ).setOnClickListener {

                        val destination =
                            destinationInput.text.toString().trim()

                        val vehicle =
                            vehicleInput.text.toString().trim()

                        if (destination.isBlank() || vehicle.isBlank()) {
                            Toast.makeText(
                                this@TowingDetailActivity,
                                "Lengkapi alamat tujuan dan kendaraan.",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@setOnClickListener
                        }

                        getButton(
                            android.app.AlertDialog.BUTTON_POSITIVE
                        ).isEnabled = false

                        lifecycleScope.launch {
                            try {
                                val destinationLocation =
                                    withContext(Dispatchers.IO) {
                                        @Suppress("DEPRECATION")
                                        Geocoder(
                                            this@TowingDetailActivity,
                                            Locale("id", "ID")
                                        ).getFromLocationName(
                                            destination,
                                            1
                                        )?.firstOrNull()
                                    }

                                if (destinationLocation == null) {
                                    Toast.makeText(
                                        this@TowingDetailActivity,
                                        "Alamat tujuan tidak ditemukan. Coba masukkan alamat yang lebih lengkap.",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    getButton(
                                        android.app.AlertDialog.BUTTON_POSITIVE
                                    ).isEnabled = true

                                    return@launch
                                }

                                submitTowingRequest(
                                    pickupAddress = pickupAddress,
                                    pickupLatitude = pickupLatitude,
                                    pickupLongitude = pickupLongitude,
                                    destinationAddress = destination,
                                    destinationLatitude =
                                        destinationLocation.latitude,
                                    destinationLongitude =
                                        destinationLocation.longitude,
                                    vehicleDescription = vehicle,
                                    notes = notesInput.text.toString().trim()
                                )

                                dismiss()

                            } catch (e: Exception) {
                                Toast.makeText(
                                    this@TowingDetailActivity,
                                    "Gagal menentukan alamat tujuan: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()

                                getButton(
                                    android.app.AlertDialog.BUTTON_POSITIVE
                                ).isEnabled = true
                            }
                        }
                    }
                }

                show()
            }
    }

    private fun submitTowingRequest(
        pickupAddress: String,
        pickupLatitude: Double,
        pickupLongitude: Double,
        destinationAddress: String,
        destinationLatitude: Double,
        destinationLongitude: Double,
        vehicleDescription: String,
        notes: String
    ) {
        lifecycleScope.launch {
            try {
                val request = com.example.automate.data.model.CreateTowingRequestDto(
                    towingProviderId = providerId,
                    pickupAddress = pickupAddress,
                    pickupLatitude = pickupLatitude,
                    pickupLongitude = pickupLongitude,
                    destinationAddress = destinationAddress,
                    destinationLatitude = destinationLatitude,
                    destinationLongitude = destinationLongitude,
                    vehicleDescription = vehicleDescription,
                    notes = notes.ifBlank { null }
                )

                val result = repository.createRequest(request)

                MaterialAlertDialogBuilder(this@TowingDetailActivity)
                    .setTitle("Permintaan Berhasil")
                    .setMessage(
                        "Permintaan derek berhasil dikirim!\n\n" +
                                "Nomor permintaan: ${result.id}\n" +
                                "Status: ${result.status}"
                    )
                    .setPositiveButton("OK", null)
                    .show()

            } catch (e: Exception) {
                Toast.makeText(
                    this@TowingDetailActivity,
                    e.message ?: "Gagal mengirim permintaan derek.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
