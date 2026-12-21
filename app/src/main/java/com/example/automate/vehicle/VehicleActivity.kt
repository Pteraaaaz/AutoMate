package com.example.automate.vehicle

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.automate.R
import com.example.automate.adapters.VehicleAdapter
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import android.widget.ArrayAdapter
import android.widget.Spinner

class VehicleActivity : AppCompatActivity() {

    private lateinit var rvVehicles: RecyclerView
    private lateinit var vehicleAdapter: VehicleAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vehicle)

        VehicleStorage.initialize(this)

        rvVehicles = findViewById(R.id.rvVehicles)

        vehicleAdapter = VehicleAdapter(
            onSelect = { vehicle ->
                selectVehicle(vehicle)
            },
            onEdit = { vehicle ->
                showVehicleDialog(vehicle)
            },
            onDelete = { vehicle ->
                confirmDelete(vehicle)
            }
        )

        rvVehicles.layoutManager = LinearLayoutManager(this)
        rvVehicles.adapter = vehicleAdapter

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnAddVehicle).setOnClickListener {
            showVehicleDialog(null)
        }

        sortVehiclesByActive()

        // Tarik ke bawah untuk memuat ulang dari server
        findViewById<SwipeRefreshLayout>(R.id.swipeRefresh).apply {
            setColorSchemeResources(R.color.am_orange)
            setOnRefreshListener {
                lifecycleScope.launch {
                    if (VehicleSync.pull(this@VehicleActivity)) sortVehiclesByActive()
                    isRefreshing = false
                }
            }
        }

        // Samakan dengan data di server
        lifecycleScope.launch {
            if (VehicleSync.pull(this@VehicleActivity)) sortVehiclesByActive()
        }
    }

    private fun refreshVehicles() {
        val vehicles = VehicleStorage.getVehicles(this)
        val activeId = VehicleStorage.getActiveVehicleId(this)

        vehicleAdapter.submitList(vehicles, activeId)
    }

    private fun selectVehicle(vehicle: Vehicle) {
        VehicleStorage.setActiveVehicle(this, vehicle.id)

        // Hanya memperbarui status aktif, urutan tetap
        vehicleAdapter.updateActiveVehicle(vehicle.id)

        Toast.makeText(
            this,
            "${vehicle.getDisplayName()} dipilih sebagai kendaraan aktif",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun showVehicleDialog(vehicle: Vehicle?) {
        val isEdit = vehicle != null

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (20 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)
        }

        fun createInput(hintText: String, value: String = ""): EditText {
            return EditText(this).apply {
                hint = hintText
                setText(value)
                textSize = 14f
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }.also {
                container.addView(it)
            }
        }

        fun createSpinner(options: Array<String>, selected: String): Spinner {
            val spinner = Spinner(this)
            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                options
            )

            adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spinner.adapter = adapter
            spinner.setSelection(options.indexOf(selected).coerceAtLeast(0))

            container.addView(spinner)
            return spinner
        }

        val transmissionOptions = arrayOf("MANUAL", "AUTOMATIC")
        val fuelOptions = arrayOf("GAS", "DIESEL", "ELECTRIC", "HYBRID")

        val edtBrand = createInput("Merek kendaraan", vehicle?.brand ?: "")
        val edtModel = createInput("Model kendaraan", vehicle?.model ?: "")
        val edtYear = createInput(
            "Tahun kendaraan",
            vehicle?.year?.toString() ?: ""
        )
        val edtPlate = createInput("Nomor plat", vehicle?.plateNumber ?: "")
        val edtColor = createInput("Warna kendaraan", vehicle?.color ?: "")

        val spnTransmission = createSpinner(
            transmissionOptions,
            vehicle?.transmission ?: "AUTOMATIC"
        )

        val spnFuel = createSpinner(
            fuelOptions,
            vehicle?.fuelType ?: "GAS"
        )

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (isEdit) "Edit Kendaraan" else "Tambah Kendaraan")
            .setView(container)
            .setNegativeButton("Batal", null)
            .setPositiveButton(if (isEdit) "Simpan" else "Tambah", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val brand = edtBrand.text.toString().trim()
                val model = edtModel.text.toString().trim()
                val year = edtYear.text.toString().trim().toIntOrNull()
                val plate = edtPlate.text.toString().trim()
                val color = edtColor.text.toString().trim()
                val transmission = transmissionOptions[spnTransmission.selectedItemPosition]
                val fuelType = fuelOptions[spnFuel.selectedItemPosition]

                if (
                    brand.isEmpty() ||
                    model.isEmpty() ||
                    year == null ||
                    plate.isEmpty() ||
                    color.isEmpty()
                ) {
                    Toast.makeText(
                        this,
                        "Semua kolom harus diisi dengan benar",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                val currentYear = java.util.Calendar.getInstance()
                    .get(java.util.Calendar.YEAR)

                if (year !in 1900..(currentYear + 1)) {
                    edtYear.error = "Tahun kendaraan tidak valid"
                    return@setOnClickListener
                }

                if (plate.length < 3) {
                    edtPlate.error = "Nomor plat tidak valid"
                    return@setOnClickListener
                }

                val updatedVehicle = Vehicle(
                    id = vehicle?.id ?: 0,
                    brand = brand,
                    model = model,
                    year = year,
                    plateNumber = plate.uppercase(),
                    color = color,
                    transmission = transmission,
                    fuelType = fuelType
                )

                val saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                saveButton.isEnabled = false

                lifecycleScope.launch {
                    val error = if (isEdit) {
                        VehicleSync.update(this@VehicleActivity, updatedVehicle)
                    } else {
                        VehicleSync.add(this@VehicleActivity, updatedVehicle)
                    }

                    if (error != null) {
                        saveButton.isEnabled = true
                        Toast.makeText(this@VehicleActivity, error, Toast.LENGTH_LONG).show()
                        return@launch
                    }

                    sortVehiclesByActive()
                    dialog.dismiss()

                    Toast.makeText(
                        this@VehicleActivity,
                        if (isEdit) "Kendaraan berhasil diperbarui"
                        else "Kendaraan berhasil ditambahkan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        dialog.show()
    }

    private fun confirmDelete(vehicle: Vehicle) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Kendaraan")
            .setMessage(
                "Apakah Anda yakin ingin menghapus ${vehicle.getDisplayName()}?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    val error = VehicleSync.delete(this@VehicleActivity, vehicle)
                    if (error != null) {
                        Toast.makeText(this@VehicleActivity, error, Toast.LENGTH_LONG).show()
                        return@launch
                    }
                    sortVehiclesByActive()
                    Toast.makeText(
                        this@VehicleActivity,
                        "Kendaraan berhasil dihapus",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .show()
    }

    private fun sortVehiclesByActive() {
        val vehicles = VehicleStorage.getVehicles(this)
        val activeId = VehicleStorage.getActiveVehicleId(this)

        val sortedVehicles = vehicles.sortedWith(
            compareByDescending<Vehicle> { it.id == activeId }
        )

        vehicleAdapter.submitList(sortedVehicles, activeId)
    }
}
