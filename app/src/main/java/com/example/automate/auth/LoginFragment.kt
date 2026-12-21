package com.example.automate.auth

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.automate.R
import com.example.automate.data.repository.AuthRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

private val authRepository by lazy {
    AuthRepository()
}

class LoginDraft : ViewModel() {
    var email = ""
}

class LoginFragment : AuthFragment(R.layout.fragment_login) {

    private val draft
        get() = ViewModelProvider(this)[LoginDraft::class.java]

    private var isSubmitting = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.login_mode).visibility = View.GONE
        view.findViewById<View>(R.id.login_phone_status).visibility = View.GONE
        view.findViewById<View>(R.id.login_status_icon).visibility = View.GONE

        view.findViewById<TextView>(R.id.login_identity_label).text =
            "Alamat Email Akun"

        val identityBox = view.findViewById<TextInputLayout>(
            R.id.login_identity_box
        )

        identityBox.prefixText = null
        identityBox.isEndIconVisible = false
        identityBox.setStartIconDrawable(R.drawable.auth_ic_mail)

        input(R.id.login_identity).apply {
            hint = "nama@email.com"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            setText(savedInstanceState?.getString("email") ?: draft.email)
        }

        input(R.id.login_password).setText("")

        val signup = "Belum punya akun AutoMate? Daftar Sekarang ›"

        view.findViewById<TextView>(R.id.to_register).text =
            android.text.SpannableString(signup).apply {
                val start = signup.indexOf("Daftar Sekarang")

                setSpan(
                    android.text.style.ForegroundColorSpan(
                        android.graphics.Color.parseColor("#FF6418")
                    ),
                    start,
                    signup.length,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )

                setSpan(
                    android.text.style.StyleSpan(
                        android.graphics.Typeface.BOLD
                    ),
                    start,
                    signup.length,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }

        view.findViewById<View>(R.id.to_register).setOnClickListener {
            host.open(RegisterFragment())
        }

        view.findViewById<View>(R.id.login_submit).setOnClickListener {
            submitLogin()
        }
    }

    private fun submitLogin() {
        if (isSubmitting) return

        val email = value(R.id.login_identity).trim()
        val password = value(R.id.login_password)

        val emailValid = check(
            R.id.login_identity_box,
            AuthValidation.email(email),
            "Masukkan alamat email yang valid."
        )

        val passwordValid = check(
            R.id.login_password_box,
            AuthValidation.password(password),
            "Kata sandi minimal 8 karakter."
        )

        if (!emailValid || !passwordValid) return

        loginWithEmail(email, password)
    }

    private fun loginWithEmail(email: String, password: String) {
        val button = requireView().findViewById<MaterialButton>(
            R.id.login_submit
        )

        isSubmitting = true
        button.isEnabled = false
        button.text = "Memproses..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = authRepository.login(
                    email = email,
                    password = password
                )

                host.onAuthenticated(response)

            } catch (exception: Exception) {
                if (isAdded && view != null) {
                    host.message(
                        "Login Gagal",
                        exception.localizedMessage
                            ?: "Tidak dapat masuk ke akun."
                    )

                    button.isEnabled = true
                    button.text = "Masuk ke Akun"
                    isSubmitting = false
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (view != null) {
            draft.email = value(R.id.login_identity)
        }

        outState.putString("email", draft.email)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        if (view != null) {
            draft.email = value(R.id.login_identity)
        }

        super.onDestroyView()
    }
}
