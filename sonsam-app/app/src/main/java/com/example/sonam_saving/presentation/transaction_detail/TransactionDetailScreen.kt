package com.example.sonam_saving.presentation.transaction_detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.ui.components.AmountText
import com.example.sonam_saving.ui.components.SonamCard
import com.example.sonam_saving.ui.theme.*

@Composable
fun TransactionDetailScreen(
    transactionId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    viewModel: TransactionDetailViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(c: Class<T>): T =
                TransactionDetailViewModel(transactionId) as T
        }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                TransactionDetailEffect.Deleted -> onBack()
                is TransactionDetailEffect.OpenEdit -> onEdit(effect.id)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmBg)
            .padding(20.dp)
    ) {
        Row {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Transaction Detail", style = MaterialTheme.typography.headlineMedium)
        }

        when {
            state.isLoading -> CircularProgressIndicator(color = PrimaryTeal, modifier = Modifier.padding(32.dp))
            state.error != null -> Text(state.error!!, color = ExpenseRed)
            state.transaction != null -> {
                val tx = state.transaction!!
                SonamCard {
                    Text(tx.categoryName, style = MaterialTheme.typography.titleLarge)
                    AmountText(tx.amount, tx.type, style = MaterialTheme.typography.displaySmall)
                    DetailLine("Date", tx.date.toString())
                    DetailLine("Source", tx.source.apiValue)
                    tx.note?.let { DetailLine("Note", it) }
                }
                Spacer(Modifier.height(16.dp))
                if (state.canEdit) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { onEdit(tx.id) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Edit") }
                        Button(
                            onClick = { viewModel.handleIntent(TransactionDetailIntent.Delete) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed)
                        ) { Text("Delete") }
                    }
                } else {
                    Text("Transfer transactions cannot be edited or deleted.", color = TextMuted)
                }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Spacer(Modifier.height(8.dp))
    Text(label, style = MaterialTheme.typography.labelMedium, color = TextMuted)
    Text(value, style = MaterialTheme.typography.bodyLarge, color = TextDark)
}
