package com.pitahmzalendo.kejafy.core.network

import android.content.Context
import com.pitahmzalendo.kejafy.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object KejafyNetworkClient {
    private const val BASE_URL = "https://kejafy.unclecanvas.com/"

    lateinit var cookieJar: SessionCookieJar
        private set

    lateinit var retrofit: Retrofit
        private set

    /** Call once from the Activity/Application before creating services. */
    fun init(context: Context) {
        if (::retrofit.isInitialized) return

        cookieJar = SessionCookieJar(context.applicationContext)

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
            // The session cookie is a login credential; keep it out of logcat.
            redactHeader("Cookie")
            redactHeader("Set-Cookie")
        }

        val okHttpClient = OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    inline fun <reified T> createService(): T = retrofit.create(T::class.java)
}
