package com.example.sonam_saving.presentation.transfer

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.domain.model.TransferDirection
import com.example.sonam_saving.domain.model.TransferHistoryItem
import com.example.sonam_saving.ui.components.*
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.MoneyFormatter
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TransferScreen(
    onBack: () -> Unit,
    onScanQr: () -> Unit = {},
    scannedAccount: String? = null,
    onScannedAccountConsumed: () -> Unit = {},
    viewModel: TransferViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val dateFormat = remember { DateTimeFormatter.ofPattern("MMM d • h:mm a", Locale.getDefault()) }

    LaunchedEffect(scannedAccount) {
        if (!scannedAccount.isNullOrBlank()) {
            viewModel.handleIntent(TransferIntent.SetAccount(scannedAccount))
            onScannedAccountConsumed()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is TransferEffect.Sent -> Toast.makeText(
                    context,
                    "Sent ${MoneyFormatter.format(effect.amount)} to ${effect.receiverName}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        SubScreenHeader("Send money", onBack)

        Spacer(Modifier.height(16.dp))

        SonamCard {
            Text(
                "Transfer to account",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.accountNumber,
                onValueChange = { viewModel.handleIntent(TransferIntent.SetAccount(it)) },
                label = { Text("Receiver account (ACC-...)") },
                modifier = Modifier.fillMaxWidth(),
                shape = SonamFieldShape,
                colors = sonamTextFieldColors(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.amount,
                onValueChange = { viewModel.handleIntent(TransferIntent.SetAmount(it)) },
                label = { Text("Amount") },
                prefix = { Text("$") },
                modifier = Modifier.fillMaxWidth(),
                shape = SonamFieldShape,
                colors = sonamTextFieldColors(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.note,
                onValueChange = { viewModel.handleIntent(TransferIntent.SetNote(it)) },
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = SonamFieldShape,
                colors = sonamTextFieldColors()
            )
            if (state.error != null) {
                Spacer(Modifier.height(8.dp))
                Text(state.error!!, color = ExpenseRed, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onScanQr,
                    modifier = Modifier.height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, PrimaryBlue),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue)
                ) {
                    Icon(Icons.Filled.QrCodeScanner, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Scan", fontWeight = FontWeight.SemiBold)
                }
                SonamPrimaryButton(
                    text = "Send",
                    onClick = { viewModel.handleIntent(TransferIntent.Send) },
                    loading = state.isSending,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "History",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextOnImage
        )

        if (state.history.isEmpty()) {
            Text(
                "No transfers yet",
                color = TextOnImageMuted,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
            ) {
                items(state.history, key = { it.transferId }) { item ->
                    TransferHistoryRow(item, dateFormat)
                }
            }
        }
    }
}

@Composable
private fun TransferHistoryRow(item: TransferHistoryItem, dateFormat: DateTimeFormatter) {
    val sent = item.direction == TransferDirection.SENT
    val accent = if (sent) ExpenseRed else IncomeBlue
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(RowSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (sent) Icons.AutoMirrored.Filled.CallMade else Icons.AutoMirrored.Filled.CallReceived,
                contentDescription = null,
                tint = accent
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                (if (sent) "Sent to " else "Received from ") + item.counterpartName,
                style = MaterialTheme.typography.titleSmall,
                color = TextDark,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                item.counterpartAccountNumber,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 1
            )
            item.note?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = TextLight, maxLines = 1)
            }
            Text(
                item.createdAt.atZone(ZoneId.systemDefault()).format(dateFormat),
                style = MaterialTheme.typography.labelSmall,
                color = TextLight
            )
        }
        Text(
            (if (sent) "-" else "+") + MoneyFormatter.format(item.amount),
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.SemiBold
        )
    }
}
