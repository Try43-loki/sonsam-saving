package com.example.sonam_saving.data.repository

import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.local.TokenStore
import com.example.sonam_saving.data.remote.api.AuthApiService
import com.example.sonam_saving.data.remote.dto.auth.*
import com.example.sonam_saving.data.remote.envelope.safeApiCall
import com.example.sonam_saving.domain.model.AuthResult
import com.example.sonam_saving.domain.model.User
import com.example.sonam_saving.domain.model.Account
import java.math.BigDecimal

class AuthRepository(
    private val apiService: AuthApiService,
    private val tokenStore: TokenStore
) {
    
    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        phone: String? = null
    ): Result<String> = safeApiCall {
        apiService.register(
            RegisterRequest(fullName, email, password, phone)
        )
    }.let { result ->
        when (result) {
            is Result.Success -> Result.Success(result.data.email)
            is Result.Error -> Result.Error(result.statusCode, result.message, result.error)
            is Result.Unauthorized -> Result.Unauthorized()
            is Result.Loading -> Result.Loading()
        }
    }
    
    suspend fun verifyEmail(email: String, code: String): Result<AuthResult> = safeApiCall {
        apiService.verifyEmail(VerifyEmailRequest(email, code))
    }.let { result ->
        when (result) {
            is Result.Success -> {
                val data = result.data
                val user = User(
                    id = data.user.id,
                    fullName = data.user.fullName,
                    email = data.user.email,
                    phone = data.user.phone,
                    createdAt = data.user.createdAt
                )
                val account = Account(
                    accountNumber = data.account.accountNumber,
                    balance = BigDecimal(data.account.balance),
                    createdAt = data.account.createdAt
                )
                val authResult = AuthResult(data.token, user, account)
                
                // Save token and user info
                tokenStore.saveToken(data.token)
                tokenStore.saveUserInfo(user.id, user.email, user.fullName)
                tokenStore.saveAccountNumber(account.accountNumber)
                
                Result.Success(authResult)
            }
            is Result.Error -> Result.Error(result.statusCode, result.message, result.error)
            is Result.Unauthorized -> Result.Unauthorized()
            is Result.Loading -> Result.Loading()
        }
    }
    
    suspend fun resendVerification(email: String): Result<Unit> = safeApiCall {
        apiService.resendVerification(ResendVerificationRequest(email))
    }
    
    suspend fun login(email: String, password: String): Result<AuthResult> = safeApiCall {
        apiService.login(LoginRequest(email, password))
    }.let { result ->
        when (result) {
            is Result.Success -> {
                val data = result.data
                val user = User(
                    id = data.user.id,
                    fullName = data.user.fullName,
                    email = data.user.email,
                    phone = data.user.phone,
                    createdAt = data.user.createdAt
                )
                val authResult = AuthResult(data.token, user)
                
                // Save token and user info
                tokenStore.saveToken(data.token)
                tokenStore.saveUserInfo(user.id, user.email, user.fullName)
                
                Result.Success(authResult)
            }
            is Result.Error -> Result.Error(result.statusCode, result.message, result.error)
            is Result.Unauthorized -> Result.Unauthorized()
            is Result.Loading -> Result.Loading()
        }
    }
    
    suspend fun forgotPassword(email: String): Result<Unit> = safeApiCall {
        apiService.forgotPassword(ForgotPasswordRequest(email))
    }
    
    suspend fun resetPassword(
        email: String,
        code: String,
        newPassword: String
    ): Result<Unit> = safeApiCall {
        apiService.resetPassword(ResetPasswordRequest(email, code, newPassword))
    }
    
    suspend fun logout(): Result<Unit> = safeApiCall {
        apiService.logout()
    }.let { result ->
        when (result) {
            is Result.Success -> {
                tokenStore.clearAll()
                Result.Success(Unit)
            }
            is Result.Error -> Result.Error(result.statusCode, result.message, result.error)
            is Result.Unauthorized -> Result.Unauthorized()
            is Result.Loading -> Result.Loading()
        }
    }
}
