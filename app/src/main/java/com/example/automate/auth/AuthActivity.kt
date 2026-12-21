package com.example.automate.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.ViewModelProvider
import com.example.automate.R
import com.example.automate.core.SessionManager
import com.example.automate.data.model.AuthResponse
import com.example.automate.home.MainActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.automate.data.api.ApiClient

class AuthActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.initialize(applicationContext)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_auth)

        if (SessionManager(this).isLoggedIn()) {
            openMainActivity()
            return
        }

        supportFragmentManager.registerFragmentLifecycleCallbacks(
            object : FragmentManager.FragmentLifecycleCallbacks() {
                override fun onFragmentResumed(
                    fm: FragmentManager,
                    fragment: Fragment
                ) {
                    val header = findViewById<View>(R.id.auth_header)
                    val title =
                        findViewById<android.widget.TextView>(
                            R.id.auth_header_title
                        )

                    header.visibility =
                        if (fragment is WelcomeFragment) View.GONE
                        else View.VISIBLE

                    title.text = when (fragment) {
                        is LoginFragment -> "Login"
                        is RegisterFragment -> "Register"
                        is OtpFragment -> "Verifikasi OTP"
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
            supportFragmentManager.beginTransaction()
                .replace(R.id.auth_container, WelcomeFragment())
                .commit()
        }
    }

    fun open(fragment: Fragment) {
        currentFocus?.let {
            (
                getSystemService(INPUT_METHOD_SERVICE)
                    as android.view.inputmethod.InputMethodManager
            ).hideSoftInputFromWindow(it.windowToken, 0)
        }

        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.auth_container, fragment)
            .addToBackStack(
                when (fragment) {
                    is LoginFragment -> "login"
                    is RegisterFragment -> "register"
                    else -> "otp"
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

    /**
     * Called only after Firebase authentication and backend login succeed.
     */
    fun onAuthenticated(response: AuthResponse) {
        if (response.access_token.isBlank()) {
            message(
                "Autentikasi gagal",
                "Backend tidak mengembalikan access token yang valid."
            )
            return
        }

        SessionManager(this).saveAccessToken(response.access_token)

        // Remove temporary registration data from memory.
        ViewModelProvider(this)[RegisterDraft::class.java].apply {
            name = ""
            phone = ""
            email = ""
            password = ""
        }

        openMainActivity()
    }

    private fun openMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    /**
     * Demo-only navigation. This does not create an authenticated session.
     */
    fun completeDemo(origin: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Simulasi $origin selesai")
            .setMessage(
                "Validasi lokal berhasil. Akun dan sesi autentikasi nyata " +
                    "belum dibuat. Anda dapat melanjutkan ke pratinjau beranda."
            )
            .setNegativeButton("Tetap di sini", null)
            .setPositiveButton("Buka Beranda Demo") { _, _ ->
                openMainActivity()
            }
            .show()
    }
}
