package com.example.sonam_saving.ui.util

import com.example.sonam_saving.domain.model.TransactionType
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

/**
 * Formats money the same way everywhere in the app.
 * API sends amounts as strings; we keep BigDecimal internally and show "$730.00" style text.
 */
object MoneyFormatter {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    fun format(amount: BigDecimal): String = currencyFormat.format(amount)

    /**
     * Used on transaction rows — income gets a green "+" prefix, expense gets a red "-" prefix.
     */
    fun formatSigned(amount: BigDecimal, type: TransactionType): String {
        val prefix = when (type) {
            TransactionType.INCOME -> "+"
            TransactionType.EXPENSE -> "-"
        }
        return "$prefix${format(amount)}"
    }

    /**
     * Savings rate shown on dashboard hero: (income - expense) / income * 100.
     * Returns null when income is zero so we do not divide by zero.
     */
    fun savingsRatePercent(income: BigDecimal, expense: BigDecimal): Int? {
        if (income.signum() == 0) return null
        val saved = income.subtract(expense)
        return saved.multiply(BigDecimal(100))
            .divide(income, 0, java.math.RoundingMode.HALF_UP)
            .toInt()
    }
}
