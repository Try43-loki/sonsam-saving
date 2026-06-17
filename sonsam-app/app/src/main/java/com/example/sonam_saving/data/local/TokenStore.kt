package com.example.sonam_saving.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TokenStore(private val context: Context) {

    fun getToken(): Flow<String?> = context.appDataStore.data.map { it[AuthPrefKeys.TOKEN] }

    fun getUserId(): Flow<String?> = context.appDataStore.data.map { it[AuthPrefKeys.USER_ID] }

    fun getUserEmail(): Flow<String?> = context.appDataStore.data.map { it[AuthPrefKeys.USER_EMAIL] }

    fun getUserName(): Flow<String?> = context.appDataStore.data.map { it[AuthPrefKeys.USER_NAME] }

    fun getAccountNumber(): Flow<String?> = context.appDataStore.data.map { it[AuthPrefKeys.ACCOUNT_NUMBER] }

    suspend fun saveToken(token: String) {
        context.appDataStore.edit { it[AuthPrefKeys.TOKEN] = token }
    }

    suspend fun saveUserInfo(id: String, email: String, fullName: String) {
        context.appDataStore.edit {
            it[AuthPrefKeys.USER_ID] = id
            it[AuthPrefKeys.USER_EMAIL] = email
            it[AuthPrefKeys.USER_NAME] = fullName
        }
    }

    suspend fun saveAccountNumber(accountNumber: String) {
        context.appDataStore.edit { it[AuthPrefKeys.ACCOUNT_NUMBER] = accountNumber }
    }

    suspend fun clearAll() {
        context.appDataStore.edit { it.clear() }
    }
}
