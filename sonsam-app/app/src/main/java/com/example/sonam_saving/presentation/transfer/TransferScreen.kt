package com.example.sonam_saving.presentation.transfer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sonam_saving.data.mock.MockData
import com.example.sonam_saving.domain.model.TransferDirection
import com.example.sonam_saving.ui.components.SonamCard
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.MoneyFormatter

/**
 * Send money form (UI only) + transfer history list from mock GET /transfer/history.
 */
@Composable
fun TransferScreen(onBack: () -> Unit) {
    var accountNumber by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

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
            Text("Transfer", style = MaterialTheme.typography.headlineMedium)
        }

        SonamCard {
            Text("Send Money", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = accountNumber,
                onValueChange = { accountNumber = it },
                label = { Text("Receiver account (ACC-...)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { /* POST /transfer — connect API later */ },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
            ) { Text("Send (preview)") }
        }

        Spacer(Modifier.height(16.dp))
        Text("History", style = MaterialTheme.typography.titleLarge)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(MockData.transferHistory) { item ->
                SonamCard {
                    val prefix = if (item.direction == TransferDirection.SENT) "Sent to" else "Received from"
                    Text("$prefix ${item.counterpartName}", style = MaterialTheme.typography.titleMedium)
                    Text(MoneyFormatter.format(item.amount), color = if (item.direction == TransferDirection.SENT) ExpenseRed else IncomeGreen)
                    Text(item.counterpartAccountNumber, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
        }
    }
}
