package com.example.sonam_saving.presentation.settings

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.ui.components.SonamCard
import com.example.sonam_saving.ui.theme.*

/**
 * More tab — profile, QR, links to categories/transfers/notifications, logout.
 */
@Composable
fun SettingsScreen(
    onLogout: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenTransfer: () -> Unit,
    onOpenNotifications: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("More", style = MaterialTheme.typography.displaySmall, color = TextDark)

        if (state.isLoading) {
            CircularProgressIndicator(color = PrimaryTeal, modifier = Modifier.padding(24.dp))
            return@Column
        }

        state.user?.let { user ->
            SonamCard {
                Text(user.fullName, style = MaterialTheme.typography.titleLarge)
                Text(user.email, color = TextMuted)
                user.phone?.let { Text(it, color = TextMuted) }
            }
        }

        state.qr?.let { qr ->
            Spacer(Modifier.height(12.dp))
            SonamCard {
                Text("My QR Code", style = MaterialTheme.typography.titleMedium)
                Text(qr.accountNumber, color = TextMuted)
                QrImageFromDataUrl(qr.qrImageBase64)
            }
        }

        Spacer(Modifier.height(12.dp))
        SettingsRow("Categories", Icons.Outlined.Category, onOpenCategories)
        SettingsRow("Send Money", Icons.Outlined.Send, onOpenTransfer)
        SettingsRow("Notifications", Icons.Outlined.Notifications, onOpenNotifications)

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed)
        ) {
            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Logout")
        }
    }
}

@Composable
private fun SettingsRow(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    SonamCard(modifier = Modifier.padding(vertical = 4.dp).clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = PrimaryTeal)
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = TextMuted)
        }
    }
}

/** Strips data:image/png;base64, prefix then decodes — same steps as ANDROID_APP_INSTRUCTIONS.md */
@Composable
private fun QrImageFromDataUrl(dataUrl: String) {
    val bitmap = remember(dataUrl) {
        val raw = dataUrl.substringAfter("base64,")
        val bytes = Base64.decode(raw, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }
    bitmap?.let {
        Image(
            bitmap = it.asImageBitmap(),
            contentDescription = "Account QR",
            modifier = Modifier.size(120.dp).padding(top = 8.dp)
        )
    }
}
