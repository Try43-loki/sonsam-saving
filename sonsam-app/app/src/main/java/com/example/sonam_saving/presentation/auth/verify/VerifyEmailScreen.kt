package com.example.sonam_saving.presentation.auth.verify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
    
    Box(modifier = Modifier.fillMaxSize().background(WarmBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Verify Email", style = MaterialTheme.typography.displayMedium, color = TextDark)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Enter the 6-digit code sent to\n${state.email}",
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Code Input
            OutlinedTextField(
                value = state.code,
                onValueChange = { viewModel.onIntent(VerifyEmailIntent.CodeChanged(it)) },
                label = { Text("6-Digit Code") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = state.codeError != null,
                supportingText = { state.codeError?.let { Text(it) } },
                shape = Shapes.large,
                textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Verify Button
            Button(
                onClick = { viewModel.onIntent(VerifyEmailIntent.Submit) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = Shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                enabled = !state.isLoading && state.code.length == 6
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = CardWhite, strokeWidth = 2.dp)
                } else {
                    Text("Verify", style = MaterialTheme.typography.labelLarge, color = CardWhite)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Resend Code
            if (state.canResend) {
                TextButton(onClick = { viewModel.onIntent(VerifyEmailIntent.Resend) }) {
                    Text("Resend Code", color = PrimaryTeal)
                }
            } else {
                Text("Resend code in ${state.resendCountdown}s", color = TextMuted)
            }
            
            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(modifier = Modifier.fillMaxWidth(), shape = Shapes.large, colors = CardDefaults.cardColors(containerColor = ExpenseRed.copy(alpha = 0.1f))) {
                    Text(state.errorMessage!!, color = ExpenseRed, modifier = Modifier.padding(12.dp))
                }
            }
        }
    }
}
