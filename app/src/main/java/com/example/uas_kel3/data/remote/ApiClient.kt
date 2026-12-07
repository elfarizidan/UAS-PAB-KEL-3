package com.example.uas_kel3.data.remote

import com.example.uas_kel3.BuildConfig
import com.example.uas_kel3.data.SessionEvents
import com.example.uas_kel3.data.SessionManager
import com.google.gson.FieldNamingPolicy
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    val gson: Gson = GsonBuilder()
        .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        .create()

    /** Header JSON + token Bearer. Balasan 401 pada request bertoken = sesi habis. */
    private val authInterceptor = Interceptor { chain ->
        val token = SessionManager.token
        val request = chain.request().newBuilder()
            .header("Accept", "application/json")
            .apply { if (token != null) header("Authorization", "Bearer $token") }
            .build()
        val response = chain.proceed(request)
        if (response.code == 401 && token != null) {
            SessionManager.clear()
            SessionEvents.notifyExpired()
        }
        response
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            })
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private var currentUrl: String? = null
    private var service: ApiService? = null

    /** Dibuat ulang bila alamat server diganti dari layar Login. */
    val api: ApiService
        @Synchronized get() {
            val url = SessionManager.baseUrl
            if (service == null || url != currentUrl) {
                service = Retrofit.Builder()
                    .baseUrl(url)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .build()
                    .create(ApiService::class.java)
                currentUrl = url
            }
            return service!!
        }
}
