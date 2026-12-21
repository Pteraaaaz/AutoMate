package com.example.automate.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.automate.R
import com.example.automate.core.UserRole

class AccountTypeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account_type)

        findViewById<View>(R.id.btnCustomer).setOnClickListener {
            // Lanjut ke Login Customer
            openCustomerLogin()
        }

        findViewById<View>(R.id.btnMitra).setOnClickListener {
            // Lanjut ke pilihan jenis Mitra
            startActivity(
                Intent(this, MitraTypeActivity::class.java)
            )
        }
    }

    private fun openCustomerLogin() {
        startActivity(
            Intent(this, AuthActivity::class.java).apply {
                putExtra("open_customer_login", true)
            }
        )
        finish()
    }
}