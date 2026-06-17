package com.example.sonam_saving.presentation.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sonam_saving.ui.components.SonamCard
import com.example.sonam_saving.ui.theme.AccentOnImage
import com.example.sonam_saving.ui.theme.TextOnImage
import com.example.sonam_saving.ui.theme.TextOnImageMuted

/**
 * Shared layout for every auth screen: brand hero on the glass background with the form
 * wrapped in a frosted card, so all auth pages share one look.
 */
@Composable
fun AuthScaffold(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    backLabel: String? = null,
    onBack: (() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (onBack != null) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = AccentOnImage)
                    Spacer(Modifier.width(4.dp))
                    Text(backLabel ?: "Back", color = AccentOnImage)
                }
            }
        } else {
            Spacer(Modifier.height(28.dp))
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "SONSAM",
            style = MaterialTheme.typography.titleMedium,
            color = TextOnImage,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp
        )
        Spacer(Modifier.height(20.dp))
        Text(
            title,
            style = MaterialTheme.typography.headlineLarge,
            color = TextOnImage,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = TextOnImageMuted,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(28.dp))
        SonamCard(content = content)

        if (footer != null) {
            Spacer(Modifier.height(20.dp))
            footer()
        }
        Spacer(Modifier.height(24.dp))
    }
}
