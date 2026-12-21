
package com.example.automate.auth

import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.example.automate.R
import com.example.automate.data.repository.AuthRepository
import com.google.android.material.button.MaterialButton
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class OtpFragment : AuthFragment(R.layout.fragment_otp) {

    private val firebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val authRepository by lazy { AuthRepository(firebaseAuth) }

    private var verificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    private var resendTimer: CountDownTimer? = null
    private var isVerifying = false

    private val phone: String
        get() = requireArguments().getString("phone").orEmpty()

    private val origin: String
        get() = requireArguments().getString("origin").orEmpty()

    private val isRegistration: Boolean
        get() = origin == "register"

    private val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            // Firebase can automatically verify some phone numbers.
            signInWithPhoneCredential(credential)
        }

        override fun onVerificationFailed(exception: FirebaseException) {
            isVerifying = false
            setLoading(false)

            showError(
                exception.localizedMessage
                    ?: "Gagal mengirim kode verifikasi. Periksa nomor telepon Anda."
            )
        }

        override fun onCodeSent(
            id: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            verificationId = id
            resendToken = token

            isVerifying = false
            setLoading(false)

            showError(null)
            startResendTimer()

            requireView()
                .findViewById<TextView>(R.id.otp_error)
                .contentDescription = "Kode verifikasi telah dikirim ke $phone"
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        verificationId = savedInstanceState?.getString("verification_id")

        input(R.id.otp_code).apply {
            filters = arrayOf(
                android.text.InputFilter.LengthFilter(6)
            )

            imeOptions = EditorInfo.IME_ACTION_DONE

            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_DONE) {
                    verifyCode()
                    true
                } else {
                    false
                }
            }
        }

        view.findViewById<View>(R.id.otp_verify)
            .setOnClickListener { verifyCode() }

        view.findViewById<View>(R.id.otp_resend)
            .setOnClickListener { resendCode() }

        view.findViewById<View>(R.id.otp_change)
            .setOnClickListener {
                parentFragmentManager.popBackStack()
            }

        if (verificationId == null) {
            sendVerificationCode()
        } else {
            startResendTimer()
        }
    }

    private fun sendVerificationCode() {
        if (phone.isBlank()) {
            showError("Nomor telepon tidak ditemukan.")
            return
        }

        setLoading(true)
        showError(null)

        val options = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(requireActivity())
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun resendCode() {
        if (isVerifying) return

        val token = resendToken

        if (token == null) {
            sendVerificationCode()
            return
        }

        setLoading(true)
        showError(null)

        val options = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(requireActivity())
            .setCallbacks(callbacks)
            .setForceResendingToken(token)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun verifyCode() {
        if (isVerifying) return

        val code = value(R.id.otp_code).trim()

        if (!code.matches(Regex("[0-9]{6}"))) {
            showError("Masukkan kode OTP lengkap sebanyak 6 digit.")
            return
        }

        val id = verificationId

        if (id.isNullOrBlank()) {
            showError("Kode verifikasi belum tersedia. Kirim ulang kode.")
            return
        }

        val credential = PhoneAuthProvider.getCredential(id, code)

        signInWithPhoneCredential(credential)
    }

    private fun signInWithPhoneCredential(
        credential: PhoneAuthCredential
    ) {
        if (isVerifying) return

        isVerifying = true
        setLoading(true)
        showError(null)

        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener(requireActivity()) { task ->

                if (!isAdded) return@addOnCompleteListener

                if (!task.isSuccessful) {
                    isVerifying = false
                    setLoading(false)

                    showError(
                        task.exception?.localizedMessage
                            ?: "Kode OTP tidak valid."
                    )
                    return@addOnCompleteListener
                }

                authenticateWithBackend()
            }
    }

    private fun authenticateWithBackend() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                if (isRegistration) {
                    val draft = androidx.lifecycle.ViewModelProvider(
                        requireActivity()
                    )[RegisterDraft::class.java]

                    authRepository.registerWithFirebase(
                        name = draft.name,
                        email = draft.email,
                        password = draft.password
                    )
                }

                val response = authRepository.loginWithFirebase()

                // This method will be added when we implement JWT session handling.
                host.onAuthenticated(response)

            } catch (exception: Exception) {
                isVerifying = false
                setLoading(false)

                showError(
                    exception.localizedMessage
                        ?: "Autentikasi ke server gagal."
                )
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        if (!isAdded) return

        requireView().findViewById<MaterialButton>(R.id.otp_verify).apply {
            isEnabled = !loading
            text = if (loading) "Memverifikasi..." else "Verifikasi"
        }

        requireView().findViewById<MaterialButton>(R.id.otp_resend).isEnabled =
            !loading && resendToken != null
    }

    private fun showError(message: String?) {
        if (!isAdded) return

        requireView().findViewById<TextView>(R.id.otp_error).apply {
            text = message.orEmpty()
            visibility = if (message == null) View.GONE else View.VISIBLE
        }
    }

    private fun startResendTimer() {
        resendTimer?.cancel()

        val button = requireView()
            .findViewById<MaterialButton>(R.id.otp_resend)

        button.isEnabled = false

        resendTimer = object : CountDownTimer(30_000L, 1_000L) {

            override fun onTick(millisUntilFinished: Long) {
                if (!isAdded) return

                val seconds = millisUntilFinished / 1_000L

                button.text = "Kirim ulang dalam ${seconds}s"
            }

            override fun onFinish() {
                if (!isAdded) return

                button.text = "Kirim Ulang Kode"
                button.isEnabled = true
            }
        }.start()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("verification_id", verificationId)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        resendTimer?.cancel()
        resendTimer = null

        super.onDestroyView()
    }
}
