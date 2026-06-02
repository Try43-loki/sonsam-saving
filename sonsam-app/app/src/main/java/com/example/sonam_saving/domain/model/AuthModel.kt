package com.example.sonam_saving.domain.model

import java.math.BigDecimal

data class User(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String? = null,
    val createdAt: String? = null
)

data class Account(
    val accountNumber: String,
    val balance: BigDecimal,
    val createdAt: String? = null
)

data class AuthResult(
    val token: String,
    val user: User,
    val account: Account? = null
)
