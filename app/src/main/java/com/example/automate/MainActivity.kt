
package com.example.automate

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.automate.fragments.HomeFragment
import com.example.automate.fragments.PesanFragment
import com.example.automate.fragments.ReservasiFragment
import com.example.automate.fragments.TowingFragment
import com.example.automate.fragments.WorkshopFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        bottomNavigation = findViewById(R.id.bottomNavigation)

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
}
