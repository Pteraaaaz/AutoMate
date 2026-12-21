package com.example.automate.vehicle

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object VehicleStorage {

    private const val PREF_NAME = "automate_vehicles"
    private const val KEY_VEHICLES = "vehicles"
    private const val KEY_ACTIVE_VEHICLE = "active_vehicle"
    private const val KEY_INITIALIZED = "vehicles_initialized"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    private fun migrateLegacyStorage(context: Context) {
        val preferences = prefs(context)
        val json = preferences.getString(KEY_VEHICLES, null) ?: return

        val array = try {
            JSONArray(json)
        } catch (e: Exception) {
            return
        }

        val vehicles = mutableListOf<JSONObject>()
        val oldIdMap = mutableMapOf<String, Int>()
        val usedIds = mutableSetOf<Int>()

        for (i in 0 until array.length()) {
            val item = try {
                array.getJSONObject(i)
            } catch (e: Exception) {
                continue
            }

            val existingId = item.opt("id")?.toString()?.toIntOrNull()

            if (existingId != null) {
                usedIds.add(existingId)
            }
        }

        var nextLocalId = (usedIds.filter { it < 0 }.minOrNull() ?: 0) - 1

        for (i in 0 until array.length()) {
            val item = try {
                array.getJSONObject(i)
            } catch (e: Exception) {
                continue
            }

            val oldId = item.opt("id")?.toString() ?: continue

            val numericId = oldId.toIntOrNull()
            val newId = if (numericId != null) {
                numericId
            } else {
                while (nextLocalId in usedIds && nextLocalId > Int.MIN_VALUE) {
                    nextLocalId--
                }

                if (nextLocalId == Int.MIN_VALUE && nextLocalId in usedIds) {
                    throw IllegalStateException("No available local vehicle IDs")
                }

                nextLocalId.also {
                    usedIds.add(it)
                    if (nextLocalId > Int.MIN_VALUE) {
                        nextLocalId--
                    }
                }
            }

            oldIdMap[oldId] = newId
            item.put("id", newId)
            vehicles.add(item)
        }

        val migratedArray = JSONArray()
        vehicles.forEach { migratedArray.put(it) }

        val editor = preferences.edit()
            .putString(KEY_VEHICLES, migratedArray.toString())

        val oldActiveId = preferences.getString(KEY_ACTIVE_VEHICLE, null)

        if (oldActiveId != null) {
            val migratedActiveId = oldIdMap[oldActiveId]
                ?: oldActiveId.toIntOrNull()

            editor.putString(
                KEY_ACTIVE_VEHICLE,
                migratedActiveId?.toString()
            )
        }

        editor.apply()
    }

    fun getVehicles(context: Context): MutableList<Vehicle> {
        migrateLegacyStorage(context)

        val json = prefs(context).getString(KEY_VEHICLES, null)
            ?: return mutableListOf()

        val result = mutableListOf<Vehicle>()

        val array = try {
            JSONArray(json)
        } catch (e: Exception) {
            return result
        }

        for (i in 0 until array.length()) {
            try {
                val item = array.getJSONObject(i)
                val id = item.get("id").toString().toIntOrNull() ?: continue
                val year = item.get("year").toString().toIntOrNull() ?: continue

                result.add(
                    Vehicle(
                        id = id,
                        brand = item.getString("brand"),
                        model = item.getString("model"),
                        year = year,
                        plateNumber = item.getString("plateNumber"),
                        color = item.optString("color", ""),
                        transmission = item.optString("transmission", "AUTOMATIC"),
                        fuelType = item.optString("fuelType", "GAS")
                    )
                )
            } catch (e: Exception) {
                continue
            }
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

    // Mengganti seluruh daftar dengan data dari server; kendaraan aktif dipertahankan bila masih ada

    fun replaceAll(
        context: Context,
        vehicles: List<Vehicle>,
        activeId: Int?
    ) {
        saveVehicles(context, vehicles)

        val keep = activeId ?: getActiveVehicleId(context)

        setActiveVehicle(
            context,
            vehicles.firstOrNull { it.id == keep }?.id
                ?: vehicles.firstOrNull()?.id
        )
    }

    private fun generateLocalId(vehicles: List<Vehicle>): Int {
        val smallestNegativeId = vehicles
            .map { it.id }
            .filter { it < 0 }
            .minOrNull() ?: 0

        if (smallestNegativeId == Int.MIN_VALUE) {
            throw IllegalStateException("No available local vehicle IDs")
        }

        return smallestNegativeId - 1
    }

    fun addVehicle(
        context: Context,
        vehicle: Vehicle
    ) {
        val vehicles = getVehicles(context)
        val newVehicle = vehicle.copy(
            id = generateLocalId(vehicles)
        )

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
        vehicleId: Int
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
        vehicleId: Int?
    ) {
        prefs(context).edit()
            .putString(KEY_ACTIVE_VEHICLE, vehicleId?.toString())
            .apply()
    }

    fun getActiveVehicleId(context: Context): Int? {
        return prefs(context)
            .getString(KEY_ACTIVE_VEHICLE, null)
            ?.toIntOrNull()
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
