package com.example.sonam_saving.data.remote.dto.finance

import java.math.BigDecimal
import java.time.Instant

/** Generic paginated payload: { items: [...], pagination: {...} } */
data class PaginatedDto<T>(
    val items: List<T> = emptyList(),
    val pagination: PaginationDto? = null
)

data class PaginationDto(
    val page: Int = 1,
    val limit: Int = 20,
    val total: Int = 0
)

// ---- User ----
data class MeDto(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String? = null,
    val createdAt: Instant? = null
)

data class UpdateUserRequest(
    val fullName: String? = null,
    val phone: String? = null
)

// ---- Account ----
data class AccountDto(
    val accountNumber: String,
    val balance: String,
    val createdAt: Instant? = null
)

data class AccountQrDto(
    val accountNumber: String,
    val ownerName: String,
    val qrImageBase64: String
)

// ---- Category ----
data class CategoryDto(
    val id: String,
    val name: String,
    val type: String,
    val createdAt: Instant? = null
)

// ---- Transaction ----
data class CategoryRefDto(
    val id: String,
    val name: String
)

data class TransactionDto(
    val id: String,
    val amount: String,
    val type: String,
    val source: String,
    val category: CategoryRefDto? = null,
    val date: String,
    val note: String? = null,
    val refId: String? = null,
    val createdAt: Instant? = null
)

data class CreateTransactionRequest(
    val amount: BigDecimal,
    val type: String,
    val categoryId: Long,
    val date: String,
    val note: String? = null
)

data class UpdateTransactionRequest(
    val amount: BigDecimal? = null,
    val categoryId: Long? = null,
    val date: String? = null,
    val note: String? = null
)

data class CreateTransactionResponse(
    val id: String,
    val amount: String,
    val type: String,
    val source: String,
    val newBalance: String
)

// ---- Transfer ----
data class CreateTransferRequest(
    val receiverAccountNumber: String,
    val amount: BigDecimal,
    val note: String? = null
)

data class TransferReceiverDto(
    val accountNumber: String,
    val name: String
)

data class CreateTransferResponse(
    val transferId: String,
    val amount: String,
    val receiver: TransferReceiverDto,
    val newBalance: String
)

data class TransferHistoryDto(
    val transferId: String,
    val direction: String,
    val amount: String,
    val note: String? = null,
    val counterpart: TransferReceiverDto,
    val createdAt: Instant? = null
)

// ---- Notification ----
data class NotificationDto(
    val id: String,
    val title: String,
    val message: String,
    val isRead: Boolean,
    val createdAt: Instant? = null
)

data class NotificationSettingsRequest(
    val transferAlert: Boolean,
    val monthlyReport: Boolean,
    val lowBalanceAlert: Boolean,
    val lowBalanceThreshold: BigDecimal
)

data class NotificationSettingsDto(
    val transferAlert: Boolean,
    val monthlyReport: Boolean,
    val lowBalanceAlert: Boolean,
    val lowBalanceThreshold: String
)

// ---- Dashboard ----
data class DashboardSummaryDto(
    val totalBalance: String,
    val totalIncome: String,
    val totalExpense: String,
    val period: String
)

data class RecentTransactionDto(
    val id: String,
    val amount: String,
    val type: String,
    val source: String,
    val category: String,
    val date: String,
    val note: String? = null
)

// ---- Reports ----
data class MonthlyReportDto(
    val month: String,
    val totalIncome: String,
    val totalExpense: String,
    val netSavings: String
)

data class CategoryBreakdownDto(
    val category: String,
    val total: String,
    val count: Int,
    val percentage: Double
)

data class CategoryReportDto(
    val type: String,
    val period: String,
    val grandTotal: String,
    val breakdown: List<CategoryBreakdownDto> = emptyList()
)

data class TrendDto(
    val month: String,
    val income: String,
    val expense: String,
    val savings: String
)

data class WeeklyReportDto(
    val week: String,
    val startDate: String,
    val endDate: String,
    val income: String,
    val expense: String,
    val savings: String
)
