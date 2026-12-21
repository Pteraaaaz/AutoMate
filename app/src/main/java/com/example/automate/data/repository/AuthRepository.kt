
package com.example.automate.data.repository

import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.AuthResponse
import com.example.automate.data.model.LoginRequest
import com.example.automate.data.model.RegisterRequest
<<<<<<< HEAD
import java.io.IOException
import org.json.JSONArray
import org.json.JSONObject
=======
>>>>>>> b2440549ab7169251f2fdcbe740cbbf1094918cc

class AuthRepository {

    suspend fun register(
        name: String,
        email: String,
        password: String,
        phoneNumber: String
    ) {
        val response = ApiClient.authApi.register(
            RegisterRequest(
                name = name,
                email = email,
                password = password,
                phoneNumber = phoneNumber
            )
        )

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Registration failed: ${response.code()}"
            )
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): AuthResponse {
<<<<<<< HEAD

        val response = try {
            ApiClient.authApi.loginWithEmail(
                LoginRequest(
                    email = email,
                    password = password
                )
=======
        val response = ApiClient.authApi.loginWithEmail(
            LoginRequest(
                email = email,
                password = password
>>>>>>> b2440549ab7169251f2fdcbe740cbbf1094918cc
            )
        } catch (exception: IOException) {
            throw Exception(NETWORK_ERROR)
        }

        if (!response.isSuccessful) {
            throw Exception(
                readableError(response.errorBody()?.string(), "Email atau kata sandi salah.")
            )
        }

        return response.body()
            ?: throw Exception("Respons login kosong dari server.")
    }
<<<<<<< HEAD

    // Mendaftarkan akun baru ke backend (tanpa OTP)
    suspend fun register(
        name: String,
        email: String,
        password: String,
        phoneNumber: String
    ) {
        val response = try {
            ApiClient.authApi.register(
                RegisterRequest(
                    name = name,
                    email = email,
                    password = password,
                    phoneNumber = phoneNumber
                )
            )
        } catch (exception: IOException) {
            throw Exception(NETWORK_ERROR)
        }

        if (!response.isSuccessful) {
            throw Exception(
                readableError(response.errorBody()?.string(), "Pendaftaran gagal.")
            )
        }
    }

    // Backend membalas JSON {"message": "..."}; ambil teksnya saja
    private fun readableError(body: String?, fallback: String): String {
        if (body.isNullOrBlank()) return fallback

        return try {
            val message = JSONObject(body).opt("message")
            when (message) {
                is JSONArray -> (0 until message.length()).joinToString("\n") { message.getString(it) }
                is String -> message
                else -> fallback
            }
        } catch (exception: Exception) {
            fallback
        }
    }

    private companion object {
        const val NETWORK_ERROR =
            "Tidak dapat terhubung ke server. Pastikan backend menyala dan alamat di ApiClient.kt sudah benar."
    }
=======
>>>>>>> b2440549ab7169251f2fdcbe740cbbf1094918cc
}
