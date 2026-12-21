package com.example.automate.vehicle

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object VehicleStorage {

    private const val PREF_NAME = "automate_vehicles"
    private const val KEY_VEHICLES = "vehicles"
    private const val KEY_ACTIVE_VEHICLE = "active_vehicle"

    private const val KEY_INITIALIZED = "vehicles_initialized"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getVehicles(context: Context): MutableList<Vehicle> {
        val json = prefs(context).getString(KEY_VEHICLES, null)
            ?: return mutableListOf()

        val result = mutableListOf<Vehicle>()

        try {
            val array = JSONArray(json)

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                result.add(
                    Vehicle(
                        id = item.getString("id"),
                        brand = item.getString("brand"),
                        model = item.getString("model"),
                        year = item.getString("year"),
                        plateNumber = item.getString("plateNumber"),
                        color = item.getString("color")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return result
    }

    private fun saveVehicles(
        context: Context,
        vehicles: List<Vehicle>
    ) {
        val array = JSONArray()

        vehicles.forEach { vehicle ->
            val item = JSONObject().apply {
                put("id", vehicle.id)
                put("brand", vehicle.brand)
                put("model", vehicle.model)
                put("year", vehicle.year)
                put("plateNumber", vehicle.plateNumber)
                put("color", vehicle.color)
            }

            array.put(item)
        }

        prefs(context).edit()
            .putString(KEY_VEHICLES, array.toString())
            .apply()
    }

    // Mengganti seluruh daftar dengan data dari server; kendaraan aktif dipertahankan bila masih ada
    fun replaceAll(context: Context, vehicles: List<Vehicle>, activeId: String?) {
        saveVehicles(context, vehicles)
        val keep = activeId ?: getActiveVehicleId(context)
        setActiveVehicle(
            context,
            vehicles.firstOrNull { it.id == keep }?.id ?: vehicles.firstOrNull()?.id
        )
    }

    fun addVehicle(
        context: Context,
        vehicle: Vehicle
    ) {
        val vehicles = getVehicles(context)
        val newVehicle = vehicle.copy(id = UUID.randomUUID().toString())

        vehicles.add(newVehicle)
        saveVehicles(context, vehicles)

        if (getActiveVehicleId(context) == null) {
            setActiveVehicle(context, newVehicle.id)
        }
    }

    fun updateVehicle(
        context: Context,
        vehicle: Vehicle
    ) {
        val vehicles = getVehicles(context)
        val index = vehicles.indexOfFirst { it.id == vehicle.id }

        if (index != -1) {
            vehicles[index] = vehicle
            saveVehicles(context, vehicles)
        }
    }

    fun deleteVehicle(
        context: Context,
        vehicleId: String
    ) {
        val vehicles = getVehicles(context)
        vehicles.removeAll { it.id == vehicleId }
        saveVehicles(context, vehicles)

        if (getActiveVehicleId(context) == vehicleId) {
            setActiveVehicle(context, vehicles.firstOrNull()?.id)
        }
    }

    fun setActiveVehicle(
        context: Context,
        vehicleId: String?
    ) {
        prefs(context).edit()
            .putString(KEY_ACTIVE_VEHICLE, vehicleId)
            .apply()
    }

    fun getActiveVehicleId(context: Context): String? {
        return prefs(context).getString(KEY_ACTIVE_VEHICLE, null)
    }

    fun getActiveVehicle(context: Context): Vehicle? {
        val activeId = getActiveVehicleId(context) ?: return null

        return getVehicles(context).find {
            it.id == activeId
        }
    }

    // Akun baru dimulai tanpa kendaraan. Dulu ada kendaraan contoh (Honda HR-V, B 1824 SM)
    // yang sama untuk semua akun, sehingga bentrok dengan plat yang sudah ada di server.
    fun initialize(context: Context) {
        // Sengaja kosong; dipertahankan supaya pemanggil lama tetap jalan
    }

    // Dipanggil saat logout supaya kendaraan akun lama tidak muncul di akun berikutnya
    fun clearAll(context: Context) {
        prefs(context).edit().clear().apply()
    }
}
