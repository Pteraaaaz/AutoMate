package com.example.automate

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BookingActivity : AppCompatActivity() {

    private lateinit var edtWorkshop: TextInputEditText
    private lateinit var actVehicle: AutoCompleteTextView
    private lateinit var actService: AutoCompleteTextView
    private lateinit var edtDate: TextInputEditText
    private lateinit var edtTime: TextInputEditText
    private lateinit var edtNotes: TextInputEditText

    private var selectedVehicle: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        initializeViews()
        setupWorkshop()
        setupVehicleDropdown()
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

        // Ambil kendaraan aktif
        val activeVehicleId = VehicleStorage.getActiveVehicleId(this)

        val activePosition = vehicles.indexOfFirst {
            it.id == activeVehicleId
        }

        // Tampilkan kendaraan aktif
        if (activePosition != -1) {
            actVehicle.setText(
                vehicleNames[activePosition],
                false
            )
        } else if (vehicles.isNotEmpty()) {
            actVehicle.setText(vehicleNames.first(), false)
        }

        // Jika pengguna mengganti kendaraan
        actVehicle.setOnItemClickListener { _, _, position, _ ->

            val selectedVehicle = vehicles[position]

            // Jadikan kendaraan pilihan sebagai kendaraan aktif
            VehicleStorage.setActiveVehicle(
                this,
                selectedVehicle.id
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
        val vehicle = actVehicle.text.toString().trim()
        val service = actService.text.toString().trim()
        val date = edtDate.text.toString().trim()
        val time = edtTime.text.toString().trim()
        val notes = edtNotes.text.toString().trim()

        when {
            vehicle.isEmpty() -> {
                actVehicle.error = "Pilih kendaraan terlebih dahulu"
            }

            service.isEmpty() -> {
                actService.error = "Pilih jenis servis"
            }

            date.isEmpty() -> {
                edtDate.error = "Pilih tanggal servis"
            }

            time.isEmpty() -> {
                edtTime.error = "Pilih waktu servis"
            }

            else -> {
                Toast.makeText(
                    this,
                    "Pemesanan servis berhasil dikonfirmasi!",
                    Toast.LENGTH_LONG
                ).show()

                finish()
            }
        }
    }
}
