package com.example.automate.booking

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.automate.R
import com.example.automate.vehicle.Vehicle
import com.example.automate.vehicle.VehicleStorage
import com.example.automate.home.MainActivity
import com.example.automate.reservation.ReservationRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

class BookingActivity : AppCompatActivity() {

    private lateinit var edtWorkshop: TextInputEditText
    private lateinit var actVehicle: AutoCompleteTextView
    private lateinit var actService: AutoCompleteTextView
    private lateinit var edtDate: TextInputEditText
    private lateinit var edtTime: TextInputEditText
    private lateinit var edtNotes: TextInputEditText

    private var selectedVehicle: Vehicle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        initializeViews()
        setupWorkshop()
        setupVehicleDropdown()
        // Samakan dengan kendaraan di server, lalu isi ulang pilihan
        lifecycleScope.launch {
            if (com.example.automate.vehicle.VehicleSync.pull(this@BookingActivity)) {
                setupVehicleDropdown()
            }
        }
        setupServiceDropdown()
        setupDatePicker()
        setupTimePicker()
        setupButtons()
    }

    private fun initializeViews() {
        edtWorkshop = findViewById(R.id.edtBookingWorkshop)
        actVehicle = findViewById(R.id.actBookingVehicle)
        actService = findViewById(R.id.actBookingService)
        edtDate = findViewById(R.id.edtBookingDate)
        edtTime = findViewById(R.id.edtBookingTime)
        edtNotes = findViewById(R.id.edtBookingNotes)
    }

    private fun setupWorkshop() {
        val workshopName = intent.getStringExtra("workshop_name")
            ?: "Bengkel belum dipilih"

        edtWorkshop.setText(workshopName)
    }


    private fun setupVehicleDropdown() {
        val vehicles = VehicleStorage.getVehicles(this)

        val vehicleNames = vehicles.map {
            "${it.getDisplayName()} - ${it.getDisplayDetails()}"
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            vehicleNames
        )

        actVehicle.setAdapter(adapter)

        val activeVehicleId = VehicleStorage.getActiveVehicleId(this)

        val activePosition = vehicles.indexOfFirst {
            it.id == activeVehicleId
        }

        if (activePosition != -1) {
            selectedVehicle = vehicles[activePosition]
            actVehicle.setText(vehicleNames[activePosition], false)
        } else if (vehicles.isNotEmpty()) {
            selectedVehicle = vehicles.first()
            actVehicle.setText(vehicleNames.first(), false)
        }

        actVehicle.setOnItemClickListener { _, _, position, _ ->
            selectedVehicle = vehicles[position]

            VehicleStorage.setActiveVehicle(
                this,
                selectedVehicle?.id
            )
        }
    }


    private fun setupServiceDropdown() {
        val services = listOf(
            "Servis Rutin",
            "Oli & Filter",
            "Rem & Ban",
            "AC & Listrik",
            "Body & Cat",
            "Tune Up"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            services
        )

        actService.setAdapter(adapter)
    }

    private fun setupDatePicker() {
        edtDate.setOnClickListener {
            val calendar = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    val date = Calendar.getInstance().apply {
                        set(year, month, day)
                    }

                    val formatter = SimpleDateFormat(
                        "dd MMMM yyyy",
                        Locale("id", "ID")
                    )

                    edtDate.setText(formatter.format(date.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).apply {
                datePicker.minDate = System.currentTimeMillis()
            }.show()
        }
    }

    private fun setupTimePicker() {
        edtTime.setOnClickListener {
            val calendar = Calendar.getInstance()

            TimePickerDialog(
                this,
                { _, hour, minute ->
                    val time = String.format(
                        Locale.getDefault(),
                        "%02d:%02d",
                        hour,
                        minute
                    )

                    edtTime.setText(time)
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        }
    }

    private fun setupButtons() {
        findViewById<ImageButton>(R.id.btnBackBooking)
            .setOnClickListener {
                finish()
            }

        findViewById<MaterialButton>(R.id.btnConfirmBooking)
            .setOnClickListener {
                confirmBooking()
            }
    }

    private fun confirmBooking() {
        try {
            Log.d("BOOKING_DEBUG", "Mulai confirmBooking")

            val vehicle = selectedVehicle
            val service = actService.text.toString().trim()
            val date = edtDate.text.toString().trim()
            val time = edtTime.text.toString().trim()
            val notes = edtNotes.text?.toString()?.trim().orEmpty()

            Log.d("BOOKING_DEBUG", "Notes berhasil dibaca")

            // Validasi
            if (vehicle == null) {
                actVehicle.error = "Pilih kendaraan terlebih dahulu"
                return
            }

            if (service.isEmpty()) {
                actService.error = "Pilih jenis servis"
                return
            }

            if (date.isEmpty()) {
                edtDate.error = "Pilih tanggal servis"
                return
            }

            if (time.isEmpty()) {
                edtTime.error = "Pilih waktu servis"
                return
            }

            Log.d("BOOKING_DEBUG", "Validasi berhasil")

            // Parsing tanggal
            val dateFormatter = DateTimeFormatter.ofPattern(
                "dd MMMM yyyy",
                Locale("id", "ID")
            )

            val appointmentDate = LocalDate.parse(date, dateFormatter)
            val appointmentTime = LocalTime.parse(time)

            val appointmentAt = LocalDateTime.of(
                appointmentDate,
                appointmentTime
            )

            Log.d("BOOKING_DEBUG", "Tanggal dan waktu berhasil diproses")

            // Kirim reservasi ke server
            val button = findViewById<MaterialButton>(R.id.btnConfirmBooking)
            button.isEnabled = false

            lifecycleScope.launch {
                val error = ReservationRepository.create(
                    workshopName = edtWorkshop.text.toString(),
                    serviceLabel = service,
                    brand = vehicle.brand,
                    model = vehicle.model,
                    year = vehicle.year.toString(),
                    plateNumber = vehicle.plateNumber,
                    appointmentAt = appointmentAt,
                    notes = notes
                )
                button.isEnabled = true

                if (error == null) {
                    showBookingSuccess()
                } else {
                    AlertDialog.Builder(this@BookingActivity)
                        .setTitle("Reservasi Gagal")
                        .setMessage(error)
                        .setPositiveButton("OK", null)
                        .show()
                }
            }

        } catch (e: Exception) {
            Log.e("BOOKING_DEBUG", "Booking gagal", e)

            Toast.makeText(
                this,
                "Gagal: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun showBookingSuccess() {
        Log.d("BOOKING_DEBUG", "Menampilkan dialog sukses")

        AlertDialog.Builder(this)
            .setTitle("Reservasi Berhasil!")
            .setMessage(
                "Reservasi Anda berhasil dibuat. " +
                        "Silakan lihat reservasi pada menu Reservasi."
            )
            .setCancelable(false)
            .setPositiveButton("OK") { _, _ ->
                Log.d("BOOKING_DEBUG", "Tombol OK ditekan")

                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra("open_reservation", true)
                    putExtra("reservation_tab", "UPCOMING")
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                }

                startActivity(intent)
                finish()
            }
            .show()
    }
}