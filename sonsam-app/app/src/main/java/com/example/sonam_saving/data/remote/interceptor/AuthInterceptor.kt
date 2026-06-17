package com.example.sonam_saving.data.remote.interceptor

import android.content.Context
import com.example.sonam_saving.data.local.AuthPrefKeys
import com.example.sonam_saving.data.local.appDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val context: Context) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        if (isPublicEndpoint(originalRequest.url.encodedPath)) {
            return chain.proceed(originalRequest)
        }

        val token = runBlocking { getToken() }

        return if (token != null) {
            val authenticatedRequest = originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
            chain.proceed(authenticatedRequest)
        } else {
            chain.proceed(originalRequest)
        }
    }

    private suspend fun getToken(): String? {
        return try {
            context.appDataStore.data.first()[AuthPrefKeys.TOKEN]
        } catch (e: Exception) {
            null
        }
    }

    private fun isPublicEndpoint(path: String): Boolean {
        val publicPaths = listOf(
            "/auth/register",
            "/auth/verify-email",
            "/auth/resend-verification",
            "/auth/login",
            "/auth/forgot-password",
            "/auth/reset-password"
        )
        return publicPaths.any { path.contains(it) }
    }
}
