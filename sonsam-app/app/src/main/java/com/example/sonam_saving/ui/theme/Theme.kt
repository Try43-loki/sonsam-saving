package com.example.sonam_saving.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = CardWhite,
    secondary = IncomeBlue,
    onSecondary = CardWhite,
    tertiary = ExpenseRed,
    onTertiary = CardWhite,
    background = PageBackground,
    onBackground = TextDark,
    surface = CardWhite,
    onSurface = TextDark,
    error = ExpenseRed,
    onError = CardWhite,
    outline = DividerGray,
    outlineVariant = RowSurface,
)

@Composable
fun SonamSavingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
