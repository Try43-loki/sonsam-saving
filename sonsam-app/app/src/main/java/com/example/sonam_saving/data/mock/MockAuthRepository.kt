package com.example.sonam_saving.data.mock

import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.domain.model.Account
import com.example.sonam_saving.domain.model.AuthResult
import com.example.sonam_saving.domain.model.User
import kotlinx.coroutines.delay
import java.math.BigDecimal

/**
 * Fake auth for UI preview — any valid-looking login succeeds without calling the server.
 * Replace with [com.example.sonam_saving.data.repository.AuthRepository] when connecting API.
 */
class MockAuthRepository {

    suspend fun login(email: String, password: String): Result<AuthResult> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        return Result.Success(
            AuthResult(
                token = "mock-jwt-token",
                user = MockData.currentUser.let {
                    User(it.id, it.fullName, it.email, it.phone, it.createdAt.toString())
                },
                account = Account(
                    MockData.account.accountNumber,
                    MockData.account.balance,
                    MockData.account.createdAt.toString()
                )
            )
        )
    }

    suspend fun register(fullName: String, email: String, password: String, phone: String?): Result<String> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        return Result.Success(email)
    }

    suspend fun verifyEmail(email: String, code: String): Result<AuthResult> = login(email, code)

    suspend fun resendVerification(email: String): Result<Unit> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        return Result.Success(Unit)
    }

    suspend fun forgotPassword(email: String): Result<Unit> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        return Result.Success(Unit)
    }

    suspend fun resetPassword(email: String, code: String, newPassword: String): Result<Unit> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        return Result.Success(Unit)
    }

    suspend fun logout(): Result<Unit> = Result.Success(Unit)
}
