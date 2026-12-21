package com.example.automate.profile

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.automate.R
import com.example.automate.auth.AuthActivity
import com.example.automate.core.SessionManager
import com.example.automate.data.repository.ProfileRepository
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var imgProfile: ImageView

    private val profileRepository = ProfileRepository()

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let {
                try {
                    contentResolver.takePersistableUriPermission(
                        it,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )

                    ProfileStorage.saveProfileImage(this, it)
                    imgProfile.setImageURI(it)

                } catch (e: SecurityException) {
                    e.printStackTrace()
                    Toast.makeText(
                        this,
                        "Gagal mengakses foto profil",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        // Profile photo remains locally stored.
        imgProfile = findViewById(R.id.imgProfile)

        ProfileStorage.getProfileImage(this)?.let {
            imgProfile.setImageURI(it)
        }

        findViewById<TextView>(R.id.btnEditPhoto).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        // Load profile from the backend.
        loadProfileData()

        // Profile editing is temporarily disabled.
        findViewById<MaterialButton>(R.id.btnEditProfile).apply {
            isEnabled = false
            text = "Edit Profil (Belum Tersedia)"
        }

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<MaterialButton>(R.id.btnLogout)
            .setOnClickListener {
                confirmLogout()
            }
    }

    private fun loadProfileData() {
        findViewById<TextView>(R.id.txtProfileName).text = "Memuat..."
        findViewById<TextView>(R.id.txtFullName).text = "Memuat..."
        findViewById<TextView>(R.id.txtEmail).text = "Memuat..."
        findViewById<TextView>(R.id.txtPhone).text = "Memuat..."

        lifecycleScope.launch {
            try {
                val profile = profileRepository.getProfile()

                findViewById<TextView>(R.id.txtProfileName).text =
                    profile.name

                findViewById<TextView>(R.id.txtFullName).text =
                    profile.name

                findViewById<TextView>(R.id.txtEmail).text =
                    profile.email

                findViewById<TextView>(R.id.txtPhone).text =
                    profile.phoneNumber?.takeIf { it.isNotBlank() }
                        ?: "Belum diatur"

            } catch (e: Exception) {
                findViewById<TextView>(R.id.txtProfileName).text =
                    "Gagal memuat profil"

                findViewById<TextView>(R.id.txtFullName).text =
                    "Tidak tersedia"

                findViewById<TextView>(R.id.txtEmail).text =
                    "Tidak tersedia"

                findViewById<TextView>(R.id.txtPhone).text =
                    "Tidak tersedia"

                Toast.makeText(
                    this@ProfileActivity,
                    "Gagal mengambil data profil. Periksa koneksi dan sesi login.",
                    Toast.LENGTH_LONG
                ).show()

                e.printStackTrace()
            }
        }
    }

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin keluar dari akun?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Logout") { _, _ ->

                // Clear backend JWT session.
                SessionManager(this).logout()

                // Clear Firebase authentication session.
                FirebaseAuth.getInstance().signOut()

                val intent = Intent(
                    this,
                    AuthActivity::class.java
                ).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                }

                startActivity(intent)
                finish()
            }
            .show()
    }
}
