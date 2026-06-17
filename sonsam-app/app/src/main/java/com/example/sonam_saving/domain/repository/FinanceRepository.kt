package com.example.sonam_saving.domain.repository

import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.domain.model.*
import java.math.BigDecimal
import java.time.LocalDate

interface FinanceRepository {
    suspend fun getUserProfile(): Result<UserProfile>
    suspend fun updateUserProfile(fullName: String, phone: String?): Result<Unit>
    suspend fun getAccount(): Result<AccountInfo>
    suspend fun getAccountQr(): Result<AccountQr>

    suspend fun getDashboardSummary(month: Int? = null, year: Int? = null): Result<DashboardSummary>
    suspend fun getRecentTransactions(limit: Int = 5): Result<List<RecentTransaction>>

    suspend fun getTransactions(
        page: Int = 1,
        limit: Int = 20,
        type: TransactionType? = null,
        source: TransactionSource? = null,
        categoryId: String? = null
    ): Result<PagedResult<Transaction>>

    suspend fun getTransactionById(id: String): Result<Transaction>

    suspend fun createTransaction(
        amount: BigDecimal,
        type: TransactionType,
        categoryId: String,
        date: LocalDate,
        note: String?
    ): Result<BigDecimal>

    suspend fun updateTransaction(
        id: String,
        amount: BigDecimal?,
        categoryId: String?,
        date: LocalDate?,
        note: String?
    ): Result<Unit>

    suspend fun deleteTransaction(id: String): Result<Unit>

    suspend fun getCategories(type: CategoryType): Result<List<Category>>

    suspend fun getMonthlyReport(month: Int? = null, year: Int? = null): Result<MonthlyReport>
    suspend fun getCategoryReport(type: TransactionType, month: Int? = null, year: Int? = null): Result<CategoryReport>
    suspend fun getTrends(months: Int = 6): Result<List<TrendPoint>>
    suspend fun getWeeklyReport(month: Int? = null, year: Int? = null): Result<List<WeeklyReport>>

    suspend fun getNotifications(isRead: Boolean? = null): Result<List<AppNotification>>
    suspend fun markNotificationRead(id: String): Result<Unit>
    suspend fun markAllNotificationsRead(): Result<Unit>
    suspend fun getNotificationSettings(): Result<NotificationSettings>
    suspend fun saveNotificationSettings(settings: NotificationSettings): Result<NotificationSettings>

    suspend fun getTransferHistory(direction: TransferDirection? = null): Result<List<TransferHistoryItem>>
    suspend fun createTransfer(receiverAccountNumber: String, amount: BigDecimal, note: String?): Result<TransferResult>
}
