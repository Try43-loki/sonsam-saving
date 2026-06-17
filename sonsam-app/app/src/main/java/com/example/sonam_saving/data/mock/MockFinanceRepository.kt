package com.example.sonam_saving.data.mock

import com.example.sonam_saving.core.event.DataRefreshBus
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.domain.model.*
import com.example.sonam_saving.domain.repository.FinanceRepository
import kotlinx.coroutines.delay
import java.math.BigDecimal
import java.time.LocalDate
import java.time.Month
import java.util.Locale

class MockFinanceRepository : FinanceRepository {

    private var balance: BigDecimal = MockData.account.balance
    private var user: UserProfile = MockData.currentUser

    override suspend fun getUserProfile(): Result<UserProfile> = loadSuccess(user)

    override suspend fun updateUserProfile(fullName: String, phone: String?): Result<Unit> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        user = user.copy(fullName = fullName, phone = phone?.ifBlank { null })
        return Result.Success(Unit)
    }

    override suspend fun getAccount(): Result<AccountInfo> = loadSuccess(
        MockData.account.copy(balance = balance)
    )

    override suspend fun getAccountQr(): Result<AccountQr> = loadSuccess(MockData.accountQr)

    override suspend fun getDashboardSummary(month: Int?, year: Int?): Result<DashboardSummary> =
        loadSuccess(MockData.dashboardSummary.copy(period = periodLabel(month, year)))

    override suspend fun getRecentTransactions(limit: Int): Result<List<RecentTransaction>> =
        loadSuccess(MockData.recentTransactions.take(limit))

    override suspend fun getTransactions(
        page: Int,
        limit: Int,
        type: TransactionType?,
        source: TransactionSource?,
        categoryId: String?
    ): Result<PagedResult<Transaction>> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        var list = MockData.allTransactions
        if (type != null) list = list.filter { it.type == type }
        if (source != null) list = list.filter { it.source == source }
        if (categoryId != null) list = list.filter { it.categoryId == categoryId }
        val start = (page - 1) * limit
        val slice = list.drop(start).take(limit)
        return Result.Success(PagedResult(slice, page, limit, list.size))
    }

    override suspend fun getTransactionById(id: String): Result<Transaction> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        val item = MockData.allTransactions.find { it.id == id }
        return if (item != null) Result.Success(item) else Result.Error(message = "Transaction not found")
    }

    override suspend fun createTransaction(
        amount: BigDecimal,
        type: TransactionType,
        categoryId: String,
        date: LocalDate,
        note: String?
    ): Result<BigDecimal> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        balance = when (type) {
            TransactionType.INCOME -> balance + amount
            TransactionType.EXPENSE -> balance - amount
        }
        DataRefreshBus.notifyChanged()
        return Result.Success(balance)
    }

    override suspend fun updateTransaction(
        id: String,
        amount: BigDecimal?,
        categoryId: String?,
        date: LocalDate?,
        note: String?
    ): Result<Unit> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        DataRefreshBus.notifyChanged()
        return Result.Success(Unit)
    }

    override suspend fun deleteTransaction(id: String): Result<Unit> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        DataRefreshBus.notifyChanged()
        return Result.Success(Unit)
    }

    override suspend fun getCategories(type: CategoryType): Result<List<Category>> =
        loadSuccess(MockData.categories.filter { it.type == type })

    override suspend fun getMonthlyReport(month: Int?, year: Int?): Result<MonthlyReport> =
        loadSuccess(MockData.monthlyReport.copy(month = periodLabel(month, year)))

    override suspend fun getCategoryReport(
        type: TransactionType,
        month: Int?,
        year: Int?
    ): Result<CategoryReport> =
        loadSuccess(
            if (type == TransactionType.EXPENSE) MockData.expenseCategoryReport.copy(period = periodLabel(month, year))
            else MockData.expenseCategoryReport.copy(
                type = TransactionType.INCOME,
                period = periodLabel(month, year),
                grandTotal = BigDecimal("1000.00"),
                breakdown = listOf(
                    CategoryBreakdownItem("Salary", BigDecimal("800.00"), 2, 80.0),
                    CategoryBreakdownItem("Freelance", BigDecimal("200.00"), 1, 20.0)
                )
            )
        )

    override suspend fun getTrends(months: Int): Result<List<TrendPoint>> =
        loadSuccess(MockData.trendPoints.takeLast(months))

    override suspend fun getWeeklyReport(month: Int?, year: Int?): Result<List<WeeklyReport>> =
        loadSuccess(MockData.weeklyReport)

    override suspend fun getNotifications(isRead: Boolean?): Result<List<AppNotification>> =
        loadSuccess(
            if (isRead == null) MockData.notifications
            else MockData.notifications.filter { it.isRead == isRead }
        )

    override suspend fun markNotificationRead(id: String): Result<Unit> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        return Result.Success(Unit)
    }

    override suspend fun markAllNotificationsRead(): Result<Unit> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        return Result.Success(Unit)
    }

    override suspend fun getNotificationSettings(): Result<NotificationSettings> =
        loadSuccess(MockData.notificationSettings)

    override suspend fun saveNotificationSettings(settings: NotificationSettings): Result<NotificationSettings> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        return Result.Success(settings)
    }

    override suspend fun getTransferHistory(direction: TransferDirection?): Result<List<TransferHistoryItem>> =
        loadSuccess(
            if (direction == null) MockData.transferHistory
            else MockData.transferHistory.filter { it.direction == direction }
        )

    override suspend fun createTransfer(
        receiverAccountNumber: String,
        amount: BigDecimal,
        note: String?
    ): Result<TransferResult> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        balance -= amount
        DataRefreshBus.notifyChanged()
        return Result.Success(
            TransferResult(
                transferId = "mock-${System.currentTimeMillis()}",
                amount = amount,
                receiverName = "Jane Doe",
                receiverAccountNumber = receiverAccountNumber,
                newBalance = balance
            )
        )
    }

    private suspend fun <T> loadSuccess(data: T): Result<T> {
        delay(MockData.MOCK_LOAD_DELAY_MS)
        return Result.Success(data)
    }

    private fun periodLabel(month: Int?, year: Int?): String {
        if (month == null || year == null) return "All time"
        val name = Month.of(month).getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())
        return "$name $year"
    }
}
