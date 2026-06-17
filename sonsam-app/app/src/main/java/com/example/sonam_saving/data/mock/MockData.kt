package com.example.sonam_saving.data.mock

import com.example.sonam_saving.domain.model.*
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

object MockData {

    private fun instant(iso: String) = Instant.parse(iso)

    val currentUser = UserProfile(
        id = "1",
        fullName = "John Doe",
        email = "john@example.com",
        phone = "012345678",
        createdAt = instant("2026-04-29T04:43:29.250Z")
    )

    val account = AccountInfo(
        accountNumber = "ACC-20260429-00001",
        balance = BigDecimal("730.00"),
        createdAt = instant("2026-04-29T04:43:29.568Z")
    )

    val dashboardSummary = DashboardSummary(
        totalBalance = BigDecimal("730.00"),
        totalIncome = BigDecimal("1000.00"),
        totalExpense = BigDecimal("270.00"),
        period = "May 2026"
    )

    val recentTransactions = listOf(
        RecentTransaction("10", BigDecimal("15.50"), TransactionType.EXPENSE, TransactionSource.MANUAL, "Food", LocalDate.parse("2026-05-03"), "Lunch"),
        RecentTransaction("9", BigDecimal("500.00"), TransactionType.INCOME, TransactionSource.MANUAL, "Salary", LocalDate.parse("2026-05-01"), "Monthly salary"),
        RecentTransaction("8", BigDecimal("20.00"), TransactionType.EXPENSE, TransactionSource.TRANSFER, "Transfer Out", LocalDate.parse("2026-04-28"), "Coffee treat"),
        RecentTransaction("7", BigDecimal("45.00"), TransactionType.EXPENSE, TransactionSource.MANUAL, "Transport", LocalDate.parse("2026-04-27"), null),
        RecentTransaction("6", BigDecimal("120.00"), TransactionType.EXPENSE, TransactionSource.MANUAL, "Shopping", LocalDate.parse("2026-04-25"), "Groceries")
    )

    val categories = listOf(
        Category("1", "Salary", CategoryType.INCOME, instant("2026-04-29T05:00:00.000Z")),
        Category("2", "Freelance", CategoryType.INCOME, instant("2026-04-29T05:00:00.000Z")),
        Category("3", "Gift", CategoryType.INCOME, instant("2026-04-29T05:00:00.000Z")),
        Category("4", "Transfer In", CategoryType.INCOME, instant("2026-04-29T05:00:00.000Z"), isProtected = true),
        Category("5", "Food", CategoryType.EXPENSE, instant("2026-04-29T05:00:00.000Z")),
        Category("6", "Transport", CategoryType.EXPENSE, instant("2026-04-29T05:00:00.000Z")),
        Category("7", "Shopping", CategoryType.EXPENSE, instant("2026-04-29T05:00:00.000Z")),
        Category("8", "Bills", CategoryType.EXPENSE, instant("2026-04-29T05:00:00.000Z")),
        Category("9", "Transfer Out", CategoryType.EXPENSE, instant("2026-04-29T05:00:00.000Z"), isProtected = true)
    )

    val allTransactions = listOf(
        Transaction("10", BigDecimal("15.50"), TransactionType.EXPENSE, TransactionSource.MANUAL, "5", "Food", LocalDate.parse("2026-05-03"), "Lunch", null, instant("2026-05-03T12:30:00.000Z")),
        Transaction("9", BigDecimal("500.00"), TransactionType.INCOME, TransactionSource.MANUAL, "1", "Salary", LocalDate.parse("2026-05-01"), "Monthly salary", null, instant("2026-05-01T09:00:00.000Z")),
        Transaction("8", BigDecimal("20.00"), TransactionType.EXPENSE, TransactionSource.TRANSFER, "9", "Transfer Out", LocalDate.parse("2026-04-28"), "Coffee treat", "5", instant("2026-04-28T14:00:00.000Z")),
        Transaction("7", BigDecimal("45.00"), TransactionType.EXPENSE, TransactionSource.MANUAL, "6", "Transport", LocalDate.parse("2026-04-27"), null, null, instant("2026-04-27T08:15:00.000Z")),
        Transaction("6", BigDecimal("120.00"), TransactionType.EXPENSE, TransactionSource.MANUAL, "7", "Shopping", LocalDate.parse("2026-04-25"), "Groceries", null, instant("2026-04-25T18:45:00.000Z")),
        Transaction("5", BigDecimal("80.00"), TransactionType.EXPENSE, TransactionSource.MANUAL, "8", "Bills", LocalDate.parse("2026-04-20"), "Electricity", null, instant("2026-04-20T11:00:00.000Z")),
        Transaction("4", BigDecimal("200.00"), TransactionType.INCOME, TransactionSource.MANUAL, "2", "Freelance", LocalDate.parse("2026-04-15"), "Design project", null, instant("2026-04-15T16:30:00.000Z")),
        Transaction("3", BigDecimal("35.00"), TransactionType.EXPENSE, TransactionSource.MANUAL, "5", "Food", LocalDate.parse("2026-04-10"), "Dinner", null, instant("2026-04-10T20:00:00.000Z"))
    )

