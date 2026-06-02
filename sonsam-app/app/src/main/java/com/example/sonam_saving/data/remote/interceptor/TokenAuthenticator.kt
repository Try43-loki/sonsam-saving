package com.example.sonam_saving.data.remote.interceptor

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

private val Context.tokenDataStore by preferencesDataStore("token_store")
private val TOKEN_KEY = stringPreferencesKey("auth_token")
private val USER_ID_KEY = stringPreferencesKey("user_id")
private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
private val USER_NAME_KEY = stringPreferencesKey("user_name")

class TokenAuthenticator(private val context: Context, private val onUnauthorized: () -> Unit) : Authenticator {
    
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.code == 401) {
            // Clear the token and trigger logout
            runBlocking {
                clearToken()
            }
            onUnauthorized()
            return null
        }
        return null
    }
    
    private suspend fun clearToken() {
        try {
            context.tokenDataStore.edit {
                it.remove(TOKEN_KEY)
                it.remove(USER_ID_KEY)
                it.remove(USER_EMAIL_KEY)
                it.remove(USER_NAME_KEY)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
