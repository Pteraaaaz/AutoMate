package com.example.automate.auth

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.UnderlineSpan
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.automate.R
import com.google.android.material.checkbox.MaterialCheckBox

class RegisterDraft : ViewModel() { var password = "" }

class RegisterFragment : AuthFragment(R.layout.fragment_register) {
    private val draft get() = ViewModelProvider(this)[RegisterDraft::class.java]
    private var garageOpen = false
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        garageOpen = savedInstanceState?.getBoolean("garage") ?: garageOpen
        renderGarage()
        view.findViewById<View>(R.id.garage_toggle).setOnClickListener {
            garageOpen = !garageOpen
            renderGarage()
        }
        input(R.id.register_password).setText(draft.password)
        input(R.id.register_password).doAfterTextChanged { updateStrength() }
        updateStrength()
        view.findViewById<View>(R.id.to_login).setOnClickListener { host.login() }
        val consentText = "Saya menyetujui Syarat & Ketentuan serta Kebijakan Privasi AutoMate."

        view.findViewById<View>(R.id.register_submit).setOnClickListener {
            val name = check(R.id.register_name_box, value(R.id.register_name).trim().length >= 2, "Isi nama lengkap Anda (minimal 2 karakter).")
            val phone = check(R.id.register_phone_box, AuthValidation.phone(value(R.id.register_phone)) != null, "Masukkan nomor Indonesia yang valid, contoh 81234567890.")
            val email = check(R.id.register_email_box, AuthValidation.email(value(R.id.register_email)), "Masukkan alamat email yang valid.")
            val password = check(R.id.register_password_box, AuthValidation.passwordError(value(R.id.register_password)) == null, AuthValidation.passwordError(value(R.id.register_password)).orEmpty())
            val confirmMessage = AuthValidation.passwordError(
                value(R.id.register_password),
                value(R.id.register_confirm)
            )
            // Konfirmasi hanya dicek jika kata sandi utama sudah benar
            val confirm = check(
                R.id.register_confirm_box,
                password && confirmMessage == null,
                if (password) confirmMessage.orEmpty() else "Isi kata sandi dengan benar dulu."
            )
            if (name && phone && email && password && confirm) {
                host.message(
                    "Registrasi Berhasil",
                    "Akun Customer berhasil didaftarkan."
                )
                host.login()
            }
        }
    }
    private fun renderGarage() {
        requireView().findViewById<View>(R.id.garage_fields).visibility = if (garageOpen) View.VISIBLE else View.GONE
        requireView().findViewById<TextView>(R.id.garage_title).text =
            if (garageOpen) "Tutup Garasi Digital" else "+ Tambahkan Mobil Pertama"
        requireView().findViewById<View>(R.id.garage_chevron).rotation = if (garageOpen) 180f else 0f
    }
    private fun updateStrength() {
        val strength = AuthValidation.strength(value(R.id.register_password))
        requireView().findViewById<ProgressBar>(R.id.password_strength).progress = strength
        listOf(R.id.strength_1, R.id.strength_2, R.id.strength_3, R.id.strength_4).forEachIndexed { index, id ->
            requireView().findViewById<View>(id).backgroundTintList = android.content.res.ColorStateList.valueOf(
                Color.parseColor(if (index < strength) "#FF6418" else "#DCE7FF")
            )
        }
        requireView().findViewById<TextView>(R.id.strength_label).visibility = if (strength == 0) View.GONE else View.VISIBLE
        requireView().findViewById<TextView>(R.id.strength_label).text = listOf("Minimal 8 karakter", "Terlalu pendek · minimal 8 karakter", "Cukup · tambahkan huruf dan angka", "Baik", "Kuat")[strength]
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("garage", garageOpen)
        super.onSaveInstanceState(outState)
    }
    override fun onDestroyView() {
        draft.password = value(R.id.register_password)
        super.onDestroyView()
    }
}
