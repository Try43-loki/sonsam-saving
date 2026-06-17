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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.domain.model.TransactionType
import com.example.sonam_saving.ui.components.*
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.CategoryIcons
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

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
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d, yyyy") }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { if (it is TransactionAddEffect.Saved) onSaved() }
    }

    if (showDatePicker) {
        TransactionDatePicker(
            initialDate = state.date,
            onDismiss = { showDatePicker = false },
            onPicked = {
                viewModel.handleIntent(TransactionAddIntent.DateChanged(it))
                showDatePicker = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        SubScreenHeader(
            title = if (state.isEditMode) "Edit transaction" else "Add transaction",
            onBack = onBack
        )

        if (state.isTransferLocked) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Transfer transactions cannot be edited.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextOnImageMuted
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SonamFilterChip("Income", state.type == TransactionType.INCOME) {
                if (!state.isTransferLocked) viewModel.handleIntent(TransactionAddIntent.TypeChanged(TransactionType.INCOME))
            }
            SonamFilterChip("Expense", state.type == TransactionType.EXPENSE) {
                if (!state.isTransferLocked) viewModel.handleIntent(TransactionAddIntent.TypeChanged(TransactionType.EXPENSE))
            }
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = state.amountText,
            onValueChange = { viewModel.handleIntent(TransactionAddIntent.AmountChanged(it)) },
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isTransferLocked,
            shape = SonamFieldShape,
            colors = sonamTextFieldColors(),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = state.date.format(dateFormatter),
            onValueChange = {},
            readOnly = true,
            enabled = !state.isTransferLocked,
            label = { Text("Date") },
            modifier = Modifier.fillMaxWidth(),
            shape = SonamFieldShape,
            colors = sonamTextFieldColors(),
            trailingIcon = {
                IconButton(onClick = { if (!state.isTransferLocked) showDatePicker = true }) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = "Pick date", tint = PrimaryBlue)
                }
            }
        )

        Spacer(Modifier.height(16.dp))
        Text("Category", style = MaterialTheme.typography.titleMedium, color = TextOnImage, fontWeight = FontWeight.SemiBold)

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.heightIn(max = 220.dp).padding(top = 8.dp)
        ) {
            items(state.categories) { cat ->
                val selected = state.selectedCategoryId == cat.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) PrimaryBlue.copy(0.12f) else CardWhite)
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) PrimaryBlue else DividerGray,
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
            shape = SonamFieldShape,
            colors = sonamTextFieldColors()
        )

        state.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = ExpenseRed, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.weight(1f))

        SonamPrimaryButton(
            text = "Save",
            onClick = { viewModel.handleIntent(TransactionAddIntent.Save) },
            enabled = !state.isTransferLocked,
            loading = state.isLoading
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionDatePicker(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onPicked: (LocalDate) -> Unit
) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                pickerState.selectedDateMillis?.let { millis ->
                    val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    onPicked(picked)
                } ?: onDismiss()
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) {
        DatePicker(state = pickerState)
    }
}

class TransactionAddViewModelFactory(
    private val prefilledType: String?,
    private val transactionId: String?
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return TransactionAddViewModel(prefilledType, transactionId) as T
    }
}
