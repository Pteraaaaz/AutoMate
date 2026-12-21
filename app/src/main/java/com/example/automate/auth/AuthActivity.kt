package com.example.automate.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.automate.R
import com.example.automate.core.SessionManager
import com.example.automate.core.UserRole
import com.example.automate.data.api.ApiClient
import com.example.automate.data.model.AuthResponse
import com.example.automate.home.MainActivity
import com.example.automate.mitra.MitraMainActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AuthActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.initialize(applicationContext)
        sessionManager = SessionManager(applicationContext)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_auth)

        if (sessionManager.isLoggedIn()) {
            openDashboard(sessionManager.getUserRole())
            return
        }

        supportFragmentManager.registerFragmentLifecycleCallbacks(
            object : FragmentManager.FragmentLifecycleCallbacks() {
                override fun onFragmentResumed(
                    fm: FragmentManager,
                    f: Fragment
                ) {
                    val header = findViewById<View>(R.id.auth_header)
                    val title = findViewById<TextView>(R.id.auth_header_title)

                    header.visibility = if (f is WelcomeFragment) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }

                    title.text = when (f) {
                        is LoginFragment -> "Login"
                        is RegisterFragment -> "Register"
                        else -> "AutoMate"
                    }
                }
            },
            false
        )

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.auth_root)
        ) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            val ime = insets.getInsets(
                WindowInsetsCompat.Type.ime()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                maxOf(bars.bottom, ime.bottom)
            )

            insets
        }

        findViewById<View>(R.id.auth_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        if (savedInstanceState == null) {
            val openLogin = intent.getBooleanExtra(
                "open_customer_login",
                false
            )

            val fragment = if (openLogin) {
                LoginFragment()
            } else {
                WelcomeFragment()
            }

            supportFragmentManager.beginTransaction()
                .replace(R.id.auth_container, fragment)
                .commit()
        }
    }

    fun open(fragment: Fragment) {
        currentFocus?.let {
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                .hideSoftInputFromWindow(it.windowToken, 0)
        }

        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.auth_container, fragment)
            .addToBackStack(
                when (fragment) {
                    is LoginFragment -> "login"
                    is RegisterFragment -> "register"
                    else -> "navigation"
                }
            )
            .commit()
    }

    fun login() {
        if (!supportFragmentManager.popBackStackImmediate("login", 0)) {
            supportFragmentManager.popBackStackImmediate(
                null,
                FragmentManager.POP_BACK_STACK_INCLUSIVE
            )
            open(LoginFragment())
        }
    }

    fun message(title: String, body: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(body)
            .setPositiveButton("Mengerti", null)
            .show()
    }

    fun onAuthenticated(response: AuthResponse) {
        val role = try {
            UserRole.valueOf(response.role)
        } catch (exception: IllegalArgumentException) {
            message(
                "Login Gagal",
                "Backend mengembalikan role akun yang tidak dikenali."
            )
            return
        }

        sessionManager.saveSession(
            accessToken = response.access_token,
            role = role
        )

        openDashboard(role)
    }

    fun completeDemo(
        origin: String,
        role: UserRole = UserRole.CUSTOMER
    ) {
        message(
            "Demo Tidak Tersedia",
            "Autentikasi demo telah dinonaktifkan. " +
                "Silakan gunakan akun yang terdaftar melalui backend."
        )
    }

    // Login berhasil di backend: simpan token lalu buka beranda Customer
//    fun onAuthenticated(response: AuthResponse) {
//        SessionManager(this).saveLogin(
//            role = UserRole.CUSTOMER,
//            accessToken = response.access_token
//        )
//        openDashboard(UserRole.CUSTOMER)
//    }

    private fun openDashboard(role: UserRole) {
        val destination = when (role) {
            UserRole.CUSTOMER -> MainActivity::class.java
            UserRole.WORKSHOP,
            UserRole.TOWING -> MitraMainActivity::class.java
        }

        startActivity(Intent(this, destination))
        finish()
    }
}
