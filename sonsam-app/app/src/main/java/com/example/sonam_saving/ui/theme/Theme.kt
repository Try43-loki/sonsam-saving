package com.example.sonam_saving.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = PrimaryTeal,
    onPrimary = CardWhite,
    secondary = IncomeGreen,
    onSecondary = CardWhite,
    tertiary = ExpenseRed,
    onTertiary = CardWhite,
    background = WarmBg,
    onBackground = TextDark,
    surface = CardWhite,
    onSurface = TextDark,
    error = ExpenseRed,
    onError = CardWhite,
    outline = DividerGray,
    outlineVariant = ShadowGray,
)

@Composable
fun SonamSavingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Light theme only for now
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}