    val monthlyReport = MonthlyReport(
        month = "May 2026",
        totalIncome = BigDecimal("1000.00"),
        totalExpense = BigDecimal("270.00"),
        netSavings = BigDecimal("730.00")
    )

    val expenseCategoryReport = CategoryReport(
        type = TransactionType.EXPENSE,
        period = "May 2026",
        grandTotal = BigDecimal("270.00"),
        breakdown = listOf(
            CategoryBreakdownItem("Food", BigDecimal("120.00"), 8, 44.4),
            CategoryBreakdownItem("Transport", BigDecimal("70.00"), 5, 25.9),
            CategoryBreakdownItem("Shopping", BigDecimal("50.00"), 3, 18.5),
            CategoryBreakdownItem("Bills", BigDecimal("30.00"), 2, 11.2)
        )
    )

    val trendPoints = listOf(
        TrendPoint("Dec 2025", BigDecimal("800.00"), BigDecimal("600.00"), BigDecimal("200.00")),
        TrendPoint("Jan 2026", BigDecimal("900.00"), BigDecimal("550.00"), BigDecimal("350.00")),
        TrendPoint("Feb 2026", BigDecimal("950.00"), BigDecimal("480.00"), BigDecimal("470.00")),
        TrendPoint("Mar 2026", BigDecimal("1000.00"), BigDecimal("520.00"), BigDecimal("480.00")),
        TrendPoint("Apr 2026", BigDecimal("980.00"), BigDecimal("400.00"), BigDecimal("580.00")),
        TrendPoint("May 2026", BigDecimal("1000.00"), BigDecimal("270.00"), BigDecimal("730.00"))
    )

    val weeklyReport = listOf(
        WeeklyReport("Week 1", LocalDate.parse("2026-05-01"), LocalDate.parse("2026-05-07"), BigDecimal("500.00"), BigDecimal("90.00"), BigDecimal("410.00")),
        WeeklyReport("Week 2", LocalDate.parse("2026-05-08"), LocalDate.parse("2026-05-14"), BigDecimal("200.00"), BigDecimal("75.00"), BigDecimal("125.00")),
        WeeklyReport("Week 3", LocalDate.parse("2026-05-15"), LocalDate.parse("2026-05-21"), BigDecimal("0.00"), BigDecimal("60.00"), BigDecimal("-60.00")),
        WeeklyReport("Week 4", LocalDate.parse("2026-05-22"), LocalDate.parse("2026-05-28"), BigDecimal("300.00"), BigDecimal("45.00"), BigDecimal("255.00"))
    )

    val notifications = listOf(
        AppNotification("1", "Transfer Received", "You received 20.00 from Jane Doe", false, instant("2026-05-10T14:00:00.000Z")),
        AppNotification("2", "Low Balance Alert", "Your balance is below 50.00", true, instant("2026-05-08T09:00:00.000Z")),
        AppNotification("3", "Monthly Report", "Your May 2026 summary is ready", true, instant("2026-05-01T08:00:00.000Z"))
    )

    val notificationSettings = NotificationSettings(
        transferAlert = true,
        monthlyReport = true,
        lowBalanceAlert = true,
        lowBalanceThreshold = BigDecimal("50.00")
    )

    val accountQr = AccountQr(
        accountNumber = account.accountNumber,
        ownerName = currentUser.fullName,
        qrImageBase64 = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=="
    )

    val transferHistory = listOf(
        TransferHistoryItem("5", TransferDirection.SENT, BigDecimal("20.00"), "Treat for coffee", "Jane Doe", "ACC-20260429-00002", instant("2026-05-10T14:00:00.000Z")),
        TransferHistoryItem("4", TransferDirection.RECEIVED, BigDecimal("50.00"), null, "Mike Smith", "ACC-20260415-00003", instant("2026-05-05T10:30:00.000Z"))
    )

    /** Simulates a short network delay so loading states are visible during UI review. */
    const val MOCK_LOAD_DELAY_MS = 400L
}
