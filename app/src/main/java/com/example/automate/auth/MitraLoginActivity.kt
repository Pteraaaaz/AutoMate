package com.example.automate.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.automate.R
import com.example.automate.core.SessionManager
import com.example.automate.core.UserRole
import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.MitraLoginRequest
import com.example.automate.mitra.MitraMainActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.io.IOException
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class MitraLoginActivity : AppCompatActivity() {

    private var mitraType: String = "WORKSHOP"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mitra_login)

        mitraType = intent.getStringExtra("mitra_type") ?: "WORKSHOP"

        val role = when (mitraType) {
            "TOWING" -> UserRole.TOWING
            else -> UserRole.WORKSHOP
        }

        findViewById<TextView>(R.id.txtMitraTitle).text =
            if (role == UserRole.TOWING) "Login Mitra Towing"
            else "Login Mitra Bengkel"

        findViewById<TextView>(R.id.txtMitraSubtitle).text =
            if (role == UserRole.TOWING) {
                "Masuk ke akun layanan towing Anda."
            } else {
                "Masuk ke akun bengkel Anda."
            }

        findViewById<View>(R.id.btnMitraLogin).setOnClickListener {
            loginAsMitra(role)
        }
    }

    private fun loginAsMitra(role: UserRole) {
        val identityBox = findViewById<TextInputLayout>(R.id.tilMitraIdentity)
        val passwordBox = findViewById<TextInputLayout>(R.id.tilMitraPassword)
        val partnerId = findViewById<TextInputEditText>(R.id.edtMitraIdentity)
            .text.toString().trim()
        val password = findViewById<TextInputEditText>(R.id.edtMitraPassword)
            .text.toString()

        // Validasi dilakukan sebelum request dikirim
        val identityError = if (partnerId.isBlank()) "Partner ID tidak boleh kosong." else null
        val passwordError = AuthValidation.passwordError(password)
        identityBox.error = identityError
        passwordBox.error = passwordError
        if (identityError != null || passwordError != null) return

        val button = findViewById<MaterialButton>(R.id.btnMitraLogin)
        button.isEnabled = false
        button.text = "Memproses..."

        lifecycleScope.launch {
            val message = try {
                val response = ApiClient.mitraApi.login(MitraLoginRequest(partnerId, password))
                val body = response.body()
                when {
                    !response.isSuccessful || body == null ->
                        readableError(response.errorBody()?.string(), "Login gagal")

                    // Jenis Mitra di layar ini harus sama dengan akun yang login
                    (body.role == "TOWING") != (role == UserRole.TOWING) ->
                        "Partner ID ini bukan akun Mitra " +
                            (if (role == UserRole.TOWING) "Towing" else "Bengkel")

                    else -> {
                        SessionManager(this@MitraLoginActivity).saveLogin(
                            role = role,
                            partnerId = body.partnerId,
                            accessToken = body.access_token
                        )
                        startActivity(
                            Intent(this@MitraLoginActivity, MitraMainActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        )
                        finish()
                        null
                    }
                }
            } catch (_: IOException) {
                "Tidak dapat terhubung ke server. Pastikan backend menyala."
            } catch (_: RuntimeException) {
                "Terjadi kesalahan. Coba lagi."
            }

            if (message != null) {
                button.isEnabled = true
                button.text = "Login"
                Toast.makeText(this@MitraLoginActivity, message, Toast.LENGTH_LONG).show()
            }
        }
    }

    // Pesan kesalahan dari Nest: {"message": "..."} atau {"message": ["...", "..."]}
    private fun readableError(raw: String?, fallback: String): String =
        try {
            when (val message = JSONObject(raw.orEmpty()).opt("message")) {
                is JSONArray -> (0 until message.length()).joinToString("\n") { message.getString(it) }
                is String -> message
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
}
