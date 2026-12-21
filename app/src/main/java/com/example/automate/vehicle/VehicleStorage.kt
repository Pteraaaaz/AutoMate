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
                val year = item.get("year").toString().toIntOrNull()
                    ?: continue

                result.add(
                    Vehicle(
                        id = item.getString("id"),
                        brand = item.getString("brand"),
                        model = item.getString("model"),
                        year = year,
                        plateNumber = item.getString("plateNumber"),
                        color = item.optString("color", ""),
                        transmission = item.optString("transmission", "AUTOMATIC"),
                        fuelType = item.optString("fuelType", "GAS")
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
                put("transmission", vehicle.transmission)
                put("fuelType", vehicle.fuelType)
            }

            array.put(item)
        }

        prefs(context).edit()
            .putString(KEY_VEHICLES, array.toString())
            .apply()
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

    fun initialize(context: Context) {
        val preferences = prefs(context)

        if (!preferences.getBoolean(KEY_INITIALIZED, false)) {
            if (getVehicles(context).isEmpty()) {
                addVehicle(
                    context,
                    Vehicle(
                        id = "",
                        brand = "Honda",
                        model = "HR-V",
                        year = 2022,
                        plateNumber = "B 1824 SM",
                        color = "Putih Mutiara",
                        transmission = "AUTOMATIC",
                        fuelType = "GAS"
                    )
                )
            }

            preferences.edit()
                .putBoolean(KEY_INITIALIZED, true)
                .apply()
        }
    }
}
