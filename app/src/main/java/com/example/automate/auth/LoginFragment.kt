package com.example.automate.auth

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.TextView
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.automate.R
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.textfield.TextInputLayout
import androidx.lifecycle.lifecycleScope
import com.example.automate.data.repository.AuthRepository
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

private val authRepository by lazy {
    AuthRepository()
}

class LoginDraft : ViewModel() {
    var emailMode = false
    var phone = ""
    var email = ""
    var password = ""
}

class LoginFragment : AuthFragment(R.layout.fragment_login) {
    private val draft get() = ViewModelProvider(this)[LoginDraft::class.java]
    private var emailMode = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        emailMode = savedInstanceState?.getBoolean("emailMode") ?: draft.emailMode
        draft.phone = savedInstanceState?.getString("phone") ?: draft.phone
        draft.email = savedInstanceState?.getString("email") ?: draft.email
        val modes = view.findViewById<MaterialButtonToggleGroup>(R.id.login_mode)
        modes.check(if (emailMode) R.id.mode_email else R.id.mode_phone)
        renderMode()
        input(R.id.login_password).setText(draft.password)
        val signup = "Belum punya akun AutoMate? Daftar Sekarang ›"
        view.findViewById<TextView>(R.id.to_register).text = SpannableString(signup).apply {
            val start = signup.indexOf("Daftar Sekarang")
            setSpan(ForegroundColorSpan(Color.parseColor("#FF6418")), start, signup.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            setSpan(StyleSpan(android.graphics.Typeface.BOLD), start, signup.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        modes.addOnButtonCheckedListener { _, id, checked ->
            if (checked) {
                captureIdentity()
                emailMode = id == R.id.mode_email
                draft.emailMode = emailMode
                renderMode()
            }
        }
        view.findViewById<View>(R.id.to_register).setOnClickListener { host.open(RegisterFragment()) }
        view.findViewById<View>(R.id.login_submit).setOnClickListener {

            if (emailMode) {

                val identity = validIdentity()

                val passwordValid = check(
                    R.id.login_password_box,
                    AuthValidation.passwordError(value(R.id.login_password)) == null,
                    AuthValidation.passwordError(value(R.id.login_password)).orEmpty()
                )

                if (identity && passwordValid) {
                    loginWithEmail()
                }

            } else {

                val phoneNumber = AuthValidation.phone(
                    value(R.id.login_identity)
                )

                val identity = check(
                    R.id.login_identity_box,
                    phoneNumber != null,
                    "Masukkan nomor Indonesia yang valid."
                )

                if (identity && phoneNumber != null) {
                    host.message(
                        "Belum Tersedia",
                        "Masuk dengan nomor ponsel belum tersedia. Gunakan email dan kata sandi."
                    )
                }
            }
        }
    }

    private fun captureIdentity() {
        if (emailMode) draft.email = value(R.id.login_identity) else draft.phone = value(R.id.login_identity)
    }

    private fun renderMode() {
        val box = requireView().findViewById<TextInputLayout>(R.id.login_identity_box)
        requireView().findViewById<TextView>(R.id.login_identity_label).text =
            if (emailMode) "Alamat Email Akun" else "Nomor Ponsel / WhatsApp"
        requireView().findViewById<View>(R.id.login_phone_status).visibility = if (emailMode) View.GONE else View.VISIBLE
        requireView().findViewById<View>(R.id.login_status_icon).visibility = if (emailMode) View.GONE else View.VISIBLE
        input(R.id.login_identity).hint = if (emailMode) "nama@email.com" else "812–3456–7890"
        box.prefixText = if (emailMode) null else "🇮🇩 +62  "
        box.setStartIconDrawable(if (emailMode) R.drawable.auth_ic_mail else 0)
        box.isEndIconVisible = !emailMode
        input(R.id.login_identity).inputType = if (emailMode) InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS else InputType.TYPE_CLASS_PHONE
        input(R.id.login_identity).setText(if (emailMode) draft.email else draft.phone)
        box.error = null
    }

    private fun validIdentity() = check(R.id.login_identity_box,
        if (emailMode) AuthValidation.email(value(R.id.login_identity)) else AuthValidation.phone(value(R.id.login_identity)) != null,
        if (emailMode) "Masukkan alamat email yang valid." else "Masukkan nomor Indonesia yang valid, contoh 81234567890.")

    private fun loginWithEmail() {

        val button = requireView()
            .findViewById<MaterialButton>(R.id.login_submit)

        button.isEnabled = false
        button.text = "Memproses..."

        viewLifecycleOwner.lifecycleScope.launch {

            try {

                val response = authRepository.login(
                    email = value(R.id.login_identity).trim(),
                    password = value(R.id.login_password)
                )

                // Save JWT and navigate to MainActivity.
                host.onAuthenticated(response)

            } catch (exception: Exception) {

                if (isAdded) {
                    host.message(
                        "Login Gagal",
                        exception.localizedMessage
                            ?: "Tidak dapat masuk ke akun."
                    )

                    button.isEnabled = true
                    button.text = "Masuk ke Akun"
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (view != null) captureIdentity()
        outState.putBoolean("emailMode", emailMode)
        outState.putString("phone", draft.phone)
        outState.putString("email", draft.email)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        captureIdentity()
        draft.emailMode = emailMode
        draft.password = value(R.id.login_password)
        super.onDestroyView()
    }
}
