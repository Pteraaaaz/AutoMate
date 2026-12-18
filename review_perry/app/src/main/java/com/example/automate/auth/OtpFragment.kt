package com.example.automate.auth

import android.os.Bundle
import android.os.CountDownTimer
import android.os.SystemClock
import android.view.View
import android.widget.TextView
import com.example.automate.R
import com.google.android.material.button.MaterialButton

class OtpFragment : AuthFragment(R.layout.fragment_otp) {
    private var expiresAt = 0L
    private var resendAt = 0L
    private var timer: CountDownTimer? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val now = SystemClock.elapsedRealtime()
        expiresAt = savedInstanceState?.getLong("expiry") ?: (now + DemoOtp.VALIDITY_MS)
        resendAt = savedInstanceState?.getLong("resend") ?: (now + DemoOtp.RESEND_MS)
        val origin = requireArguments().getString("origin").orEmpty()
        view.findViewById<TextView>(R.id.otp_destination).text =
            "${if (origin == "register") "Langkah 2 dari 2 • Pendaftaran" else "Masuk cepat via WhatsApp"}\nKode untuk ${AuthValidation.mask(requireArguments().getString("phone").orEmpty())}"
        // A single numeric field supports whole-code paste and accessibility without focus hopping.
        input(R.id.otp_code).apply {
            filters = arrayOf(android.text.InputFilter.LengthFilter(DemoOtp.LENGTH))
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_DONE
            setOnEditorActionListener { _, action, _ ->
                if (action == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                    verify(); true
                } else false
            }
        }
        view.findViewById<View>(R.id.otp_verify).setOnClickListener { verify() }
        view.findViewById<View>(R.id.otp_change).setOnClickListener { host.onBackPressedDispatcher.onBackPressed() }
        view.findViewById<View>(R.id.otp_resend).setOnClickListener {
            if (SystemClock.elapsedRealtime() >= resendAt) {
                expiresAt = SystemClock.elapsedRealtime() + DemoOtp.VALIDITY_MS
                resendAt = SystemClock.elapsedRealtime() + DemoOtp.RESEND_MS
                input(R.id.otp_code).text?.clear()
                showError(null)
                startTimer()
                host.message("Kode demo diperbarui", "Gunakan 123456 dalam 5 menit. Tidak ada WhatsApp yang dikirim.")
            }
        }
        startTimer()
    }

    private fun verify() {
        val message = DemoOtp.error(value(R.id.otp_code), expiresAt, SystemClock.elapsedRealtime())
        showError(message)
        if (message == null) host.completeDemo(if (requireArguments().getString("origin") == "register") "pendaftaran" else "login OTP")
    }
    private fun showError(message: String?) {
        requireView().findViewById<TextView>(R.id.otp_error).apply {
            text = message
            visibility = if (message == null) View.GONE else View.VISIBLE
        }
    }
    private fun updateCountdown() {
        val seconds = ((resendAt - SystemClock.elapsedRealtime() + 999) / 1000).coerceAtLeast(0)
        requireView().findViewById<MaterialButton>(R.id.otp_resend).apply {
            isEnabled = seconds == 0L
            text = if (seconds > 0) "Kirim ulang dalam $seconds detik" else "Kirim Ulang Kode"
        }
    }
    private fun startTimer() {
        timer?.cancel()
        updateCountdown()
        timer = object : CountDownTimer((resendAt - SystemClock.elapsedRealtime()).coerceAtLeast(1), 1000) {
            override fun onTick(millisUntilFinished: Long) = updateCountdown()
            override fun onFinish() = updateCountdown()
        }.start()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLong("expiry", expiresAt)
        outState.putLong("resend", resendAt)
        super.onSaveInstanceState(outState)
    }
    override fun onDestroyView() { timer?.cancel(); timer = null; super.onDestroyView() }
}
