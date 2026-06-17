package com.example.sonam_saving.data.repository

import com.example.sonam_saving.core.event.DataRefreshBus
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.remote.api.*
import com.example.sonam_saving.data.remote.dto.finance.*
import com.example.sonam_saving.data.remote.envelope.safeApiCall
import com.example.sonam_saving.data.remote.mapper.*
import com.example.sonam_saving.domain.model.*
import com.example.sonam_saving.domain.repository.FinanceRepository
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

class ApiFinanceRepository(
    private val userApi: UserApiService,
    private val accountApi: AccountApiService,
    private val categoryApi: CategoryApiService,
    private val transactionApi: TransactionApiService,
    private val transferApi: TransferApiService,
    private val notificationApi: NotificationApiService,
    private val dashboardApi: DashboardApiService,
    private val reportApi: ReportApiService
) : FinanceRepository {

    override suspend fun getUserProfile(): Result<UserProfile> =
        safeApiCall { userApi.getMe() }.mapSuccess { it.toDomain() }

    override suspend fun updateUserProfile(fullName: String, phone: String?): Result<Unit> =
        safeApiCall { userApi.updateMe(UpdateUserRequest(fullName = fullName, phone = phone?.ifBlank { null })) }

    override suspend fun getAccount(): Result<AccountInfo> =
        safeApiCall { accountApi.getAccount() }.mapSuccess { it.toDomain() }

    override suspend fun getAccountQr(): Result<AccountQr> =
        safeApiCall { accountApi.getAccountQr() }.mapSuccess { it.toDomain() }

    override suspend fun getDashboardSummary(month: Int?, year: Int?): Result<DashboardSummary> =
        safeApiCall { dashboardApi.getSummary(month, year) }.mapSuccess { it.toDomain() }

    override suspend fun getRecentTransactions(limit: Int): Result<List<RecentTransaction>> =
        safeApiCall { dashboardApi.getRecent(limit) }.mapSuccess { list -> list.map { it.toDomain() } }

    override suspend fun getTransactions(
        page: Int,
        limit: Int,
        type: TransactionType?,
        source: TransactionSource?,
        categoryId: String?
    ): Result<PagedResult<Transaction>> =
        safeApiCall {
            transactionApi.getTransactions(
                type = type?.apiValue,
                source = source?.apiValue,
                categoryId = categoryId,
                page = page,
                limit = limit
            )
        }.mapSuccess { paged ->
            PagedResult(
                items = paged.items.map { it.toDomain() },
                page = paged.pagination?.page ?: page,
                limit = paged.pagination?.limit ?: limit,
                total = paged.pagination?.total ?: paged.items.size
            )
        }

    override suspend fun getTransactionById(id: String): Result<Transaction> =
        safeApiCall { transactionApi.getTransaction(id) }.mapSuccess { it.toDomain() }

    override suspend fun createTransaction(
        amount: BigDecimal,
        type: TransactionType,
        categoryId: String,
        date: LocalDate,
        note: String?
    ): Result<BigDecimal> =
        safeApiCall {
            transactionApi.createTransaction(
                CreateTransactionRequest(
                    amount = amount,
                    type = type.apiValue,
                    categoryId = categoryId.toLongOrNull() ?: 0L,
                    date = date.toString(),
                    note = note?.ifBlank { null }
                )
            )
        }.mapSuccess { it.newBalance.toBigDecimalOrNull() ?: BigDecimal.ZERO }
            .alsoNotifyOnSuccess()

    override suspend fun updateTransaction(
        id: String,
        amount: BigDecimal?,
        categoryId: String?,
        date: LocalDate?,
        note: String?
    ): Result<Unit> =
        safeApiCall {
            transactionApi.updateTransaction(
                id,
                UpdateTransactionRequest(
                    amount = amount,
                    categoryId = categoryId?.toLongOrNull(),
                    date = date?.toString(),
                    note = note
                )
            )
        }.alsoNotifyOnSuccess()

    override suspend fun deleteTransaction(id: String): Result<Unit> =
        safeApiCall { transactionApi.deleteTransaction(id) }.alsoNotifyOnSuccess()

    override suspend fun getCategories(type: CategoryType): Result<List<Category>> =
        safeApiCall { categoryApi.getCategories(type.apiValue) }.mapSuccess { list -> list.map { it.toDomain() } }

    override suspend fun getMonthlyReport(month: Int?, year: Int?): Result<MonthlyReport> {
        val ym = resolve(month, year)
        return safeApiCall { reportApi.getMonthly(ym.monthValue, ym.year) }.mapSuccess { it.toDomain() }
    }

    override suspend fun getCategoryReport(type: TransactionType, month: Int?, year: Int?): Result<CategoryReport> =
        safeApiCall { reportApi.getCategory(type.apiValue, month, year) }.mapSuccess { it.toDomain() }

    override suspend fun getTrends(months: Int): Result<List<TrendPoint>> =
        safeApiCall { reportApi.getTrends(months) }.mapSuccess { list -> list.map { it.toDomain() } }

    override suspend fun getWeeklyReport(month: Int?, year: Int?): Result<List<WeeklyReport>> {
        val ym = resolve(month, year)
        return safeApiCall { reportApi.getWeekly(ym.monthValue, ym.year) }.mapSuccess { list -> list.map { it.toDomain() } }
    }

    override suspend fun getNotifications(isRead: Boolean?): Result<List<AppNotification>> =
        safeApiCall { notificationApi.getNotifications(isRead = isRead) }
            .mapSuccess { paged -> paged.items.map { it.toDomain() } }

    override suspend fun markNotificationRead(id: String): Result<Unit> =
        safeApiCall { notificationApi.markRead(id) }

    override suspend fun markAllNotificationsRead(): Result<Unit> =
        safeApiCall { notificationApi.markAllRead() }

    override suspend fun getNotificationSettings(): Result<NotificationSettings> =
        safeApiCall { notificationApi.getSettings() }.mapSuccess { it.toDomain() }

    override suspend fun saveNotificationSettings(settings: NotificationSettings): Result<NotificationSettings> =
        safeApiCall {
            notificationApi.saveSettings(
                NotificationSettingsRequest(
                    transferAlert = settings.transferAlert,
                    monthlyReport = settings.monthlyReport,
                    lowBalanceAlert = settings.lowBalanceAlert,
                    lowBalanceThreshold = settings.lowBalanceThreshold
                )
            )
        }.mapSuccess { it.toDomain() }

    override suspend fun getTransferHistory(direction: TransferDirection?): Result<List<TransferHistoryItem>> =
        safeApiCall { transferApi.getHistory(direction = direction?.apiValue) }
            .mapSuccess { list -> list.map { it.toDomain() } }

    override suspend fun createTransfer(
        receiverAccountNumber: String,
        amount: BigDecimal,
        note: String?
    ): Result<TransferResult> =
        safeApiCall {
            transferApi.createTransfer(
                CreateTransferRequest(receiverAccountNumber, amount, note?.ifBlank { null })
            )
        }.mapSuccess { it.toDomain() }
            .alsoNotifyOnSuccess()

    private fun resolve(month: Int?, year: Int?): YearMonth =
        if (month != null && year != null) YearMonth.of(year, month) else YearMonth.now()
}

private fun <T> Result<T>.alsoNotifyOnSuccess(): Result<T> = also {
    if (it is Result.Success) DataRefreshBus.notifyChanged()
}

private inline fun <T, R> Result<T>.mapSuccess(transform: (T) -> R): Result<R> = when (this) {
    is Result.Success -> Result.Success(transform(data))
    is Result.Error -> Result.Error(statusCode, message, error)
    is Result.Unauthorized -> Result.Unauthorized()
    is Result.Loading -> Result.Loading()
}
