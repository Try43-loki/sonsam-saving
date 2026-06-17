package com.example.sonam_saving.data.remote

import android.content.Context
import android.util.Log
import com.example.sonam_saving.data.remote.api.AccountApiService
import com.example.sonam_saving.data.remote.api.AuthApiService
import com.example.sonam_saving.data.remote.api.CategoryApiService
import com.example.sonam_saving.data.remote.api.DeviceApiService
import com.example.sonam_saving.data.remote.api.DashboardApiService
import com.example.sonam_saving.data.remote.api.NotificationApiService
import com.example.sonam_saving.data.remote.api.ReportApiService
import com.example.sonam_saving.data.remote.api.TransactionApiService
import com.example.sonam_saving.data.remote.api.TransferApiService
import com.example.sonam_saving.data.remote.api.UserApiService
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
    private var baseUrl = ApiConfig.BASE_URL
    private val timeoutSeconds = 60L

    private fun createOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(context))
            .authenticator(TokenAuthenticator(context, onUnauthorized))
            .connectTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .writeTimeout(timeoutSeconds, TimeUnit.SECONDS)

        builder.addInterceptor(HttpLoggingInterceptor(object : HttpLoggingInterceptor.Logger {
            override fun log(message: String) {
                Log.d("OkHttp", message)
            }
        }).apply {
            level = HttpLoggingInterceptor.Level.BODY
        })

        return builder.build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(createOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create(GsonProvider.gson))
            .build()
    }

    fun getAuthApiService(): AuthApiService = retrofit.create(AuthApiService::class.java)
    fun getUserApiService(): UserApiService = retrofit.create(UserApiService::class.java)
    fun getAccountApiService(): AccountApiService = retrofit.create(AccountApiService::class.java)
    fun getCategoryApiService(): CategoryApiService = retrofit.create(CategoryApiService::class.java)
    fun getTransactionApiService(): TransactionApiService = retrofit.create(TransactionApiService::class.java)
    fun getTransferApiService(): TransferApiService = retrofit.create(TransferApiService::class.java)
    fun getNotificationApiService(): NotificationApiService = retrofit.create(NotificationApiService::class.java)
    fun getDashboardApiService(): DashboardApiService = retrofit.create(DashboardApiService::class.java)
    fun getReportApiService(): ReportApiService = retrofit.create(ReportApiService::class.java)
    fun getDeviceApiService(): DeviceApiService = retrofit.create(DeviceApiService::class.java)
}
