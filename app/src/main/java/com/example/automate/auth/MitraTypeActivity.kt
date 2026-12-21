package com.example.automate.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.automate.R

class MitraTypeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mitra_type)

        findViewById<View>(R.id.btnWorkshop).setOnClickListener {
            openMitraLogin("WORKSHOP")
        }

        findViewById<View>(R.id.btnTowing).setOnClickListener {
            openMitraLogin("TOWING")
        }
    }

    private fun openMitraLogin(type: String) {
        val intent = Intent(
            this@MitraTypeActivity,
            MitraLoginActivity::class.java
        ).apply {
            putExtra("mitra_type", type)
        }

        startActivity(intent)
    }
}