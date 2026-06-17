package com.example.sonam_saving.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.sonam_saving.domain.model.TransactionType
import com.example.sonam_saving.ui.theme.*
import com.example.sonam_saving.ui.util.MoneyFormatter
import java.math.BigDecimal

val SonamFieldShape = RoundedCornerShape(16.dp)

@Composable
fun sonamTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryBlue,
    focusedLabelColor = PrimaryBlue,
    cursorColor = PrimaryBlue,
    focusedContainerColor = GlassFillStrong,
    unfocusedContainerColor = GlassFillStrong,
    disabledContainerColor = GlassFill,
    focusedTextColor = TextDark,
    unfocusedTextColor = TextDark
)

@Composable
fun SonamBrandHeader(title: String, subtitle: String) {
    Text("SONSAM", style = MaterialTheme.typography.labelLarge, color = TextOnImage, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(24.dp))
    Text(title, style = MaterialTheme.typography.headlineLarge, color = TextOnImage, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
    Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = TextOnImageMuted)
}

@Composable
fun SubScreenHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextOnImage)
        }
        Text(title, style = MaterialTheme.typography.headlineSmall, color = TextOnImage, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun AuthErrorBanner(message: String, onDismiss: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = SonamFieldShape,
        colors = CardDefaults.cardColors(containerColor = ExpenseRed.copy(alpha = 0.1f))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(message, color = ExpenseRed, modifier = Modifier.weight(1f))
            TextButton(onClick = onDismiss) { Text("Dismiss", color = ExpenseRed) }
        }
    }
}

@Composable
fun PasswordVisibilityToggle(visible: Boolean, onToggle: () -> Unit) {
    IconButton(onClick = onToggle) {
        Icon(
            if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
            contentDescription = if (visible) "Hide password" else "Show password",
            tint = TextMuted
        )
    }
}

@Composable
fun SonamScreen(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 8.dp),
        content = content
    )
}

@Composable
fun ScreenTitle(title: String, subtitle: String? = null) {
    Text(title, style = MaterialTheme.typography.headlineMedium, color = TextOnImage, fontWeight = FontWeight.Bold)
    subtitle?.let {
        Spacer(Modifier.height(4.dp))
        Text(it, style = MaterialTheme.typography.bodyMedium, color = TextOnImageMuted)
    }
}

@Composable
fun SonamCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(GlassFill)
            .border(1.dp, GlassBorder, shape)
            .padding(16.dp),
        content = content
    )
}

@Composable
fun BalanceHeroCard(
    balance: String,
    income: String,
    expense: String,
    trendText: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(GradientHero))
    ) {
        Column(Modifier.padding(20.dp)) {
            Text("Total Balance", style = MaterialTheme.typography.labelLarge, color = CardWhite.copy(0.85f))
            Spacer(Modifier.height(6.dp))
            Text(balance, style = MaterialTheme.typography.displayMedium, color = CardWhite, fontWeight = FontWeight.Bold)
            trendText?.let {
                Spacer(Modifier.height(4.dp))
                Text(it, style = MaterialTheme.typography.labelMedium, color = CardWhite.copy(0.8f))
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .background(CardWhite)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SummaryCell("Total Income", income, IncomeBlue)
            SummaryCell("Total Expense", expense, ExpenseRed, alignEnd = true)
        }
    }
}

@Composable
private fun SummaryCell(label: String, amount: String, color: Color, alignEnd: Boolean = false) {
    Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(amount, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun QuickActionTile(
    title: String,
    subtitle: String,
    background: Color,
    icon: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(CardWhite),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = TextDark, fontWeight = FontWeight.SemiBold)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
fun AmountText(
    amount: BigDecimal,
    type: TransactionType,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleMedium
) {
    val color = when (type) {
        TransactionType.INCOME -> IncomeBlue
        TransactionType.EXPENSE -> ExpenseRed
    }
    Text(
        text = MoneyFormatter.formatSigned(amount, type),
        style = style,
        color = color,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
fun TransactionRow(
    emoji: String,
    title: String,
    subtitle: String,
    meta: String,
    amount: BigDecimal,
    type: TransactionType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(RowSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(CardWhite),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextDark, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1)
            Text(meta, style = MaterialTheme.typography.labelSmall, color = TextLight)
        }
        AmountText(amount, type)
    }
}

@Composable
fun OverviewProgressRow(
    label: String,
    amount: String,
    progress: Float,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextDark)
            Text(amount, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = barColor,
            trackColor = DividerGray
        )
    }
}

@Composable
fun SonamPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(22.dp), color = CardWhite, strokeWidth = 2.dp)
        } else {
            Text(text, color = CardWhite, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun SonamFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = PrimaryBlue,
            selectedLabelColor = CardWhite,
            containerColor = CardWhite,
            labelColor = TextMuted
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = DividerGray,
            selectedBorderColor = PrimaryBlue
        )
    )
}

@Composable
fun StatPill(label: String, value: String, valueColor: Color) {
    Column(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(RowSurface)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tint: Color = PrimaryBlue
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(GlassFillStrong)
            .border(1.dp, GlassBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint)
    }
}

@Composable
fun QuickAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = PrimaryBlue
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassCircleButton(icon, label, onClick, size = 56.dp, tint = tint)
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextOnImage, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun PeriodSelector(
    label: String,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    nextEnabled: Boolean = true
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(GlassFillStrong)
            .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrev, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous period", tint = PrimaryBlue)
        }
        Text(
            label,
            style = MaterialTheme.typography.titleSmall,
            color = TextDark,
            fontWeight = FontWeight.SemiBold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.widthIn(min = 112.dp)
        )
        IconButton(onClick = onNext, enabled = nextEnabled, modifier = Modifier.size(36.dp)) {
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = "Next period",
                tint = if (nextEnabled) PrimaryBlue else TextLight
            )
        }
    }
}

@Composable
fun GlassTopBar(title: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GlassOverlay)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = PrimaryBlue, fontWeight = FontWeight.Bold)
    }
}
