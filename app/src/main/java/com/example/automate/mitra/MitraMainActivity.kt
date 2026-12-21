package com.example.automate.mitra

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.automate.R
import com.example.automate.chat.PesanFragment
import com.example.automate.core.SessionManager
import com.example.automate.reservation.ReservasiFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MitraMainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    private lateinit var partnerId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_mitra_main)

        val sessionManager = SessionManager(this)

        partnerId = sessionManager.getPartnerId()
            ?: run {
                sessionManager.logout()
                finish()
                return
            }

        bottomNavigation = findViewById(R.id.mitraBottomNavigation)

        if (savedInstanceState == null) {
            loadFragment(PesanFragment.newMitraInstance(partnerId))
        }

        bottomNavigation.setOnItemSelectedListener { item ->

            val selectedFragment: Fragment = when (item.itemId) {
                R.id.nav_mitra_chat ->
                    PesanFragment.newMitraInstance(partnerId)

                R.id.nav_mitra_reservation ->
                    ReservasiFragment.newMitraInstance(partnerId)

                else -> PesanFragment.newMitraInstance(partnerId)
            }

            loadFragment(selectedFragment)
            true
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.mitraFragmentContainer, fragment)
            .commit()
    }
}