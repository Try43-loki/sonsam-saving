package com.example.sonam_saving.data.remote.mapper

import com.example.sonam_saving.data.remote.dto.finance.*
import com.example.sonam_saving.domain.model.*
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

/** Money strings ("730.00") -> BigDecimal; never Double. */
private fun money(value: String?): BigDecimal = value?.toBigDecimalOrNull() ?: BigDecimal.ZERO

private fun date(value: String?): LocalDate =
    value?.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: LocalDate.now()

private fun instant(value: Instant?): Instant = value ?: Instant.EPOCH

private fun categoryType(api: String): CategoryType =
    if (api.equals("income", ignoreCase = true)) CategoryType.INCOME else CategoryType.EXPENSE

private fun transferDirection(api: String): TransferDirection =
    if (api.equals("received", ignoreCase = true)) TransferDirection.RECEIVED else TransferDirection.SENT

fun MeDto.toDomain() = UserProfile(
    id = id,
    fullName = fullName,
    email = email,
    phone = phone,
    createdAt = instant(createdAt)
)

fun AccountDto.toDomain() = AccountInfo(
    accountNumber = accountNumber,
    balance = money(balance),
    createdAt = instant(createdAt)
)

fun AccountQrDto.toDomain() = AccountQr(
    accountNumber = accountNumber,
    ownerName = ownerName,
    qrImageBase64 = qrImageBase64
)

fun CategoryDto.toDomain() = Category(
    id = id,
    name = name,
    type = categoryType(type),
    createdAt = instant(createdAt)
)

fun TransactionDto.toDomain() = Transaction(
    id = id,
    amount = money(amount),
    type = TransactionType.fromApi(type),
    source = TransactionSource.fromApi(source),
    categoryId = category?.id.orEmpty(),
    categoryName = category?.name.orEmpty(),
    date = date(date),
    note = note,
    refId = refId,
    createdAt = instant(createdAt)
)

fun RecentTransactionDto.toDomain() = RecentTransaction(
    id = id,
    amount = money(amount),
    type = TransactionType.fromApi(type),
    source = TransactionSource.fromApi(source),
    categoryName = category,
    date = date(date),
    note = note
)

fun DashboardSummaryDto.toDomain() = DashboardSummary(
    totalBalance = money(totalBalance),
    totalIncome = money(totalIncome),
    totalExpense = money(totalExpense),
    period = period
)

fun MonthlyReportDto.toDomain() = MonthlyReport(
    month = month,
    totalIncome = money(totalIncome),
    totalExpense = money(totalExpense),
    netSavings = money(netSavings)
)

fun CategoryBreakdownDto.toDomain() = CategoryBreakdownItem(
    category = category,
    total = money(total),
    count = count,
    percentage = percentage
)

fun CategoryReportDto.toDomain() = CategoryReport(
    type = TransactionType.fromApi(type),
    period = period,
    grandTotal = money(grandTotal),
    breakdown = breakdown.map { it.toDomain() }
)

fun TrendDto.toDomain() = TrendPoint(
    month = month,
    income = money(income),
    expense = money(expense),
    savings = money(savings)
)

fun WeeklyReportDto.toDomain() = WeeklyReport(
    week = week,
    startDate = date(startDate),
    endDate = date(endDate),
    income = money(income),
    expense = money(expense),
    savings = money(savings)
)

fun NotificationDto.toDomain() = AppNotification(
    id = id,
    title = title,
    message = message,
    isRead = isRead,
    createdAt = instant(createdAt)
)

fun NotificationSettingsDto.toDomain() = NotificationSettings(
    transferAlert = transferAlert,
    monthlyReport = monthlyReport,
    lowBalanceAlert = lowBalanceAlert,
    lowBalanceThreshold = money(lowBalanceThreshold)
)

fun TransferHistoryDto.toDomain() = TransferHistoryItem(
    transferId = transferId,
    direction = transferDirection(direction),
    amount = money(amount),
    note = note,
    counterpartName = counterpart.name,
    counterpartAccountNumber = counterpart.accountNumber,
    createdAt = instant(createdAt)
)

fun CreateTransferResponse.toDomain() = TransferResult(
    transferId = transferId,
    amount = money(amount),
    receiverName = receiver.name,
    receiverAccountNumber = receiver.accountNumber,
    newBalance = money(newBalance)
)
