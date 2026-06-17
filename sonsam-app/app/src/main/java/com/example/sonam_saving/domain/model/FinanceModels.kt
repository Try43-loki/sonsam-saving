package com.example.sonam_saving.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

enum class TransactionType(val apiValue: String) {
    INCOME("income"),
    EXPENSE("expense");

    companion object {
        fun fromApi(value: String): TransactionType =
            entries.first { it.apiValue == value }
    }
}

enum class TransactionSource(val apiValue: String) {
    MANUAL("manual"),
    TRANSFER("transfer");

    companion object {
        fun fromApi(value: String): TransactionSource =
            entries.first { it.apiValue == value }
    }
}

enum class CategoryType(val apiValue: String) {
    INCOME("income"),
    EXPENSE("expense")
}

enum class TransferDirection(val apiValue: String) {
    SENT("sent"),
    RECEIVED("received")
}

data class UserProfile(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String?,
    val createdAt: Instant
)

data class AccountInfo(
    val accountNumber: String,
    val balance: BigDecimal,
    val createdAt: Instant
)

data class DashboardSummary(
    val totalBalance: BigDecimal,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val period: String
)

data class RecentTransaction(
    val id: String,
    val amount: BigDecimal,
    val type: TransactionType,
    val source: TransactionSource,
    val categoryName: String,
    val date: LocalDate,
    val note: String?
)

data class Transaction(
    val id: String,
    val amount: BigDecimal,
    val type: TransactionType,
    val source: TransactionSource,
    val categoryId: String,
    val categoryName: String,
    val date: LocalDate,
    val note: String?,
    val refId: String?,
    val createdAt: Instant
)

data class Category(
    val id: String,
    val name: String,
    val type: CategoryType,
    val createdAt: Instant,
    val isProtected: Boolean = name == "Transfer In" || name == "Transfer Out"
)

data class MonthlyReport(
    val month: String,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val netSavings: BigDecimal
)

data class CategoryBreakdownItem(
    val category: String,
    val total: BigDecimal,
    val count: Int,
    val percentage: Double
)

data class CategoryReport(
    val type: TransactionType,
    val period: String,
    val grandTotal: BigDecimal,
    val breakdown: List<CategoryBreakdownItem>
)

data class TrendPoint(
    val month: String,
    val income: BigDecimal,
    val expense: BigDecimal,
    val savings: BigDecimal
)

data class WeeklyReport(
    val week: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val income: BigDecimal,
    val expense: BigDecimal,
    val savings: BigDecimal
)

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val isRead: Boolean,
    val createdAt: Instant
)

data class NotificationSettings(
    val transferAlert: Boolean,
    val monthlyReport: Boolean,
    val lowBalanceAlert: Boolean,
    val lowBalanceThreshold: BigDecimal
)

data class AccountQr(
    val accountNumber: String,
    val ownerName: String,
    val qrImageBase64: String
)

data class TransferResult(
    val transferId: String,
    val amount: BigDecimal,
    val receiverName: String,
    val receiverAccountNumber: String,
    val newBalance: BigDecimal
)

data class TransferHistoryItem(
    val transferId: String,
    val direction: TransferDirection,
    val amount: BigDecimal,
    val note: String?,
    val counterpartName: String,
    val counterpartAccountNumber: String,
    val createdAt: Instant
)

data class PagedResult<T>(
    val items: List<T>,
    val page: Int,
    val limit: Int,
    val total: Int
)
