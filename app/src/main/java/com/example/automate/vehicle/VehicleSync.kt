package com.example.automate.vehicle

import android.content.Context
import com.example.automate.data.model.CreateCarRequest
import com.example.automate.data.repository.CarRepository
import org.json.JSONArray
import org.json.JSONObject

// Menyamakan kendaraan di HP dengan tabel Car di server.
// Server tidak menyimpan warna, jadi warna tetap disimpan di HP (dicocokkan lewat plat).
object VehicleSync {

    private val repo = CarRepository()

    private fun norm(plate: String) = plate.replace(" ", "").uppercase()

    private fun request(v: Vehicle, transmission: String, fuelType: String) = CreateCarRequest(
        brand = v.brand,
        model = v.model,
        year = v.year ,
        licensePlate = v.plateNumber,
        color = "Black",
        transmission = transmission,
        fuelType = fuelType
    )

    // Ambil daftar kendaraan dari server dan gantikan salinan di HP. true jika berhasil.
    suspend fun pull(context: Context): Boolean = try {
        val cars = repo.getMyCars()
        val local = VehicleStorage.getVehicles(context)
        val activePlate = VehicleStorage.getActiveVehicle(context)?.plateNumber?.let(::norm)

        // Kendaraan lama yang baru ada di HP dikirim ke server
        val serverPlates = cars.map { norm(it.licensePlate) }.toSet()
        var all = cars
        local.filter {
            norm(it.plateNumber) !in serverPlates
        }
            .forEach { v ->
                runCatching { repo.createCar(request(v, "AUTOMATIC", "GAS")) }
                    .getOrNull()?.let { all = all + it }
            }

        val colorByPlate = local.associate { norm(it.plateNumber) to it.color }
        val list = all.map {
            Vehicle(
                id = it.id,
                brand = it.brand,
                model = it.model,
                year = it.year,
                plateNumber = it.licensePlate,
                color = colorByPlate[norm(it.licensePlate)] ?: "-",
                transmission = it.transmission,
                fuelType = it.fuelType
            )
        }
        VehicleStorage.replaceAll(
            context,
            list,
            activePlate?.let { p ->
                list.firstOrNull { norm(it.plateNumber) == p }?.id?.toString()
            }
        )
        true
    } catch (_: Exception) {
        false
    }

    // Hasil: null jika berhasil, atau pesan kesalahan
    suspend fun add(context: Context, vehicle: Vehicle): String? = try {
        repo.createCar(request(vehicle, "AUTOMATIC", "GAS"))
        VehicleStorage.addVehicle(context, vehicle)
        pull(context)
        null
    } catch (e: Exception) {
        readable(e)
    }

    suspend fun update(context: Context, vehicle: Vehicle): String? = try {
        val id = vehicle.id
        if (id <= 0) {
            repo.createCar(request(vehicle, "AUTOMATIC", "GAS"))
        } else {
            // Pertahankan jenis transmisi dan bahan bakar yang sudah tersimpan di server
            val existing = repo.getMyCars().firstOrNull { it.id == id }
            repo.updateCar(
                id,
                request(vehicle, existing?.transmission ?: "AUTOMATIC", existing?.fuelType ?: "GAS")
            )
        }
        VehicleStorage.updateVehicle(context, vehicle)
        pull(context)
        null
    } catch (e: Exception) {
        readable(e)
    }

    suspend fun delete(context: Context, vehicle: Vehicle): String? = try {
        if (vehicle.id > 0) {
            repo.deleteCar(vehicle.id)
        }
        VehicleStorage.deleteVehicle(context, vehicle.id)
        null
    } catch (e: Exception) {
        readable(e)
    }

    // Pesan kesalahan dari Nest: {"message": "..."} atau {"message": ["...", "..."]}
    private fun readable(e: Exception): String =
        try {
            when (val message = JSONObject(e.message.orEmpty()).opt("message")) {
                is JSONArray -> (0 until message.length()).joinToString("\n") { message.getString(it) }
                is String -> message
                else -> FALLBACK
            }
        } catch (_: Exception) {
            FALLBACK
        }

    private const val FALLBACK = "Gagal menyimpan ke server. Periksa koneksi dan coba lagi."
}
