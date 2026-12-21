package com.example.automate.auth

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.automate.R
import com.example.automate.data.repository.AuthRepository
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class RegisterDraft : ViewModel() {
    var password = ""
}

class RegisterFragment : AuthFragment(R.layout.fragment_register) {

    private val draft
        get() = ViewModelProvider(this)[RegisterDraft::class.java]

    private val authRepository = AuthRepository()

    private var garageOpen = false
    private var isSubmitting = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        garageOpen = savedInstanceState?.getBoolean("garage") ?: false

        renderGarage()

        view.findViewById<View>(R.id.garage_toggle).setOnClickListener {
            garageOpen = !garageOpen
            renderGarage()
        }

        input(R.id.register_password).setText(draft.password)

        input(R.id.register_password).doAfterTextChanged {
            updateStrength()
        }

        updateStrength()

        view.findViewById<View>(R.id.to_login).setOnClickListener {
            host.login()
        }

        view.findViewById<View>(R.id.register_submit).setOnClickListener {
            submitRegistration()
        }
    }

    private fun submitRegistration() {
        if (isSubmitting) return

        val name = value(R.id.register_name).trim()
        val rawPhone = value(R.id.register_phone)
        val phoneNumber = AuthValidation.phone(rawPhone)
        val email = value(R.id.register_email).trim()
        val password = value(R.id.register_password)

        val nameValid = check(
            R.id.register_name_box,
            name.length >= 2,
            "Isi nama lengkap Anda (minimal 2 karakter)."
        )

        val phoneValid = check(
            R.id.register_phone_box,
            phoneNumber != null,
            "Masukkan nomor Indonesia yang valid, contoh 81234567890."
        )

        val emailValid = check(
            R.id.register_email_box,
            AuthValidation.email(email),
            "Masukkan alamat email yang valid."
        )

        val passwordValid = check(
            R.id.register_password_box,
            AuthValidation.password(password),
            "Kata sandi minimal 8 karakter."
        )

        if (!nameValid || !phoneValid || !emailValid || !passwordValid) {
            return
        }

        register(
            name = name,
            phoneNumber = phoneNumber!!,
            email = email,
            password = password
        )
    }

    private fun register(
        name: String,
        phoneNumber: String,
        email: String,
        password: String
    ) {
        val button = requireView().findViewById<MaterialButton>(
            R.id.register_submit
        )

        isSubmitting = true
        button.isEnabled = false
        button.text = "Mendaftarkan..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                authRepository.register(
                    name = name,
                    email = email,
                    password = password,
                    phoneNumber = phoneNumber
                )

                if (isAdded) {
                    Toast.makeText(
                        requireContext(),
                        "Registrasi berhasil. Silakan login.",
                        Toast.LENGTH_LONG
                    ).show()

                    host.login()
                }
            } catch (exception: Exception) {
                if (isAdded && view != null) {
                    host.message(
                        "Registrasi Gagal",
                        exception.localizedMessage
                            ?: "Tidak dapat membuat akun. Silakan coba lagi."
                    )

                    button.isEnabled = true
                    button.text = "Daftar Akun Baru"
                    isSubmitting = false
                }
            }
        }
    }

    private fun renderGarage() {
        requireView().findViewById<View>(R.id.garage_fields).visibility =
            if (garageOpen) View.VISIBLE else View.GONE

        requireView().findViewById<TextView>(R.id.garage_title).text =
            if (garageOpen) {
                "Tutup Garasi Digital"
            } else {
                "+ Tambahkan Mobil Pertama"
            }

        requireView().findViewById<View>(R.id.garage_chevron).rotation =
            if (garageOpen) 180f else 0f
    }

    private fun updateStrength() {
        val strength = AuthValidation.strength(
            value(R.id.register_password)
        )

        requireView().findViewById<ProgressBar>(
            R.id.password_strength
        ).progress = strength

        listOf(
            R.id.strength_1,
            R.id.strength_2,
            R.id.strength_3,
            R.id.strength_4
        ).forEachIndexed { index, id ->
            requireView().findViewById<View>(id).backgroundTintList =
                ColorStateList.valueOf(
                    Color.parseColor(
                        if (index < strength) "#FF6418" else "#DCE7FF"
                    )
                )
        }

        val label = requireView().findViewById<TextView>(
            R.id.strength_label
        )

        label.visibility = if (strength == 0) {
            View.GONE
        } else {
            View.VISIBLE
        }

        label.text = listOf(
            "Minimal 8 karakter",
            "Terlalu pendek · minimal 8 karakter",
            "Cukup · tambahkan huruf dan angka",
            "Baik",
            "Kuat"
        )[strength]
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("garage", garageOpen)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        if (view != null) {
            draft.password = value(R.id.register_password)
        }

        super.onDestroyView()
    }
}
