package com.example.automate

import android.app.Application
import com.example.automate.data.api.ApiClient

// Menyiapkan ApiClient (token login) sekali saat aplikasi dibuka
class AutoMateApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiClient.initialize(applicationContext)
    }
}
