package com.example.automate.auth

import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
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

    companion object {
        private const val TAG = "AutoMateOTP"
    }

    private val firebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }

    private val authRepository by lazy {
        AuthRepository(firebaseAuth)
    }

    private var verificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    private var resendTimer: CountDownTimer? = null

    private var isVerifying = false
    private var isRequestingCode = false

    private val phone: String
        get() = requireArguments().getString("phone").orEmpty()

    private val origin: String
        get() = requireArguments().getString("origin").orEmpty()

    private val isRegistration: Boolean
        get() = origin == "register"

    private val callbacks =
        object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(
                credential: PhoneAuthCredential
            ) {
                Log.d(TAG, "Phone verification completed automatically.")

                isRequestingCode = false

                if (!isAdded) return

                signInWithPhoneCredential(credential)
            }

            override fun onVerificationFailed(
                exception: FirebaseException
            ) {
                isRequestingCode = false
                isVerifying = false

                Log.e(
                    TAG,
                    "Phone verification failed: ${exception.message}",
                    exception
                )

                if (!isAdded) return

                setLoading(false)

                showError(
                    exception.localizedMessage
                        ?: "Gagal mengirim OTP. Periksa koneksi dan nomor telepon."
                )
            }

            override fun onCodeSent(
                id: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                Log.d(TAG, "OTP request accepted. Verification ID received.")

                verificationId = id
                resendToken = token

                isRequestingCode = false

                if (!isAdded) return

                setLoading(false)
                showError(null)
                startResendTimer()

                Toast.makeText(
                    requireContext(),
                    "Permintaan OTP berhasil. Periksa SMS Anda.",
                    Toast.LENGTH_LONG
                ).show()
            }

            override fun onCodeAutoRetrievalTimeOut(id: String) {
                Log.d(TAG, "OTP auto-retrieval timed out.")

                verificationId = id
            }
        }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        verificationId =
            savedInstanceState?.getString("verification_id")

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
            .setOnClickListener {
                verifyCode()
            }

        view.findViewById<View>(R.id.otp_resend)
            .setOnClickListener {
                resendCode()
            }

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
        requestVerificationCode()
    }

    private fun requestVerificationCode(
        forceResendingToken: PhoneAuthProvider.ForceResendingToken? = null
    ) {
        if (isRequestingCode || isVerifying) return

        if (phone.isBlank()) {
            showError("Nomor telepon tidak ditemukan.")
            return
        }

        if (!phone.matches(Regex("^\\+[1-9][0-9]{7,14}$"))) {
            showError(
                "Format nomor telepon tidak valid. Gunakan format internasional, contoh +628123456789."
            )
            Log.e(TAG, "Invalid phone number format: $phone")
            return
        }

        isRequestingCode = true

        setLoading(true)
        showError(null)

        Log.d(TAG, "Requesting OTP for phone number: $phone")

        val builder = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(requireActivity())
            .setCallbacks(callbacks)

        forceResendingToken?.let {
            builder.setForceResendingToken(it)
        }

        try {
            PhoneAuthProvider.verifyPhoneNumber(
                builder.build()
            )
        } catch (exception: Exception) {
            isRequestingCode = false

            Log.e(
                TAG,
                "Failed to initiate OTP request.",
                exception
            )

            setLoading(false)

            showError(
                exception.localizedMessage
                    ?: "Tidak dapat memulai permintaan OTP."
            )
        }
    }

    private fun resendCode() {
        if (isRequestingCode || isVerifying) return

        val token = resendToken

        requestVerificationCode(token)
    }

    private fun verifyCode() {
        if (isVerifying || isRequestingCode) return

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

        val credential = PhoneAuthProvider.getCredential(
            id,
            code
        )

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

                    Log.e(
                        TAG,
                        "Firebase OTP sign-in failed.",
                        task.exception
                    )

                    setLoading(false)

                    showError(
                        task.exception?.localizedMessage
                            ?: "Kode OTP tidak valid."
                    )

                    return@addOnCompleteListener
                }

                Log.d(TAG, "Firebase phone authentication successful.")

                authenticateWithBackend()
            }
    }

    private fun authenticateWithBackend() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                if (isRegistration) {
                    val draft = ViewModelProvider(
                        requireActivity()
                    )[RegisterDraft::class.java]

                    authRepository.registerWithFirebase(
                        name = draft.name,
                        email = draft.email,
                        password = draft.password
                    )
                }

                val response = authRepository.loginWithFirebase()

                host.onAuthenticated(response)

            } catch (exception: Exception) {
                isVerifying = false

                Log.e(
                    TAG,
                    "Backend authentication failed.",
                    exception
                )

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

        requireView()
            .findViewById<MaterialButton>(R.id.otp_verify)
            .apply {
                isEnabled = !loading
                text = if (loading) {
                    "Memverifikasi..."
                } else {
                    "Verifikasi"
                }
            }

        requireView()
            .findViewById<MaterialButton>(R.id.otp_resend)
            .isEnabled = !loading &&
                !isRequestingCode &&
                resendToken != null
    }

    private fun showError(message: String?) {
        if (!isAdded) return

        requireView()
            .findViewById<TextView>(R.id.otp_error)
            .apply {
                text = message.orEmpty()
                visibility = if (message == null) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
    }

    private fun startResendTimer() {
        resendTimer?.cancel()

        val button = requireView()
            .findViewById<MaterialButton>(R.id.otp_resend)

        button.isEnabled = false

        resendTimer = object : CountDownTimer(
            30_000L,
            1_000L
        ) {

            override fun onTick(millisUntilFinished: Long) {
                if (!isAdded) return

                val seconds = millisUntilFinished / 1_000L

                button.text = "Kirim ulang dalam ${seconds}s"
            }

            override fun onFinish() {
                if (!isAdded) return

                button.text = "Kirim Ulang Kode"

                button.isEnabled =
                    !isRequestingCode &&
                    !isVerifying &&
                    resendToken != null
            }
        }.start()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(
            "verification_id",
            verificationId
        )

        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        resendTimer?.cancel()
        resendTimer = null

        super.onDestroyView()
    }
}
