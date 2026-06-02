package com.example.sonam_saving.presentation.transaction_add

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.domain.model.TransactionType
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.CategoryIcons

/**
 * Add or edit a manual transaction — amount, type toggle, category grid, note.
 */
@Composable
fun TransactionAddScreen(
    prefilledType: String?,
    transactionId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: TransactionAddViewModel = viewModel(
        factory = TransactionAddViewModelFactory(prefilledType, transactionId)
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { if (it is TransactionAddEffect.Saved) onSaved() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmBg)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                if (state.isEditMode) "Edit Transaction" else "Add Transaction",
                style = MaterialTheme.typography.headlineMedium,
                color = TextDark
            )
        }

        if (state.isTransferLocked) {
            Spacer(Modifier.height(8.dp))
            Text(
                "This transaction came from a transfer and cannot be changed.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }

        Spacer(Modifier.height(16.dp))

        // Income / Expense toggle
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TypeToggle("Income", state.type == TransactionType.INCOME, !state.isTransferLocked) {
                viewModel.handleIntent(TransactionAddIntent.TypeChanged(TransactionType.INCOME))
            }
            TypeToggle("Expense", state.type == TransactionType.EXPENSE, !state.isTransferLocked) {
                viewModel.handleIntent(TransactionAddIntent.TypeChanged(TransactionType.EXPENSE))
            }
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = state.amountText,
            onValueChange = { viewModel.handleIntent(TransactionAddIntent.AmountChanged(it)) },
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isTransferLocked,
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(Modifier.height(16.dp))
        Text("Category", style = MaterialTheme.typography.titleMedium, color = TextDark)

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.heightIn(max = 220.dp)
        ) {
            items(state.categories) { cat ->
                val selected = state.selectedCategoryId == cat.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) PrimaryTeal.copy(0.15f) else CardWhite)
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) PrimaryTeal else DividerGray,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable(enabled = !state.isTransferLocked) {
                            viewModel.handleIntent(TransactionAddIntent.CategorySelected(cat.id))
                        }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(CategoryIcons.emojiFor(cat.name), style = MaterialTheme.typography.headlineSmall)
                        Text(cat.name, style = MaterialTheme.typography.labelSmall, color = TextDark)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.note,
            onValueChange = { viewModel.handleIntent(TransactionAddIntent.NoteChanged(it)) },
            label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isTransferLocked,
            shape = RoundedCornerShape(16.dp)
        )

        state.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = ExpenseRed, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { viewModel.handleIntent(TransactionAddIntent.Save) },
            enabled = !state.isTransferLocked && !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
        ) {
            if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = CardWhite)
            else Text("Save")
        }
    }
}

@Composable
private fun TypeToggle(label: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) }, enabled = enabled)
}

// ViewModel needs transaction id in factory — standard pattern for nav args
class TransactionAddViewModelFactory(
    private val prefilledType: String?,
    private val transactionId: String?
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return TransactionAddViewModel(prefilledType, transactionId) as T
    }
}
