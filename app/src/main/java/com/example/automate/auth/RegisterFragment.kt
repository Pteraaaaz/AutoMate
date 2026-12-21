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
import androidx.lifecycle.lifecycleScope
import com.example.automate.R
import com.example.automate.data.repository.AuthRepository
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import com.google.android.material.checkbox.MaterialCheckBox

class RegisterDraft : ViewModel() {
    var name = ""
    var phone = ""
    var email = ""
    var password = ""
}

class RegisterFragment : AuthFragment(R.layout.fragment_register) {
    private val authRepository by lazy { AuthRepository() }
    private val draft get() = ViewModelProvider(requireActivity())[RegisterDraft::class.java]
    private var garageOpen = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        garageOpen = savedInstanceState?.getBoolean("garage") ?: garageOpen
        renderGarage()

        view.findViewById<View>(R.id.garage_toggle).setOnClickListener {
            garageOpen = !garageOpen
            renderGarage()
        }

        input(R.id.register_name).setText(draft.name)
        input(R.id.register_phone).setText(draft.phone)
        input(R.id.register_email).setText(draft.email)
        input(R.id.register_password).setText(draft.password)

        input(R.id.register_password).doAfterTextChanged {
            updateStrength()
        }
        updateStrength()

        view.findViewById<View>(R.id.to_login).setOnClickListener {
            host.login()
        }

        view.findViewById<View>(R.id.terms).setOnClickListener {
            host.message(
                "Dokumen belum tersedia",
                "Syarat & Ketentuan dan Kebijakan Privasi resmi belum disediakan pada proyek. Persetujuan di formulir ini hanya bagian dari simulasi lokal."
            )
        }

        val consentText =
            "Saya menyetujui Syarat & Ketentuan serta Kebijakan Privasi AutoMate."

        view.findViewById<TextView>(R.id.terms).text =
            SpannableString(consentText).apply {
                listOf("Syarat & Ketentuan", "Kebijakan Privasi").forEach { label ->
                    val start = consentText.indexOf(label)
                    setSpan(
                        ForegroundColorSpan(Color.parseColor("#B43800")),
                        start,
                        start + label.length,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    setSpan(
                        UnderlineSpan(),
                        start,
                        start + label.length,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
            }

        view.findViewById<View>(R.id.register_submit).setOnClickListener {
            val name = check(
                R.id.register_name_box,
                value(R.id.register_name).trim().length >= 2,
                "Isi nama lengkap Anda (minimal 2 karakter)."
            )

            val phone = check(
                R.id.register_phone_box,
                AuthValidation.phone(value(R.id.register_phone)) != null,
                "Masukkan nomor Indonesia yang valid, contoh 81234567890."
            )

            val email = check(
                R.id.register_email_box,
                AuthValidation.email(value(R.id.register_email)),
                "Masukkan alamat email yang valid."
            )

            val password = check(
                R.id.register_password_box,
                AuthValidation.password(value(R.id.register_password)),
                "Kata sandi minimal 8 karakter."
            )

            val agreed =
                view.findViewById<MaterialCheckBox>(R.id.consent).isChecked

            view.findViewById<TextView>(R.id.consent_error).apply {
                visibility = if (agreed) View.GONE else View.VISIBLE
                text = "Centang persetujuan untuk melanjutkan."
            }

            if (name && phone && email && password && agreed) {
                saveDraft()
                registerAccount()
            }
        }
    }

    private fun registerAccount() {
        val button = requireView().findViewById<MaterialButton>(R.id.register_submit)
        val originalText = button.text

        button.isEnabled = false
        button.text = "Memproses..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                authRepository.register(
                    name = draft.name,
                    email = draft.email,
                    password = draft.password,
                    phoneNumber = draft.phone
                )

                // Data sementara dihapus, lalu pengguna diarahkan ke halaman login
                draft.name = ""
                draft.phone = ""
                draft.email = ""
                draft.password = ""
                listOf(
                    R.id.register_name,
                    R.id.register_phone,
                    R.id.register_email,
                    R.id.register_password
                ).forEach { input(it).setText("") }

                host.login()
                host.message(
                    "Pendaftaran berhasil",
                    "Akun Anda sudah dibuat. Silakan login dengan email dan kata sandi tadi."
                )
            } catch (exception: Exception) {
                if (isAdded) {
                    host.message(
                        "Pendaftaran Gagal",
                        exception.localizedMessage ?: "Tidak dapat membuat akun."
                    )

                    button.isEnabled = true
                    button.text = originalText
                }
            }
        }
    }

    private fun saveDraft() {
        draft.name = value(R.id.register_name).trim()
        draft.phone = AuthValidation.phone(value(R.id.register_phone)).orEmpty()
        draft.email = value(R.id.register_email).trim()
        draft.password = value(R.id.register_password)
    }

    private fun renderGarage() {
        requireView().findViewById<View>(R.id.garage_fields).visibility =
            if (garageOpen) View.VISIBLE else View.GONE

        requireView().findViewById<TextView>(R.id.garage_title).text =
            if (garageOpen) "Tutup Garasi Digital"
            else "+ Tambahkan Mobil Pertama"

        requireView().findViewById<View>(R.id.garage_chevron).rotation =
            if (garageOpen) 180f else 0f
    }

    private fun updateStrength() {
        val strength = AuthValidation.strength(value(R.id.register_password))

        requireView().findViewById<ProgressBar>(R.id.password_strength).progress =
            strength

        listOf(
            R.id.strength_1,
            R.id.strength_2,
            R.id.strength_3,
            R.id.strength_4
        ).forEachIndexed { index, id ->
            requireView().findViewById<View>(id).backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    Color.parseColor(
                        if (index < strength) "#FF6418" else "#DCE7FF"
                    )
                )
        }

        requireView().findViewById<TextView>(R.id.strength_label).visibility =
            if (strength == 0) View.GONE else View.VISIBLE

        requireView().findViewById<TextView>(R.id.strength_label).text =
            listOf(
                "Minimal 8 karakter",
                "Terlalu pendek · minimal 8 karakter",
                "Cukup · tambahkan huruf dan angka",
                "Baik",
                "Kuat"
            )[strength]
    }

    override fun onSaveInstanceState(outState: Bundle) {
        saveDraft()
        outState.putBoolean("garage", garageOpen)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        saveDraft()
        super.onDestroyView()
    }
}
