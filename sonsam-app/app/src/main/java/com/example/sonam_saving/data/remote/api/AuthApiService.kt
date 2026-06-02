package com.example.sonam_saving.data.remote.api

import com.example.sonam_saving.data.remote.dto.auth.*
import com.example.sonam_saving.data.remote.envelope.ApiEnvelope
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): ApiEnvelope<RegisterResponse>
    
    @POST("auth/verify-email")
    suspend fun verifyEmail(
        @Body request: VerifyEmailRequest
    ): ApiEnvelope<VerifyEmailResponse>
    
    @POST("auth/resend-verification")
    suspend fun resendVerification(
        @Body request: ResendVerificationRequest
    ): ApiEnvelope<Unit>
    
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): ApiEnvelope<LoginResponse>
    
    @POST("auth/forgot-password")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequest
    ): ApiEnvelope<Unit>
    
    @POST("auth/reset-password")
    suspend fun resetPassword(
        @Body request: ResetPasswordRequest
    ): ApiEnvelope<Unit>
    
    @POST("auth/logout")
    suspend fun logout(): ApiEnvelope<Unit>
}
