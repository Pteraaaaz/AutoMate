package com.example.automate.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.automate.R

/** Welcome screen uses the existing auth host and preserves the two entry routes. */
class WelcomeFragment : Fragment(R.layout.fragment_welcome) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val host = requireActivity() as AuthActivity
        view.findViewById<View>(R.id.welcome_login).setOnClickListener {
            startActivity(
                Intent(requireContext(), AccountTypeActivity::class.java)
            )
        }
        view.findViewById<View>(R.id.welcome_register).setOnClickListener { host.open(RegisterFragment()) }
    }
}
