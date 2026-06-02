package com.example.sonam_saving.data.remote.interceptor

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

private val Context.tokenDataStore by preferencesDataStore("token_store")
private val TOKEN_KEY = stringPreferencesKey("auth_token")

class AuthInterceptor(private val context: Context) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // Don't add token to auth endpoints
        if (isPublicEndpoint(originalRequest.url.encodedPath)) {
            return chain.proceed(originalRequest)
        }
        
        // Get token from DataStore
        val token = runBlocking {
            getToken()
        }
        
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
            context.tokenDataStore.data.first()[TOKEN_KEY]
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
