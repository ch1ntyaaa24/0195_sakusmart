package com.example.sakusmart.data

import android.content.Context
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("sakusmart", Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString("token", null)
        set(v) { prefs.edit().putString("token", v).apply() }

    var nama: String?
        get() = prefs.getString("nama", null)
        set(v) { prefs.edit().putString("nama", v).apply() }

    var punyaPin: Boolean
        get() = prefs.getBoolean("punya_pin", false)
        set(v) { prefs.edit().putBoolean("punya_pin", v).apply() }

    fun clear() { prefs.edit().clear().apply() }
}

object ApiClient {
    // Emulator Android: 10.0.2.2 = localhost komputer.
    // HP asli: ganti dengan IP laptop, misalnya "http://192.168.1.10:3000/"
    const val BASE_URL = "http://10.0.2.2:3000/"

    fun create(session: SessionManager): ApiService {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                session.token?.let { req.addHeader("Authorization", "Bearer $it") }
                chain.proceed(req.build())
            }
            .build()
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}