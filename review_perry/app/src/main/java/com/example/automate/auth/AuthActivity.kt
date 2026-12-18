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
import com.example.automate.MainActivity
import com.example.automate.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** A separate host keeps authentication outside the main bottom navigation. */
class AuthActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_auth)
        supportFragmentManager.registerFragmentLifecycleCallbacks(object : FragmentManager.FragmentLifecycleCallbacks() {
            override fun onFragmentResumed(fm: FragmentManager, f: Fragment) {
                findViewById<View>(R.id.auth_header).visibility = if (f is WelcomeFragment) View.GONE else View.VISIBLE
            }
        }, false)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.auth_root)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            insets
        }
        findViewById<View>(R.id.auth_back).setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        findViewById<View>(R.id.auth_help).setOnClickListener {
            message("Butuh Bantuan?", "Ini adalah pratinjau frontend AutoMate. Layanan bantuan belum tersedia. Untuk mencoba OTP lokal, gunakan kode 123456.")
        }
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction().replace(R.id.auth_container, WelcomeFragment()).commit()
        }
    }

    fun open(fragment: Fragment) {
        currentFocus?.let {
            (getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager)
                .hideSoftInputFromWindow(it.windowToken, 0)
        }
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.auth_container, fragment)
            .addToBackStack(when (fragment) {
                is LoginFragment -> "login"
                is RegisterFragment -> "register"
                else -> "otp"
            }).commit()
    }

    fun login() {
        // Reuse an existing Login under Register; direct registration returns to the welcome root first.
        if (!supportFragmentManager.popBackStackImmediate("login", 0)) {
            supportFragmentManager.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
            open(LoginFragment())
        }
    }

    fun message(title: String, body: String) {
        MaterialAlertDialogBuilder(this).setTitle(title).setMessage(body)
            .setPositiveButton("Mengerti", null).show()
    }

    fun completeDemo(origin: String) {
        MaterialAlertDialogBuilder(this).setTitle("Simulasi $origin selesai")
            .setMessage("Validasi lokal berhasil. Akun dan sesi autentikasi nyata belum dibuat. Anda dapat melanjutkan ke pratinjau beranda.")
            .setNegativeButton("Tetap di sini", null)
            .setPositiveButton("Buka Beranda Demo") { _, _ ->
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }.show()
    }
}
