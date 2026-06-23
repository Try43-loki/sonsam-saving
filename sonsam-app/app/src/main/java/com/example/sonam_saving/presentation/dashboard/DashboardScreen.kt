package com.example.sonam_saving.presentation.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardDoubleArrowDown
import androidx.compose.material.icons.filled.KeyboardDoubleArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.sonam_saving.R
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.ui.components.*
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.CategoryIcons
import com.example.sonam_saving.ui.util.MoneyFormatter

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = viewModel(),
    onMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onTransactionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshIfStale()
    }

    when {
        state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PrimaryBlue)
        }
        state.error != null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(state.error!!, color = ExpenseRed)
        }
        else -> DashboardContent(
            state = state,
            onMenu = onMenu,
            onOpenNotifications = onOpenNotifications,
            onAddIncome = onAddIncome,
            onAddExpense = onAddExpense,
            onTransactionClick = onTransactionClick,
            onPrevPeriod = { viewModel.handleIntent(DashboardIntent.PrevPeriod) },
            onNextPeriod = { viewModel.handleIntent(DashboardIntent.NextPeriod) },
            modifier = modifier
        )
    }
}

@Composable
private fun DashboardContent(
    state: DashboardState,
    onMenu: () -> Unit,
    onOpenNotifications: () -> Unit,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onTransactionClick: (String) -> Unit,
    onPrevPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    modifier: Modifier
) {
    val summary = state.summary ?: return

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item { TopBar(onMenu = onMenu, onNotifications = onOpenNotifications) }

        item { Greeting(name = state.firstName, today = state.todayLabel) }

        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Overview", style = MaterialTheme.typography.titleMedium, color = TextOnImage, fontWeight = FontWeight.Bold)
                PeriodSelector(
                    label = state.periodLabel,
                    onPrev = onPrevPeriod,
                    onNext = onNextPeriod,
                    nextEnabled = state.canGoNext
                )
            }
        }

        item {
            BalanceHeroCard(
                balance = MoneyFormatter.format(state.balance),
                income = MoneyFormatter.format(summary.totalIncome),
                expense = MoneyFormatter.format(summary.totalExpense),
                trendText = state.savingsRateText ?: "↑ from last month"
            )
        }

        item {
            SectionTitle("Quick Actions")
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                BigActionTile("Add Income", IncomeBlue, Icons.Filled.KeyboardDoubleArrowUp, onAddIncome, Modifier.weight(1f))
                BigActionTile("Add Expense", ExpenseRed, Icons.Filled.KeyboardDoubleArrowDown, onAddExpense, Modifier.weight(1f))
            }
        }

        item { SectionTitle("Recent Transactions") }

        items(state.recent) { tx ->
            TransactionRow(
                emoji = CategoryIcons.emojiFor(tx.categoryName),
                title = tx.categoryName,
                subtitle = tx.note ?: tx.categoryName,
                meta = tx.date.toString(),
                amount = tx.amount,
                type = tx.type,
                onClick = { onTransactionClick(tx.id) }
            )
        }
    }
}

@Composable
private fun TopBar(onMenu: () -> Unit, onNotifications: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.Menu,
            contentDescription = "Menu",
            tint = TextOnImage,
            modifier = Modifier.size(26.dp).clip(CircleShape).clickable(onClick = onMenu)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            "SANSAM",
            style = MaterialTheme.typography.titleLarge,
            color = PrimaryBlue,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Icon(
            Icons.Outlined.Notifications,
            contentDescription = "Notifications",
            tint = PrimaryBlue,
            modifier = Modifier.size(26.dp).clip(CircleShape).clickable(onClick = onNotifications)
        )
    }
}

@Composable
private fun Greeting(name: String, today: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Good Morning", style = MaterialTheme.typography.labelLarge, color = TextOnImageMuted)
            Text(name, style = MaterialTheme.typography.headlineSmall, color = PrimaryBlue, fontWeight = FontWeight.Bold)
            Text(today, style = MaterialTheme.typography.labelSmall, color = TextOnImageMuted)
        }
        CambodiaFlag()
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = TextOnImage, fontWeight = FontWeight.Bold)
}

@Composable
private fun BigActionTile(
    title: String,
    color: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color)
            .clickable(onClick = onClick)
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(CardWhite),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = color)
        }
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = CardWhite, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun CambodiaFlag() {
    Image(
        painter = painterResource(R.drawable.ic_cambodia),
        contentDescription = "Cambodia",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(width = 32.dp, height = 22.dp)
            .clip(RoundedCornerShape(4.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(4.dp))
    )
}
