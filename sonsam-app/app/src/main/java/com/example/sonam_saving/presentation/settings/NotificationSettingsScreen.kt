package com.example.sonam_saving.presentation.settings

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.ui.components.SonamCard
import com.example.sonam_saving.ui.components.SonamFieldShape
import com.example.sonam_saving.ui.components.SonamPrimaryButton
import com.example.sonam_saving.ui.components.SubScreenHeader
import com.example.sonam_saving.ui.components.sonamTextFieldColors
import com.example.sonam_saving.ui.theme.*

@Composable
fun NotificationSettingsScreen(
    onBack: () -> Unit,
    viewModel: NotificationSettingsViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                NotificationSettingsEffect.Saved -> Toast.makeText(context, "Settings saved", Toast.LENGTH_SHORT).show()
                is NotificationSettingsEffect.ShowError -> Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        SubScreenHeader("Notification settings", onBack)

        Spacer(Modifier.height(16.dp))

        SonamCard {
            ToggleRow(
                title = "Transfer alerts",
                subtitle = "Notify me when I receive money",
                checked = state.transferAlert,
                onChange = { viewModel.handleIntent(NotificationSettingsIntent.SetTransferAlert(it)) }
            )
            HorizontalDivider(color = DividerGray)
            ToggleRow(
                title = "Low balance alert",
                subtitle = "Warn me when my balance drops below the limit",
                checked = state.lowBalanceAlert,
                onChange = { viewModel.handleIntent(NotificationSettingsIntent.SetLowBalanceAlert(it)) }
            )
            if (state.lowBalanceAlert) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.threshold,
                    onValueChange = { viewModel.handleIntent(NotificationSettingsIntent.SetThreshold(it)) },
                    label = { Text("Low balance threshold") },
                    prefix = { Text("$") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = SonamFieldShape,
                    colors = sonamTextFieldColors(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
            HorizontalDivider(color = DividerGray, modifier = Modifier.padding(top = if (state.lowBalanceAlert) 12.dp else 0.dp))
            ToggleRow(
                title = "Monthly report",
                subtitle = "Send me a summary at the start of each month",
                checked = state.monthlyReport,
                onChange = { viewModel.handleIntent(NotificationSettingsIntent.SetMonthlyReport(it)) }
            )
        }

        Spacer(Modifier.height(20.dp))
        SonamPrimaryButton(
            text = "Save changes",
            onClick = { viewModel.handleIntent(NotificationSettingsIntent.Save) },
            loading = state.isSaving
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = TextDark)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CardWhite,
                checkedTrackColor = PrimaryBlue,
                uncheckedThumbColor = CardWhite,
                uncheckedTrackColor = TextLight
            )
        )
    }
}
