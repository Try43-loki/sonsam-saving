package com.example.sonam_saving.presentation.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.ui.components.*
import com.example.sonam_saving.ui.theme.*

@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: EditProfileViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { if (it is EditProfileEffect.Saved) onSaved() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        SubScreenHeader("Edit profile", onBack)
        Spacer(Modifier.height(16.dp))

        if (state.isLoading) {
            CircularProgressIndicator(color = PrimaryBlue, modifier = Modifier.padding(24.dp))
            return@Column
        }

        SonamCard {
            Text("Account email", style = MaterialTheme.typography.labelMedium, color = TextMuted)
            Text(state.email, style = MaterialTheme.typography.bodyLarge, color = TextDark, fontWeight = FontWeight.Medium)

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = state.fullName,
                onValueChange = { viewModel.handleIntent(EditProfileIntent.FullNameChanged(it)) },
                label = { Text("Full name") },
                modifier = Modifier.fillMaxWidth(),
                shape = SonamFieldShape,
                colors = sonamTextFieldColors(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.phone,
                onValueChange = { viewModel.handleIntent(EditProfileIntent.PhoneChanged(it)) },
                label = { Text("Phone (optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = SonamFieldShape,
                colors = sonamTextFieldColors(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true
            )

            state.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = ExpenseRed, style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(Modifier.weight(1f))

        SonamPrimaryButton(
            text = "Save changes",
            onClick = { viewModel.handleIntent(EditProfileIntent.Save) },
            loading = state.isSaving
        )
    }
}
