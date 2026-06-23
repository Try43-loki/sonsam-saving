package com.example.sonam_saving.presentation.transaction_list

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.domain.model.TransactionSource
import com.example.sonam_saving.domain.model.TransactionType
import com.example.sonam_saving.ui.components.*
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.CategoryIcons
import java.time.format.DateTimeFormatter

@Composable
fun TransactionListScreen(
    onTransactionClick: (String) -> Unit,
    viewModel: TransactionListViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val timeFormat = remember { DateTimeFormatter.ofPattern("hh:mm a") }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshIfStale()
    }

    SonamScreen {
        ScreenTitle("Transactions", "Filter by type or tap to view details")

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SonamFilterChip("All", state.filterType == null) {
                viewModel.handleIntent(TransactionListIntent.FilterByType(null))
            }
            SonamFilterChip("Income", state.filterType == TransactionType.INCOME) {
                viewModel.handleIntent(TransactionListIntent.FilterByType(TransactionType.INCOME))
            }
            SonamFilterChip("Expense", state.filterType == TransactionType.EXPENSE) {
                viewModel.handleIntent(TransactionListIntent.FilterByType(TransactionType.EXPENSE))
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SonamFilterChip("Any source", state.filterSource == null) {
                viewModel.handleIntent(TransactionListIntent.FilterBySource(null))
            }
            SonamFilterChip("Manual", state.filterSource == TransactionSource.MANUAL) {
                viewModel.handleIntent(TransactionListIntent.FilterBySource(TransactionSource.MANUAL))
            }
            SonamFilterChip("Transfer", state.filterSource == TransactionSource.TRANSFER) {
                viewModel.handleIntent(TransactionListIntent.FilterBySource(TransactionSource.TRANSFER))
            }
        }

        Spacer(Modifier.height(8.dp))

        CategoryFilterDropdown(
            categories = state.categories,
            selectedName = state.selectedCategoryName,
            onSelect = { viewModel.handleIntent(TransactionListIntent.FilterByCategory(it)) }
        )

        Spacer(Modifier.height(16.dp))

        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
            state.error != null -> Text(state.error!!, color = ExpenseRed)
            state.items.isEmpty() -> Text("No transactions yet", color = TextOnImageMuted, modifier = Modifier.padding(top = 24.dp))
            else -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                items(state.items, key = { it.id }) { tx ->
                    TransactionRow(
                        emoji = CategoryIcons.emojiFor(tx.categoryName),
                        title = tx.categoryName,
                        subtitle = tx.note.orEmpty().ifBlank { tx.type.name.lowercase().replaceFirstChar { c -> c.titlecase() } },
                        meta = tx.createdAt.atZone(java.time.ZoneId.systemDefault()).format(timeFormat),
                        amount = tx.amount,
                        type = tx.type,
                        onClick = { onTransactionClick(tx.id) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryFilterDropdown(
    categories: List<com.example.sonam_saving.domain.model.Category>,
    selectedName: String?,
    onSelect: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selectedName ?: "All categories",
            onValueChange = {},
            readOnly = true,
            label = { Text("Category") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = SonamFieldShape,
            colors = sonamTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("All categories") },
                onClick = { onSelect(null); expanded = false }
            )
            categories.forEach { cat ->
                DropdownMenuItem(
                    text = { Text(cat.name) },
                    onClick = { onSelect(cat.id); expanded = false }
                )
            }
        }
    }
}
