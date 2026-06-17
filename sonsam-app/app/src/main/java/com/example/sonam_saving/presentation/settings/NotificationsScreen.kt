package com.example.sonam_saving.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.domain.model.AppNotification
import com.example.sonam_saving.ui.theme.*
import java.time.Duration
import java.time.Instant

private enum class InboxFilter(val label: String) { ALL("All"), UNREAD("Unread") }

@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit = {},
    viewModel: NotificationsViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf(InboxFilter.ALL) }

    val unreadCount = state.unreadCount
    val visible = if (filter == InboxFilter.UNREAD) state.items.filter { !it.isRead } else state.items

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Header(
            unreadCount = unreadCount,
            onBack = onBack,
            onMarkAllRead = { viewModel.handleIntent(NotificationsIntent.MarkAllRead) },
            onOpenSettings = onOpenSettings
        )

        Spacer(Modifier.height(16.dp))
        FilterTabs(selected = filter, unreadCount = unreadCount, onSelect = { filter = it })

        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
            state.error != null -> Text(state.error!!, color = ExpenseRed, modifier = Modifier.padding(top = 24.dp))
            visible.isEmpty() -> EmptyState(filter)
            else -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
            ) {
                items(visible, key = { it.id }) { n ->
                    NotificationRow(n, onClick = { viewModel.handleIntent(NotificationsIntent.MarkRead(n.id)) })
                }
            }
        }
    }
}

@Composable
private fun Header(
    unreadCount: Int,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextOnImage)
        }
        Text(
            "Notifications",
            style = MaterialTheme.typography.headlineSmall,
            color = TextOnImage,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        if (unreadCount > 0) {
            TextButton(onClick = onMarkAllRead) {
                Text("Mark all read", color = AccentOnImage, style = MaterialTheme.typography.labelLarge)
            }
        }
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(GlassFill)
                .border(1.dp, GlassBorder, CircleShape)
                .clickable(onClick = onOpenSettings),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Tune, contentDescription = "Notification settings", tint = TextOnImage)
        }
    }
}

@Composable
private fun FilterTabs(selected: InboxFilter, unreadCount: Int, onSelect: (InboxFilter) -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(GlassFill)
            .border(1.dp, GlassBorder, shape)
            .padding(4.dp)
    ) {
        InboxFilter.entries.forEach { f ->
            val isSelected = f == selected
            val label = if (f == InboxFilter.UNREAD && unreadCount > 0) "Unread ($unreadCount)" else f.label
            Box(
                Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (isSelected) PrimaryBlue else Color.Transparent)
                    .clickable { onSelect(f) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) Color.White else TextOnImageMuted,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun NotificationRow(n: AppNotification, onClick: () -> Unit) {
    val (emoji, accent) = iconFor(n.title)
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (n.isRead) GlassFill else GlassFillStrong)
            .border(1.dp, GlassBorder, shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                n.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (n.isRead) FontWeight.Medium else FontWeight.Bold,
                color = TextDark
            )
            Spacer(Modifier.height(2.dp))
            Text(n.message, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Spacer(Modifier.height(4.dp))
            Text(relativeTime(n.createdAt), style = MaterialTheme.typography.labelSmall, color = TextLight)
        }
        if (!n.isRead) {
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .padding(top = 4.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue)
            )
        }
    }
}

@Composable
private fun EmptyState(filter: InboxFilter) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Outlined.NotificationsNone,
                contentDescription = null,
                tint = TextOnImageMuted,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                if (filter == InboxFilter.UNREAD) "You're all caught up" else "No notifications yet",
                style = MaterialTheme.typography.bodyMedium,
                color = TextOnImageMuted
            )
        }
    }
}

/** Pick an emoji + accent from the notification title (the API item carries no type field). */
private fun iconFor(title: String): Pair<String, Color> {
    val t = title.lowercase()
    return when {
        "transfer" in t || "received" in t -> "📥" to IncomeBlue
        "low" in t || "balance" in t -> "⚠️" to WarningOrange
        "report" in t || "monthly" in t -> "📊" to PrimaryBlue
        else -> "🔔" to PrimaryBlue
    }
}

private fun relativeTime(time: Instant): String {
    val d = Duration.between(time, Instant.now())
    val mins = d.toMinutes()
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        mins < 1440 -> "${mins / 60}h ago"
        mins < 10080 -> "${mins / 1440}d ago"
        else -> "${mins / 10080}w ago"
    }
}
