package com.example.sonam_saving.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sonam_saving.data.mock.MockData
import com.example.sonam_saving.ui.components.SonamCard
import com.example.sonam_saving.ui.theme.*
import java.time.format.DateTimeFormatter

/**
 * Notification inbox — mock data matches GET /notifications items.
 */
@Composable
fun NotificationsScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmBg)
            .padding(20.dp)
    ) {
        Row {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Notifications", style = MaterialTheme.typography.headlineMedium)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(MockData.notifications) { n ->
                SonamCard {
                    Text(n.title, style = MaterialTheme.typography.titleMedium, color = if (n.isRead) TextMuted else TextDark)
                    Text(n.message, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    Text(
                        n.createdAt.atZone(java.time.ZoneId.systemDefault())
                            .format(DateTimeFormatter.ofPattern("MMM d, hh:mm a")),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextLight
                    )
                }
            }
        }
    }
}
