
package com.example.automate.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.automate.R
import com.example.automate.core.MitraAccountRepository
import com.example.automate.core.SessionManager
import com.example.automate.core.UserRole
import com.example.automate.mitra.MitraMainActivity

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
        val partnerId = findViewById<EditText>(
            R.id.edtMitraIdentity
        ).text.toString().trim()

        if (partnerId.isBlank()) {
            Toast.makeText(
                this,
                "Masukkan Partner ID",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val account = MitraAccountRepository.getById(partnerId)

        if (account == null || account.role != role) {
            Toast.makeText(
                this,
                "Partner ID tidak ditemukan untuk jenis Mitra ini",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        SessionManager(this).saveLogin(
            role = account.role,
            partnerId = account.partnerId
        )

        startActivity(Intent(this, MitraMainActivity::class.java))
        finish()
    }
}
