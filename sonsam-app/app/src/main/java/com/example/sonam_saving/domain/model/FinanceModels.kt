package com.example.sonam_saving.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

/**
 * Domain types mirror ANDROID_APP_INSTRUCTIONS.md — same field meaning as API `data` payloads.
 * UI and ViewModels only use these models, never raw JSON.
 */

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

/** GET /users/me */
data class UserProfile(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String?,
    val createdAt: Instant
)

/** GET /account/me */
data class AccountInfo(
    val accountNumber: String,
    val balance: BigDecimal,
    val createdAt: Instant
)

/** GET /dashboard/summary */
data class DashboardSummary(
    val totalBalance: BigDecimal,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val period: String
)

/** GET /dashboard/recent — category is a plain string here (not an object). */
data class RecentTransaction(
    val id: String,
    val amount: BigDecimal,
    val type: TransactionType,
    val source: TransactionSource,
    val categoryName: String,
    val date: LocalDate,
    val note: String?
)

/** GET /transactions list item */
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

/** GET /categories */
data class Category(
    val id: String,
    val name: String,
    val type: CategoryType,
    val createdAt: Instant,
    val isProtected: Boolean = name == "Transfer In" || name == "Transfer Out"
)

/** GET /reports/monthly */
data class MonthlyReport(
    val month: String,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val netSavings: BigDecimal
)

/** GET /reports/category breakdown slice */
data class CategoryBreakdownItem(
    val category: String,
    val total: BigDecimal,
    val count: Int,
    val percentage: Double
)

/** GET /reports/category */
data class CategoryReport(
    val type: TransactionType,
    val period: String,
    val grandTotal: BigDecimal,
    val breakdown: List<CategoryBreakdownItem>
)

/** GET /reports/trends */
data class TrendPoint(
    val month: String,
    val income: BigDecimal,
    val expense: BigDecimal,
    val savings: BigDecimal
)

/** GET /notifications item */
data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val isRead: Boolean,
    val createdAt: Instant
)

/** POST /notifications/settings — also cached locally because API has no GET */
data class NotificationSettings(
    val transferAlert: Boolean,
    val monthlyReport: Boolean,
    val lowBalanceAlert: Boolean,
    val lowBalanceThreshold: BigDecimal
)

/** GET /account/qr */
data class AccountQr(
    val accountNumber: String,
    val ownerName: String,
    val qrImageBase64: String
)

/** GET /transfer/history item */
data class TransferHistoryItem(
    val transferId: String,
    val direction: TransferDirection,
    val amount: BigDecimal,
    val note: String?,
    val counterpartName: String,
    val counterpartAccountNumber: String,
    val createdAt: Instant
)

/** Paginated list wrapper used by transactions and notifications */
data class PagedResult<T>(
    val items: List<T>,
    val page: Int,
    val limit: Int,
    val total: Int
)
