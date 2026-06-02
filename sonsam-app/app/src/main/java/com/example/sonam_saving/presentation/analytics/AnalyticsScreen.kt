package com.example.sonam_saving.presentation.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.domain.model.TransactionType
import com.example.sonam_saving.ui.components.SonamCard
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.MoneyFormatter
import kotlin.math.min

/**
 * Charts tab — donut (category breakdown) + simple trends bars from mock reports API shape.
 */
@Composable
fun AnalyticsScreen(viewModel: AnalyticsViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Analytics", style = MaterialTheme.typography.displaySmall, color = TextDark)

        if (state.isLoading) {
            CircularProgressIndicator(color = PrimaryTeal, modifier = Modifier.padding(32.dp))
            return@Column
        }

        state.monthly?.let { m ->
            SonamCard {
                Text(m.month, style = MaterialTheme.typography.titleLarge)
                Text("Income ${MoneyFormatter.format(m.totalIncome)}", color = IncomeGreen)
                Text("Expense ${MoneyFormatter.format(m.totalExpense)}", color = ExpenseRed)
                Text("Net ${MoneyFormatter.format(m.netSavings)}", color = PrimaryTeal)
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.reportType == TransactionType.EXPENSE,
                onClick = { viewModel.handleIntent(AnalyticsIntent.ToggleReportType(TransactionType.EXPENSE)) },
                label = { Text("Expense") }
            )
            FilterChip(
                selected = state.reportType == TransactionType.INCOME,
                onClick = { viewModel.handleIntent(AnalyticsIntent.ToggleReportType(TransactionType.INCOME)) },
                label = { Text("Income") }
            )
        }

        state.categoryReport?.let { report ->
            Spacer(Modifier.height(12.dp))
            SonamCard {
                Text("By Category", style = MaterialTheme.typography.titleLarge)
                DonutChart(report.breakdown.map { it.percentage.toFloat() }, listOf(PrimaryTeal, IncomeGreen, ExpenseRed, WarningOrange))
                report.breakdown.forEach { item ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.category)
                        Text("${item.percentage}% · ${MoneyFormatter.format(item.total)}")
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        SonamCard {
            Text("6-Month Trends", style = MaterialTheme.typography.titleLarge)
            TrendBarChart(state.trends)
        }
    }
}

/** Simple donut drawn with Canvas — no extra chart library for UI preview. */
@Composable
private fun DonutChart(slices: List<Float>, colors: List<Color>) {
    Canvas(modifier = Modifier.size(160.dp).padding(8.dp)) {
        var start = -90f
        val total = slices.sum().takeIf { it > 0f } ?: 1f
        slices.forEachIndexed { i, value ->
            val sweep = (value / total) * 360f
            drawArc(
                color = colors[i % colors.size],
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(size.width * 0.15f, size.height * 0.15f),
                size = Size(size.width * 0.7f, size.height * 0.7f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 28f)
            )
            start += sweep
        }
    }
}

@Composable
private fun TrendBarChart(points: List<com.example.sonam_saving.domain.model.TrendPoint>) {
    val max = points.maxOfOrNull { maxOf(it.income, it.expense) }?.toFloat() ?: 1f
    Row(
        modifier = Modifier.fillMaxWidth().height(120.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        points.forEach { p ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .width(16.dp)
                        .height((min(p.expense.toFloat() / max, 1f) * 80).dp)
                        .background(ExpenseRed, shape = MaterialTheme.shapes.small)
                )
                Spacer(Modifier.height(4.dp))
                Text(p.month.take(3), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
        }
    }
}
