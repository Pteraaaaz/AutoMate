
package com.example.automate.data.api

import android.content.Context
import com.example.automate.BuildConfig
import com.example.automate.core.SessionManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private var sessionManager: SessionManager? = null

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

        val baseUrl = BuildConfig.API_BASE_URL

        require(baseUrl.startsWith("https://") || BuildConfig.DEBUG) {
            "Production API must use HTTPS."
        }

        require(baseUrl.endsWith("/")) {
            "API base URL must end with /."
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(manager))
            .build()

        Retrofit.Builder()
            .baseUrl(baseUrl)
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
