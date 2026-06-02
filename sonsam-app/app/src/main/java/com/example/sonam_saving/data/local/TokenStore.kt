package com.example.sonam_saving.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("sonsam_saving_store")

class TokenStore(private val context: Context) {
    
    private val tokenKey = stringPreferencesKey("auth_token")
    private val userIdKey = stringPreferencesKey("user_id")
    private val userEmailKey = stringPreferencesKey("user_email")
    private val userNameKey = stringPreferencesKey("user_name")
    private val accountNumberKey = stringPreferencesKey("account_number")
    
    fun getToken(): Flow<String?> = context.dataStore.data.map { it[tokenKey] }
    
    fun getUserId(): Flow<String?> = context.dataStore.data.map { it[userIdKey] }
    
    fun getUserEmail(): Flow<String?> = context.dataStore.data.map { it[userEmailKey] }
    
    fun getUserName(): Flow<String?> = context.dataStore.data.map { it[userNameKey] }
    
    fun getAccountNumber(): Flow<String?> = context.dataStore.data.map { it[accountNumberKey] }
    
    suspend fun saveToken(token: String) {
        context.dataStore.edit { it[tokenKey] = token }
    }
    
    suspend fun saveUserInfo(id: String, email: String, fullName: String) {
        context.dataStore.edit {
            it[userIdKey] = id
            it[userEmailKey] = email
            it[userNameKey] = fullName
        }
    }
    
    suspend fun saveAccountNumber(accountNumber: String) {
        context.dataStore.edit { it[accountNumberKey] = accountNumber }
    }
    
    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
