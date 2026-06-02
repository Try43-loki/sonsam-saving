package com.example.sonam_saving.data.mock

import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.domain.model.*
import kotlinx.coroutines.delay
import java.math.BigDecimal

/**
 * Stand-in for real repositories while we build UI.
 * Each function matches a future API call documented in ANDROID_APP_INSTRUCTIONS.md.
 */
class MockFinanceRepository {

    // In-memory balance — updated when user "creates" a transaction in the mock add screen
    private var balance: BigDecimal = MockData.account.balance

    suspend fun getUserProfile(): Result<UserProfile> = loadSuccess(MockData.currentUser)

    suspend fun getAccount(): Result<AccountInfo> = loadSuccess(
        MockData.account.copy(balance = balance)
    )

    suspend fun getDashboardSummary(): Result<DashboardSummary> = loadSuccess(MockData.dashboardSummary)

    suspend fun getRecentTransactions(limit: Int = 5): Result<List<RecentTransaction>> =
        loadSuccess(MockData.recentTransactions.take(limit))

    suspend fun getTransactions(
        page: Int = 1,
        limit: Int = 20,
        type: TransactionType? = null
    ): Result<PagedResult<Transaction>> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        var list = MockData.allTransactions
        if (type != null) list = list.filter { it.type == type }
        val start = (page - 1) * limit
        val slice = list.drop(start).take(limit)
        return Result.Success(PagedResult(slice, page, limit, list.size))
    }

    suspend fun getTransactionById(id: String): Result<Transaction> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        val item = MockData.allTransactions.find { it.id == id }
        return if (item != null) Result.Success(item) else Result.Error(message = "Transaction not found")
    }

    suspend fun getCategories(type: CategoryType): Result<List<Category>> =
        loadSuccess(MockData.categories.filter { it.type == type })

    suspend fun getMonthlyReport(): Result<MonthlyReport> = loadSuccess(MockData.monthlyReport)

    suspend fun getCategoryReport(type: TransactionType): Result<CategoryReport> =
        loadSuccess(if (type == TransactionType.EXPENSE) MockData.expenseCategoryReport else MockData.expenseCategoryReport.copy(
            type = TransactionType.INCOME,
            grandTotal = BigDecimal("1000.00"),
            breakdown = listOf(
                CategoryBreakdownItem("Salary", BigDecimal("800.00"), 2, 80.0),
                CategoryBreakdownItem("Freelance", BigDecimal("200.00"), 1, 20.0)
            )
        ))

    suspend fun getTrends(months: Int = 6): Result<List<TrendPoint>> =
        loadSuccess(MockData.trendPoints.takeLast(months))

    suspend fun getNotifications(): Result<List<AppNotification>> =
        loadSuccess(MockData.notifications)

    suspend fun getNotificationSettings(): Result<NotificationSettings> =
        loadSuccess(MockData.notificationSettings)

    suspend fun getAccountQr(): Result<AccountQr> = loadSuccess(MockData.accountQr)

    suspend fun getTransferHistory(): Result<List<TransferHistoryItem>> =
        loadSuccess(MockData.transferHistory)

    /**
     * Pretends POST /transactions succeeded — returns new balance for dashboard refresh.
     */
    suspend fun createTransaction(
        amount: BigDecimal,
        type: TransactionType
    ): Result<BigDecimal> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        balance = when (type) {
            TransactionType.INCOME -> balance + amount
            TransactionType.EXPENSE -> balance - amount
        }
        return Result.Success(balance)
    }

    private suspend fun <T> loadSuccess(data: T): Result<T> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        return Result.Success(data)
    }
}
