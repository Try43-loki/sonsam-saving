package com.example.sonam_saving.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sonam_saving.ui.theme.*

@Composable
fun SonsamBottomBar(
    currentRoute: String?,
    onHome: () -> Unit,
    onTransactions: () -> Unit,
    onCharts: () -> Unit,
    onMore: () -> Unit,
    onAdd: () -> Unit,
    homeRoute: String,
    transactionsRoute: String,
    chartsRoute: String,
    moreRoute: String
) {
    Box(Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = GlassBlueFill,
            shadowElevation = 12.dp
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavItem("Home", Icons.Filled.Home, currentRoute == homeRoute, onHome)
                NavItem("Trans", Icons.Outlined.Receipt, currentRoute == transactionsRoute, onTransactions)
                Spacer(Modifier.width(48.dp))
                NavItem("Charts", Icons.Outlined.BarChart, currentRoute == chartsRoute, onCharts)
                NavItem("More", Icons.Outlined.MoreHoriz, currentRoute == moreRoute, onMore)
            }
        }
        FloatingActionButton(
            onClick = onAdd,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-24).dp)
                .shadow(10.dp, CircleShape),
            shape = CircleShape,
            containerColor = CardWhite,
            contentColor = PrimaryBlue
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add transaction")
        }
    }
}

@Composable
private fun NavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = CardWhite.copy(if (selected) 1f else 0.7f))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = CardWhite.copy(if (selected) 1f else 0.7f),
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
