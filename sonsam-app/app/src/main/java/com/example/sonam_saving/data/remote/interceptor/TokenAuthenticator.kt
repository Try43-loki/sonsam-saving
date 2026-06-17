package com.example.sonam_saving.data.remote.interceptor

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.example.sonam_saving.data.local.appDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(private val context: Context, private val onUnauthorized: () -> Unit) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.code == 401) {
            runBlocking { clearSession() }
            onUnauthorized()
        }
        return null
    }

    private suspend fun clearSession() {
        try {
            context.appDataStore.edit { it.clear() }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
