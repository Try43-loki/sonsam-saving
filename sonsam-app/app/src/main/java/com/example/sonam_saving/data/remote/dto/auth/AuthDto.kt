package com.example.sonam_saving.data.remote.dto.auth

data class RegisterRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val phone: String? = null
)

data class RegisterResponse(
    val email: String,
    val message: String
)

data class VerifyEmailRequest(
    val email: String,
    val code: String
)

data class VerifyEmailResponse(
    val token: String,
    val user: UserDto,
    val account: AccountDto
)

data class ResendVerificationRequest(
    val email: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val user: UserDto
)

data class ForgotPasswordRequest(
    val email: String
)

data class ResetPasswordRequest(
    val email: String,
    val code: String,
    val newPassword: String
)

data class UserDto(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String? = null,
    val createdAt: String? = null
)

data class AccountDto(
    val accountNumber: String,
    val balance: String,
    val createdAt: String? = null
)
