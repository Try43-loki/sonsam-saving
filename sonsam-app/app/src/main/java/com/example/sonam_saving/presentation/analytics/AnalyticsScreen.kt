package com.example.sonam_saving.presentation.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.domain.model.CategoryBreakdownItem
import com.example.sonam_saving.domain.model.TransactionType
import com.example.sonam_saving.domain.model.TrendPoint
import com.example.sonam_saving.ui.components.*
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.MoneyFormatter
import kotlin.math.min

private val ChartPalette = listOf(
    Color(0xFF2563EB), // blue
    Color(0xFF06B6D4), // cyan
    Color(0xFFF59E0B), // amber
    Color(0xFFEF4444), // red
    Color(0xFF8B5CF6), // violet
    Color(0xFF10B981), // green
)

@Composable
fun AnalyticsScreen(viewModel: AnalyticsViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshIfStale()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScreenTitle("Analytics")
                PeriodSelector(
                    label = state.periodLabel,
                    onPrev = { viewModel.handleIntent(AnalyticsIntent.PrevPeriod) },
                    onNext = { viewModel.handleIntent(AnalyticsIntent.NextPeriod) },
                    nextEnabled = state.canGoNext
                )
            }
        }

        if (state.isLoading) {
            item { CircularProgressIndicator(color = PrimaryBlue) }
            return@LazyColumn
        }

        state.monthly?.let { m ->
            item {
                SonamCard {
                    Text("Net Savings", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    Text(
                        MoneyFormatter.format(m.netSavings),
                        style = MaterialTheme.typography.displaySmall,
                        color = NetSavingsGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatPill("Income", MoneyFormatter.format(m.totalIncome), IncomeBlue)
                        StatPill("Expense", MoneyFormatter.format(m.totalExpense), ExpenseRed)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SonamFilterChip("Expense", state.reportType == TransactionType.EXPENSE) {
                    viewModel.handleIntent(AnalyticsIntent.ToggleReportType(TransactionType.EXPENSE))
                }
                SonamFilterChip("Income", state.reportType == TransactionType.INCOME) {
                    viewModel.handleIntent(AnalyticsIntent.ToggleReportType(TransactionType.INCOME))
                }
            }
        }

        state.categoryReport?.let { report ->
            item { CategoryCard(report.breakdown) }
        }

        item {
            SonamCard {
                Text("6-Month Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                TrendLegend()
                Spacer(Modifier.height(12.dp))
                TrendBarChart(state.trends)
            }
        }

        if (state.weekly.isNotEmpty()) {
            item { WeeklyCard(state.weekly) }
        }
    }
}

@Composable
private fun WeeklyCard(weeks: List<com.example.sonam_saving.domain.model.WeeklyReport>) {
    SonamCard {
        Text("Weekly Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        weeks.forEachIndexed { index, w ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(w.week, style = MaterialTheme.typography.bodyMedium, color = TextDark, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${w.startDate} – ${w.endDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("+${MoneyFormatter.format(w.income)}", style = MaterialTheme.typography.labelMedium, color = IncomeBlue)
                    Text("-${MoneyFormatter.format(w.expense)}", style = MaterialTheme.typography.labelMedium, color = ExpenseRed)
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    MoneyFormatter.format(w.savings),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (w.savings.signum() >= 0) NetSavingsGreen else ExpenseRed,
                    fontWeight = FontWeight.Bold
                )
            }
            if (index != weeks.lastIndex) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = DividerGray)
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun CategoryCard(breakdown: List<CategoryBreakdownItem>) {
    val total = breakdown.sumOf { it.total }
    SonamCard {
        Text("By Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        if (breakdown.isEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text("No data for this period", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            return@SonamCard
        }

        Spacer(Modifier.height(16.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            DonutChart(
                values = breakdown.map { it.percentage.toFloat() },
                colors = ChartPalette,
                centerTop = "Total",
                centerValue = MoneyFormatter.format(total)
            )
        }

        Spacer(Modifier.height(16.dp))
        breakdown.forEachIndexed { index, item ->
            LegendRow(
                color = ChartPalette[index % ChartPalette.size],
                label = item.category,
                percent = "${item.percentage.toInt()}%",
                amount = MoneyFormatter.format(item.total)
            )
            if (index != breakdown.lastIndex) Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun LegendRow(color: Color, label: String, percent: String, amount: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextDark, modifier = Modifier.weight(1f))
        Text(percent, style = MaterialTheme.typography.labelMedium, color = TextMuted)
        Spacer(Modifier.width(12.dp))
        Text(amount, style = MaterialTheme.typography.bodyMedium, color = TextDark, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DonutChart(
    values: List<Float>,
    colors: List<Color>,
    centerTop: String,
    centerValue: String
) {
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(168.dp)) {
            val total = values.sum().takeIf { it > 0f } ?: 1f
            val stroke = 26f
            val gap = 4f
            var start = -90f
            values.forEachIndexed { i, value ->
                val sweep = (value / total) * 360f
                drawArc(
                    color = colors[i % colors.size],
                    startAngle = start + gap / 2,
                    sweepAngle = (sweep - gap).coerceAtLeast(0f),
                    useCenter = false,
                    topLeft = Offset(stroke, stroke),
                    size = Size(size.width - stroke * 2, size.height - stroke * 2),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                start += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(centerTop, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(centerValue, style = MaterialTheme.typography.titleMedium, color = TextDark, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TrendLegend() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        LegendDot(IncomeBlue, "Income")
        LegendDot(ExpenseRed, "Expense")
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun TrendBarChart(points: List<TrendPoint>) {
    val max = points.maxOfOrNull { maxOf(it.income, it.expense) }?.toFloat()?.takeIf { it > 0f } ?: 1f
    Row(
        Modifier.fillMaxWidth().height(120.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        points.forEach { p ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Bar(min(p.income.toFloat() / max, 1f), IncomeBlue)
                    Bar(min(p.expense.toFloat() / max, 1f), ExpenseRed)
                }
                Spacer(Modifier.height(6.dp))
                Text(p.month.take(3), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
        }
    }
}

@Composable
private fun Bar(fraction: Float, color: Color) {
    Box(
        Modifier
            .width(10.dp)
            .height((fraction * 90).dp.coerceAtLeast(3.dp))
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
            .background(color)
    )
}
