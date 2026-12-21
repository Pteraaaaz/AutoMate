
package com.example.automate.data.api

import android.content.Context
import com.example.automate.core.SessionManager
import com.example.automate.core.UserRole
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private const val BASE_URL = "http://10.244.158.228:3001/"

    @Volatile
    private var sessionManager: SessionManager? = null

    @Volatile
    private var appContext: Context? = null

    fun initialize(context: Context) {
        if (sessionManager == null) {
            synchronized(this) {
                if (sessionManager == null) {
                    appContext = context.applicationContext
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
            .addInterceptor(AuthInterceptor(manager, checkNotNull(appContext)))
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Partner ID jika yang login adalah Mitra, null jika Customer
    fun partnerId(): String? {
        val manager = sessionManager ?: return null
        return if (manager.getUserRole() == UserRole.CUSTOMER) null else manager.getPartnerId()
    }

    val mitraApi: MitraApi by lazy {
        retrofit.create(MitraApi::class.java)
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

    val chatApi: ChatApi by lazy {
        retrofit.create(ChatApi::class.java)
    }

    val bookingApi: BookingApi by lazy {
        retrofit.create(BookingApi::class.java)
    }
}
