package com.example.automate.profile

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.automate.R
import com.example.automate.core.SessionManager
import com.example.automate.auth.AuthActivity
import com.google.android.material.button.MaterialButton

class ProfileActivity : AppCompatActivity() {

    private lateinit var imgProfile: ImageView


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

        // Profile Photo
        imgProfile = findViewById(R.id.imgProfile)

        // Tampilkan foto profil yang tersimpan
        ProfileStorage.getProfileImage(this)?.let {
            imgProfile.setImageURI(it)
        }

        findViewById<TextView>(R.id.btnEditPhoto).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        // Temporary Profile Data
        // Tampilkan data profil tersimpan
        loadProfileData()

        // Tombol Edit Profil
        findViewById<MaterialButton>(R.id.btnEditProfile)
            .setOnClickListener {
                showEditProfileDialog()
            }

        // Back Button
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Tombol Logout
        findViewById<MaterialButton>(R.id.btnLogout)
            .setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Apakah Anda yakin ingin keluar dari akun?")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Logout") { _, _ ->

                        // Hapus sesi login
                        SessionManager(this).logout()

                        // Hapus sesi login
                        SessionManager(this).logout()

                        // Kembali ke halaman autentikasi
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

    private fun loadProfileData() {
        findViewById<TextView>(R.id.txtProfileName).text =
            ProfileStorage.getName(this)

        findViewById<TextView>(R.id.txtFullName).text =
            ProfileStorage.getName(this)

        findViewById<TextView>(R.id.txtEmail).text =
            ProfileStorage.getEmail(this)

        findViewById<TextView>(R.id.txtPhone).text =
            ProfileStorage.getPhone(this)
    }

    private fun showEditProfileDialog() {

        val nameInput = EditText(this).apply {
            hint = "Nama Lengkap"
            setText(ProfileStorage.getName(this@ProfileActivity))
        }

        val emailInput = EditText(this).apply {
            hint = "Email"
            inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            setText(ProfileStorage.getEmail(this@ProfileActivity))
        }

        val phoneInput = EditText(this).apply {
            hint = "Nomor Telepon"
            inputType = InputType.TYPE_CLASS_PHONE
            setText(ProfileStorage.getPhone(this@ProfileActivity))
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            val padding = (24 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)

            addView(nameInput)
            addView(emailInput)
            addView(phoneInput)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Profil")
            .setView(container)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val name = nameInput.text.toString().trim()
                    val email = emailInput.text.toString().trim()
                    val phone = phoneInput.text.toString().trim()

                    if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                        Toast.makeText(
                            this,
                            "Semua kolom harus diisi",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        emailInput.error = "Format email tidak valid"
                        return@setOnClickListener
                    }

                    ProfileStorage.saveProfile(
                        this,
                        name,
                        email,
                        phone
                    )

                    loadProfileData()

                    Toast.makeText(
                        this,
                        "Profil berhasil diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()

                    dialog.dismiss()
                }
        }

        dialog.show()
    }
}
