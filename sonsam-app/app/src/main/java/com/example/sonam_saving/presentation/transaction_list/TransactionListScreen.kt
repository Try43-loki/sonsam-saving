package com.example.sonam_saving.presentation.transaction_list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.domain.model.TransactionType
import com.example.sonam_saving.ui.components.AmountText
import com.example.sonam_saving.ui.components.CategoryIconBadge
import com.example.sonam_saving.ui.components.SonamCard
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.CategoryIcons
import java.time.format.DateTimeFormatter

/**
 * Transactions tab — filter chips + scrollable list (mock pagination).
 */
@Composable
fun TransactionListScreen(
    onTransactionClick: (String) -> Unit,
    viewModel: TransactionListViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmBg)
            .padding(20.dp)
    ) {
        Text("Transactions", style = MaterialTheme.typography.displaySmall, color = TextDark)
        Spacer(Modifier.height(12.dp))

        // Filter row — maps to API ?type=income|expense
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip("All", state.filterType == null) {
                viewModel.handleIntent(TransactionListIntent.FilterByType(null))
            }
            FilterChip("Income", state.filterType == TransactionType.INCOME) {
                viewModel.handleIntent(TransactionListIntent.FilterByType(TransactionType.INCOME))
            }
            FilterChip("Expense", state.filterType == TransactionType.EXPENSE) {
                viewModel.handleIntent(TransactionListIntent.FilterByType(TransactionType.EXPENSE))
            }
        }

        Spacer(Modifier.height(16.dp))

        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator(color = PrimaryTeal)
            }
            state.error != null -> Text(state.error!!, color = ExpenseRed)
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.items) { tx ->
                    SonamCard(modifier = Modifier.clickable { onTransactionClick(tx.id) }) {
                        Row {
                            CategoryIconBadge(CategoryIcons.emojiFor(tx.categoryName))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(tx.categoryName, style = MaterialTheme.typography.titleMedium)
                                tx.note?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = TextMuted) }
                                Text(
                                    tx.createdAt.atZone(java.time.ZoneId.systemDefault())
                                        .format(DateTimeFormatter.ofPattern("hh:mm a")),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextLight
                                )
                            }
                            AmountText(tx.amount, tx.type)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = RoundedCornerShape(16.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = PrimaryTeal,
            selectedLabelColor = CardWhite
        )
    )
}
