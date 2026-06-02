package com.example.sonam_saving.data.remote

import android.content.Context
import android.util.Log
import com.example.sonam_saving.data.remote.api.AuthApiService
import com.example.sonam_saving.data.remote.interceptor.AuthInterceptor
import com.example.sonam_saving.data.remote.interceptor.TokenAuthenticator
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class RetrofitClient(
    private val context: Context,
    private val onUnauthorized: () -> Unit = {}
) {
    private var baseUrl = "http://localhost:3000/api/"
    private val timeoutSeconds = 30L

    private fun createOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(context))
            .authenticator(TokenAuthenticator(context, onUnauthorized))
            .connectTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .writeTimeout(timeoutSeconds, TimeUnit.SECONDS)

        // Add logging interceptor in debug builds
        builder.addInterceptor(HttpLoggingInterceptor(object : HttpLoggingInterceptor.Logger {
            override fun log(message: String) {
                Log.d("OkHttp", message)
            }
        }).apply {
            level = HttpLoggingInterceptor.Level.BODY
        })

        return builder.build()
    }

    private fun createRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(createOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    fun getAuthApiService(): AuthApiService {
        return createRetrofit().create(AuthApiService::class.java)
    }

    fun setBaseUrl(url: String) {
        baseUrl = url
    }
}
