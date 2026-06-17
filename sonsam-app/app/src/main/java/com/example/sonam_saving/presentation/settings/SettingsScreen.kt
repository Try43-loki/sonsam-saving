package com.example.sonam_saving.presentation.settings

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sonam_saving.ui.components.SonamCard
import com.example.sonam_saving.ui.components.SonamScreen
import com.example.sonam_saving.ui.components.ScreenTitle
import com.example.sonam_saving.ui.theme.*

@Composable
fun SettingsScreen(
    onLogout: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenTransfer: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenMyQr: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SonamScreen(modifier = Modifier.verticalScroll(rememberScrollState())) {
        ScreenTitle("More", "Profile, transfers, and app settings")

        if (state.isLoading) {
            CircularProgressIndicator(color = PrimaryBlue, modifier = Modifier.padding(24.dp))
            return@SonamScreen
        }

        state.user?.let { user ->
            Spacer(Modifier.height(16.dp))
            SonamCard(modifier = Modifier.clickable(onClick = onOpenEditProfile)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(user.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text(user.email, color = TextMuted)
                        user.phone?.let { Text(it, color = TextMuted) }
                    }
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit profile", tint = PrimaryBlue)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        SettingsRow("Edit profile", Icons.Outlined.Person, onOpenEditProfile)
        SettingsRow("My QR Code", Icons.Outlined.QrCode2, onOpenMyQr)
        SettingsRow("Categories", Icons.Outlined.Category, onOpenCategories)
        SettingsRow("Send money", Icons.Outlined.Send, onOpenTransfer)
        SettingsRow("Notifications", Icons.Outlined.Notifications, onOpenNotifications)

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { viewModel.logout(onLogout) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = MaterialTheme.shapes.large,
            colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed)
        ) {
            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Log out")
        }
        Spacer(Modifier.height(88.dp))
    }
}

@Composable
private fun SettingsRow(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    SonamCard(modifier = Modifier.padding(vertical = 4.dp).clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue)
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = TextMuted)
        }
    }
}