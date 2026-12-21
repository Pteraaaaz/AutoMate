package com.example.automate.data.repository

import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.AuthResponse
import com.example.automate.data.model.FirebaseLoginRequest
import com.example.automate.data.model.FirebaseRegisterRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.example.automate.data.model.LoginRequest
import com.example.automate.data.model.RegisterRequest
import java.io.IOException
import org.json.JSONArray
import org.json.JSONObject

class AuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private suspend fun getFirebaseIdToken(): String {
        val user = firebaseAuth.currentUser
            ?: throw IllegalStateException("No authenticated Firebase user")

        return user.getIdToken(true).await().token
            ?: throw IllegalStateException("Failed to obtain Firebase ID token")
    }

    suspend fun loginWithFirebase(): AuthResponse {
        val idToken = getFirebaseIdToken()

        val response = ApiClient.authApi.loginWithFirebase(
            FirebaseLoginRequest(idToken)
        )

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Login failed: ${response.code()}"
            )
        }

        return response.body()
            ?: throw Exception("Empty login response")
    }

    suspend fun registerWithFirebase(
        name: String,
        email: String,
        password: String
    ) {
        val idToken = getFirebaseIdToken()

        val response = ApiClient.authApi.registerWithFirebase(
            FirebaseRegisterRequest(
                name = name,
                email = email,
                password = password,
                idToken = idToken
            )
        )

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.string()
                    ?: "Registration failed: ${response.code()}"
            )
        }
    }

    private suspend fun <T> Task<T>.await(): T =
        suspendCancellableCoroutine { continuation ->
            addOnCompleteListener { task ->
                if (!continuation.isActive) return@addOnCompleteListener

                if (task.isSuccessful) {
                    continuation.resume(task.result)
                } else {
                    continuation.resumeWithException(
                        task.exception ?: Exception("Firebase operation failed")
                    )
                }
            }
        }
    
    suspend fun loginWithEmail(
        email: String,
        password: String
    ): AuthResponse {

        val response = try {
            ApiClient.authApi.loginWithEmail(
                LoginRequest(
                    email = email,
                    password = password
                )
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
}
