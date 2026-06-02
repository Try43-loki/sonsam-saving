package com.example.sonam_saving.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sonam_saving.domain.model.TransactionType
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.MoneyFormatter
import java.math.BigDecimal

/**
 * White card with soft shadow — used for sections on dashboard, settings, etc.
 */
@Composable
fun SonamCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(20.dp), ambientColor = ShadowGray, spotColor = ShadowGray),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), content = content)
    }
}

/**
 * Top hero on dashboard — shows total balance with teal→navy gradient.
 */
@Composable
fun BalanceHeroCard(
    balance: String,
    income: String,
    expense: String,
    savingsRateText: String?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(GradientTealToNavy))
            .padding(24.dp)
    ) {
        Column {
            Text("Total Balance", style = MaterialTheme.typography.bodyMedium, color = CardWhite.copy(alpha = 0.85f))
            Spacer(Modifier.height(8.dp))
            Text(balance, style = MaterialTheme.typography.displayLarge, color = CardWhite)
            savingsRateText?.let {
                Spacer(Modifier.height(4.dp))
                Text(it, style = MaterialTheme.typography.labelMedium, color = CardWhite.copy(alpha = 0.75f))
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Income", style = MaterialTheme.typography.labelSmall, color = CardWhite.copy(0.7f))
                    Text(income, style = MaterialTheme.typography.titleLarge, color = IncomeGreen.copy(alpha = 0.95f))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Expense", style = MaterialTheme.typography.labelSmall, color = CardWhite.copy(0.7f))
                    Text(expense, style = MaterialTheme.typography.titleLarge, color = ExpenseRed.copy(alpha = 0.95f))
                }
            }
        }
    }
}

/**
 * Shows amount with correct color and +/- prefix for income vs expense.
 */
@Composable
fun AmountText(
    amount: BigDecimal,
    type: TransactionType,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleMedium
) {
    val color = when (type) {
        TransactionType.INCOME -> IncomeGreen
        TransactionType.EXPENSE -> ExpenseRed
    }
    Text(
        text = MoneyFormatter.formatSigned(amount, type),
        style = style,
        color = color,
        fontWeight = FontWeight.SemiBold
    )
}

/**
 * Circular emoji badge for a category name in transaction lists.
 */
@Composable
fun CategoryIconBadge(emoji: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(WarmBg),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, style = MaterialTheme.typography.titleLarge)
    }
}

/**
 * Progress row for "Monthly Overview" — label, amount, and bar.
 */
@Composable
fun OverviewProgressRow(
    label: String,
    amount: String,
    progress: Float,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextDark)
            Text(amount, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = DividerGray
        )
    }
}
