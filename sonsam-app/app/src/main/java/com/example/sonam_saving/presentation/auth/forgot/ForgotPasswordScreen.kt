package com.example.sonam_saving.presentation.auth.forgot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.sonam_saving.ui.theme.*

@Composable
fun ForgotPasswordScreen(
    viewModel: com.example.sonam_saving.presentation.auth.ForgotPasswordScreenHost,
    onNavigateToLogin: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val effect by viewModel.effect.collectAsState(null)
    
    LaunchedEffect(effect) {
        if (effect is ForgotPasswordEffect.NavigateToLogin) {
            onNavigateToLogin()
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
            // Back button
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                if (state.step > 1) {
                    TextButton(onClick = { viewModel.onIntent(ForgotPasswordIntent.GoBack) }) {
                        Text("← Back", color = PrimaryTeal)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            when (state.step) {
                1 -> Step1Email(state, viewModel)
                2 -> Step2Code(state, viewModel)
                3 -> Step3Password(state, viewModel)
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

@Composable
private fun Step1Email(state: ForgotPasswordState, viewModel: com.example.sonam_saving.presentation.auth.ForgotPasswordScreenHost) {
    Text("Reset Password", style = MaterialTheme.typography.displayMedium, color = TextDark)
    Spacer(modifier = Modifier.height(8.dp))
    Text("Enter your email address", style = MaterialTheme.typography.bodyLarge, color = TextMuted)
    Spacer(modifier = Modifier.height(32.dp))
    
    OutlinedTextField(
        value = state.email,
        onValueChange = { viewModel.onIntent(ForgotPasswordIntent.EmailChanged(it)) },
        label = { Text("Email") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        shape = Shapes.large
    )
    Spacer(modifier = Modifier.height(32.dp))
    
    Button(
        onClick = { viewModel.onIntent(ForgotPasswordIntent.RequestReset) },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = Shapes.large,
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
        enabled = !state.isLoading && state.email.isNotEmpty()
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = CardWhite, strokeWidth = 2.dp)
        } else {
            Text("Send Code", style = MaterialTheme.typography.labelLarge, color = CardWhite)
        }
    }
}

@Composable
private fun Step2Code(state: ForgotPasswordState, viewModel: com.example.sonam_saving.presentation.auth.ForgotPasswordScreenHost) {
    Text("Enter Code", style = MaterialTheme.typography.displayMedium, color = TextDark)
    Spacer(modifier = Modifier.height(8.dp))
    Text("Check your email for the 6-digit code", style = MaterialTheme.typography.bodyLarge, color = TextMuted)
    Spacer(modifier = Modifier.height(32.dp))
    
    OutlinedTextField(
        value = state.resetCode,
        onValueChange = { viewModel.onIntent(ForgotPasswordIntent.CodeChanged(it)) },
        label = { Text("6-Digit Code") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = Shapes.large
    )
    Spacer(modifier = Modifier.height(32.dp))
    
    Button(
        onClick = { viewModel.onIntent(ForgotPasswordIntent.SubmitReset) },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = Shapes.large,
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
        enabled = !state.isLoading && state.resetCode.length == 6
    ) {
        Text("Next", style = MaterialTheme.typography.labelLarge, color = CardWhite)
    }
}

@Composable
private fun Step3Password(state: ForgotPasswordState, viewModel: com.example.sonam_saving.presentation.auth.ForgotPasswordScreenHost) {
    Text("New Password", style = MaterialTheme.typography.displayMedium, color = TextDark)
    Spacer(modifier = Modifier.height(32.dp))
    
    OutlinedTextField(
        value = state.newPassword,
        onValueChange = { viewModel.onIntent(ForgotPasswordIntent.PasswordChanged(it)) },
        label = { Text("New Password") },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = PasswordVisualTransformation(),
        shape = Shapes.large
    )
    Spacer(modifier = Modifier.height(12.dp))
    
    OutlinedTextField(
        value = state.confirmPassword,
        onValueChange = { viewModel.onIntent(ForgotPasswordIntent.ConfirmPasswordChanged(it)) },
        label = { Text("Confirm Password") },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = PasswordVisualTransformation(),
        shape = Shapes.large
    )
    Spacer(modifier = Modifier.height(32.dp))
    
    Button(
        onClick = { viewModel.onIntent(ForgotPasswordIntent.SubmitReset) },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = Shapes.large,
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
        enabled = !state.isLoading
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = CardWhite, strokeWidth = 2.dp)
        } else {
            Text("Reset Password", style = MaterialTheme.typography.labelLarge, color = CardWhite)
        }
    }
}
