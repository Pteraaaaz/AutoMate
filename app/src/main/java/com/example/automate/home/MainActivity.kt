package com.example.automate.home

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.automate.chat.ChatRepository
import com.example.automate.reservation.ReservationRepository
import com.example.automate.R
import com.example.automate.chat.PesanFragment
import com.example.automate.reservation.ReservasiFragment
import com.example.automate.fragments.TowingFragment
import com.example.automate.fragments.WorkshopFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        bottomNavigation = findViewById(R.id.bottomNavigation)

        handleNavigationIntent(intent)

        updateMessageBadge()

        // Show Home Fragment when app first opens
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        // Handle Bottom Navigation
        bottomNavigation.setOnItemSelectedListener { item ->

            val selectedFragment: Fragment = when (item.itemId) {

                R.id.nav_home -> HomeFragment()

                R.id.nav_workshop -> WorkshopFragment()

                R.id.nav_reservation -> ReservasiFragment()

                R.id.nav_message -> PesanFragment()

                R.id.nav_towing -> TowingFragment()

                else -> HomeFragment()
            }

            loadFragment(selectedFragment)

            true
        }
    }

    override fun onResume() {
        super.onResume()
        updateMessageBadge()

        // Ambil jumlah pesan belum dibaca terbaru dari server
        lifecycleScope.launch {
            if (ChatRepository.refreshConversations()) updateMessageBadge()
            ReservationRepository.refresh()
        }
    }

    // Update unread message badge
    fun updateMessageBadge() {
        val unread = ChatRepository.totalUnread()

        if (unread > 0) {
            bottomNavigation.getOrCreateBadge(R.id.nav_message).number = unread
        } else {
            bottomNavigation.removeBadge(R.id.nav_message)
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun handleNavigationIntent(intent: Intent?) {
        if (intent?.getBooleanExtra("open_reservation", false) == true) {

            val tab = intent.getStringExtra("reservation_tab")

            bottomNavigation.selectedItemId = R.id.nav_reservation

            supportFragmentManager.beginTransaction()
                .replace(
                    R.id.fragmentContainer,
                    ReservasiFragment.newInstance(tab)
                )
                .commit()

            intent.removeExtra("open_reservation")
            intent.removeExtra("reservation_tab")
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNavigationIntent(intent)
    }
}