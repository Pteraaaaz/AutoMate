package com.example.automate.data.api

import android.content.Context
import com.example.automate.core.SessionManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private const val BASE_URL = "http://10.34.142.148:3000/"

    @Volatile
    private var sessionManager: SessionManager? = null

    /**
     * Must be called before accessing any API service.
     */
    fun initialize(context: Context) {
        if (sessionManager == null) {
            synchronized(this) {
                if (sessionManager == null) {
                    sessionManager = SessionManager(
                        context.applicationContext
                    )
                }
            }
        }
    }

    private val retrofit: Retrofit by lazy {
        val manager = checkNotNull(sessionManager) {
            "ApiClient.initialize(context) must be called first."
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(manager))
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApi: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }

    val profileApi: ProfileApi by lazy {
        retrofit.create(ProfileApi::class.java)
    }

    val carApi: CarApi by lazy {
        retrofit.create(CarApi::class.java)
    }
}
