package com.example.sonam_saving.data.local

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

/**
 * Single app-wide DataStore. Every reader/writer (TokenStore, interceptors, authenticator)
 * must use THIS instance + these keys — defining more than one DataStore with the same name,
 * or using different names for the same data, leads to lost tokens / runtime crashes.
 */
val Context.appDataStore by preferencesDataStore("sonsam_saving_store")

object AuthPrefKeys {
    val TOKEN = stringPreferencesKey("auth_token")
    val USER_ID = stringPreferencesKey("user_id")
    val USER_EMAIL = stringPreferencesKey("user_email")
    val USER_NAME = stringPreferencesKey("user_name")
    val ACCOUNT_NUMBER = stringPreferencesKey("account_number")
}
