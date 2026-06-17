package com.example.sonam_saving.presentation.auth.verify

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sonam_saving.presentation.auth.AuthScaffold
import com.example.sonam_saving.ui.components.*
import com.example.sonam_saving.ui.theme.*

@Composable
fun VerifyEmailScreen(
    viewModel: com.example.sonam_saving.presentation.auth.VerifyEmailScreenHost,
    onNavigateToHome: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val effect by viewModel.effect.collectAsState(null)

    LaunchedEffect(effect) {
        when (effect) {
            VerifyEmailEffect.NavigateToHome -> onNavigateToHome()
            VerifyEmailEffect.NavigateToLogin -> onNavigateToLogin()
            null -> {}
        }
    }

    AuthScaffold(
        title = "Verify email",
        subtitle = "Enter the 6-digit code sent to\n${state.email}",
        backLabel = "Back to login",
        onBack = onNavigateToLogin
    ) {
        SonamOtpInput(
            value = state.code,
            onValueChange = { viewModel.onIntent(VerifyEmailIntent.CodeChanged(it)) },
            isError = state.codeError != null
        )
        state.codeError?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = ExpenseRed, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(20.dp))

        SonamPrimaryButton(
            text = "Verify",
            onClick = { viewModel.onIntent(VerifyEmailIntent.Submit) },
            enabled = state.code.length == 6,
            loading = state.isLoading
        )

        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            if (state.canResend) {
                TextButton(onClick = { viewModel.onIntent(VerifyEmailIntent.Resend) }) {
                    Text("Resend code", color = AccentOnImage)
                }
            } else {
                Text(
                    "Resend in ${state.resendCountdown}s",
                    color = TextMuted,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        }

        state.errorMessage?.let {
            Spacer(Modifier.height(8.dp))
            AuthErrorBanner(it) { viewModel.onIntent(VerifyEmailIntent.DismissError) }
        }
    }
}
