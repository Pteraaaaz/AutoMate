package com.example.automate.auth

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.automate.R
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

abstract class AuthFragment(layout: Int) : Fragment(layout) {
    protected val host get() = requireActivity() as AuthActivity
    protected fun input(id: Int) = requireView().findViewById<TextInputEditText>(id)
    protected fun value(id: Int) = input(id).text?.toString().orEmpty()
    protected fun error(box: Int, message: String?) {
        requireView().findViewById<TextInputLayout>(box).error = message
    }
    protected fun check(box: Int, valid: Boolean, message: String): Boolean {
        error(box, if (valid) null else message)
        return valid
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        listOf(R.id.google to "Google", R.id.apple to "Apple ID", R.id.forgot to "Pemulihan sandi").forEach { (id, name) ->
            view.findViewById<View>(id)?.setOnClickListener {
                host.message(name, "$name belum terhubung ke layanan autentikasi. Silakan gunakan formulir demo lokal.")
            }
        }
    }
    protected fun otp(phone: String, origin: String) = host.open(OtpFragment().apply {
        arguments = Bundle().apply { putString("phone", phone); putString("origin", origin) }
    })
}
