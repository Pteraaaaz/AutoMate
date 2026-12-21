package com.example.automate.profile

import android.text.InputType
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import com.example.automate.data.model.UserProfileResponse
import com.example.automate.data.model.UpdateProfileRequest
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
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var imgProfile: ImageView

    private val profileRepository = ProfileRepository()
    private var currentProfile: UserProfileResponse? = null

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
        findViewById<MaterialButton>(R.id.btnEditProfile)
            .setOnClickListener {
                currentProfile?.let { profile ->
                    showEditProfileDialog(profile)
                } ?: Toast.makeText(
                    this,
                    "Data profil belum tersedia",
                    Toast.LENGTH_SHORT
                ).show()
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
                currentProfile = profile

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


    private fun showEditProfileDialog(profile: UserProfileResponse) {

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 16, 48, 0)
        }

        val nameInput = EditText(this).apply {
            hint = "Nama lengkap"
            setText(profile.name)
            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_CAP_WORDS
        }

        val phoneInput = EditText(this).apply {
            hint = "Nomor telepon"
            setText(profile.phoneNumber.orEmpty())
            inputType = InputType.TYPE_CLASS_PHONE
        }

        container.addView(nameInput)
        container.addView(phoneInput)

        AlertDialog.Builder(this)
            .setTitle("Edit Profil")
            .setView(container)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create()
            .apply {
                setOnShowListener {
                    getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener {

                            val name = nameInput.text.toString().trim()
                            val phone = phoneInput.text.toString().trim()

                            if (name.length < 2) {
                                nameInput.error =
                                    "Nama minimal 2 karakter"
                                return@setOnClickListener
                            }

                            if (phone.isNotEmpty() &&
                                phone.length < 7
                            ) {
                                phoneInput.error =
                                    "Nomor telepon minimal 7 karakter"
                                return@setOnClickListener
                            }

                            lifecycleScope.launch {
                                try {
                                    val updated =
                                        profileRepository.updateProfile(
                                            UpdateProfileRequest(
                                                name = name,
                                                phoneNumber =
                                                    phone.ifBlank { null }
                                            )
                                        )

                                    currentProfile = updated


                                    findViewById<TextView>(R.id.txtProfileName)?.text =
                                        updated.name

                                    findViewById<TextView>(R.id.txtFullName)?.text =
                                        updated.name

                                    findViewById<TextView>(R.id.txtPhone)?.text =
                                        updated.phoneNumber
                                            ?.takeIf { it.isNotBlank() }
                                            ?: "Belum diatur"


                                    Toast.makeText(
                                        this@ProfileActivity,
                                        "Profil berhasil diperbarui",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    dismiss()

                                } catch (e: Exception) {
                                    Toast.makeText(
                                        this@ProfileActivity,
                                        "Gagal memperbarui profil: " +
                                                (e.message ?: "Unknown error"),
                                        Toast.LENGTH_LONG
                                    ).show()

                                    e.printStackTrace()
                                }
                            }
                        }
                }
            }
            .show()
    }


    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin keluar dari akun?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Logout") { _, _ ->

                // Clear backend JWT session.
                SessionManager(this).logout()
                ProfileStorage.clearProfile(this)
                com.example.automate.vehicle.VehicleStorage.clearAll(this)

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
