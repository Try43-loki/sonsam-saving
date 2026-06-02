package com.example.sonam_saving.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.ui.components.*
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.CategoryIcons
import com.example.sonam_saving.ui.util.MoneyFormatter
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Home tab — balance hero, monthly overview, recent transactions, quick add buttons.
 */
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = viewModel(),
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onTransactionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                DashboardEffect.OpenAddIncome -> onAddIncome()
                DashboardEffect.OpenAddExpense -> onAddExpense()
                is DashboardEffect.OpenTransactionDetail -> onTransactionClick(effect.transactionId)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WarmBg)
    ) {
        when {
            state.isLoading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = PrimaryTeal
            )
            state.error != null -> Text(
                text = state.error!!,
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                color = ExpenseRed
            )
            else -> DashboardContent(
                state = state,
                onAddIncome = onAddIncome,
                onAddExpense = onAddExpense,
                onTransactionClick = onTransactionClick
            )
        }
    }
}

@Composable
private fun DashboardContent(
    state: DashboardState,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onTransactionClick: (String) -> Unit
) {
    val summary = state.summary ?: return

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Good Morning, ${state.firstName} 👋",
                style = MaterialTheme.typography.headlineMedium,
                color = TextDark
            )
            Text(state.todayLabel, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        }

        item {
            BalanceHeroCard(
                balance = MoneyFormatter.format(state.balance),
                income = MoneyFormatter.format(summary.totalIncome),
                expense = MoneyFormatter.format(summary.totalExpense),
                savingsRateText = state.savingsRateText
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onAddIncome,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IncomeGreen)
                ) { Text("Add Income") }
                Button(
                    onClick = onAddExpense,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                ) { Text("Add Expense") }
            }
        }

        item {
            SonamCard {
                Text("Monthly Overview", style = MaterialTheme.typography.titleLarge, color = TextDark)
                Text(summary.period, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                Spacer(Modifier.height(16.dp))
                val income = summary.totalIncome
                val spentProgress = if (income.signum() == 0) 0f
                else summary.totalExpense.divide(income, 2, RoundingMode.HALF_UP).toFloat()
                val saved = summary.totalIncome.subtract(summary.totalExpense)
                val savedProgress = if (income.signum() == 0) 0f
                else saved.divide(income, 2, RoundingMode.HALF_UP).toFloat()
                OverviewProgressRow("Spent", MoneyFormatter.format(summary.totalExpense), spentProgress, ExpenseRed)
                Spacer(Modifier.height(12.dp))
                OverviewProgressRow("Saved", MoneyFormatter.format(saved), savedProgress, IncomeGreen)
            }
        }

        item {
            Text("Recent Transactions", style = MaterialTheme.typography.titleLarge, color = TextDark)
        }

        items(state.recent) { tx ->
            SonamCard(modifier = Modifier.clickable { onTransactionClick(tx.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryIconBadge(CategoryIcons.emojiFor(tx.categoryName))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tx.categoryName, style = MaterialTheme.typography.titleMedium, color = TextDark)
                        tx.note?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = TextMuted) }
                        Text(tx.date.toString(), style = MaterialTheme.typography.labelSmall, color = TextLight)
                    }
                    AmountText(tx.amount, tx.type)
                }
            }
        }
    }
}
