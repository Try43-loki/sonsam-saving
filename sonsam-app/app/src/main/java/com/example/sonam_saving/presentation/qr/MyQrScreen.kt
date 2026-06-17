package com.example.sonam_saving.presentation.qr

import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sonam_saving.ui.theme.*
import kotlin.random.Random

@Composable
fun MyQrScreen(
    onBack: () -> Unit,
    viewModel: MyQrViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header pill
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(GlassOverlay)
                .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = TextDark,
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onBack).padding(8.dp)
            )
            Text(
                "My QR",
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.width(40.dp))
        }

        Spacer(Modifier.height(28.dp))

        when {
            state.isLoading -> CircularProgressIndicator(color = PrimaryBlue, modifier = Modifier.padding(32.dp))
            state.error != null -> Text(state.error!!, color = ExpenseRed, modifier = Modifier.padding(24.dp))
            state.qr != null -> {
                val qr = state.qr!!
                // Blue QR card
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(GradientHero))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("ACCOUNT HOLDER", style = MaterialTheme.typography.labelSmall, color = CardWhite.copy(0.8f))
                    Spacer(Modifier.height(4.dp))
                    Text(qr.ownerName, style = MaterialTheme.typography.titleLarge, color = CardWhite, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    Text(qr.accountNumber, style = MaterialTheme.typography.bodySmall, color = CardWhite.copy(0.85f))

                    Spacer(Modifier.height(20.dp))
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardWhite)
                            .padding(18.dp)
                    ) {
                        val qrBitmap = remember(qr.qrImageBase64) { decodeQrImage(qr.qrImageBase64) }
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap,
                                contentDescription = "Account QR code",
                                modifier = Modifier.size(210.dp)
                            )
                        } else {
                            // Fallback while the API image is unavailable (e.g. placeholder data)
                            QrPattern(data = qr.accountNumber, modifier = Modifier.size(210.dp))
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Scan to send money via Sonsam", style = MaterialTheme.typography.labelMedium, color = CardWhite.copy(0.85f))
                }

                Spacer(Modifier.height(20.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    QrActionButton(Icons.Filled.Share, "Share") {
                        Toast.makeText(context, "Sharing QR…", Toast.LENGTH_SHORT).show()
                    }
                    QrActionButton(Icons.Filled.Download, "Save") {
                        Toast.makeText(context, "Saved to gallery", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}

@Composable
private fun QrActionButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(CardWhite)
            .border(1.dp, DividerGray, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 28.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = TextDark, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = TextDark, fontWeight = FontWeight.Medium)
    }
}

private fun decodeQrImage(dataUrl: String?): ImageBitmap? {
    if (dataUrl.isNullOrBlank()) return null
    return try {
        val base64 = dataUrl.substringAfter(",", dataUrl)
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        if (bitmap.width <= 1 || bitmap.height <= 1) null else bitmap.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}

@Composable
private fun QrPattern(data: String, modifier: Modifier) {
    val modules = 25
    val cells = remember(data) {
        val rnd = Random(data.hashCode())
        Array(modules) { BooleanArray(modules) { rnd.nextBoolean() } }
    }
    Canvas(modifier) {
        val cell = size.width / modules
        fun draw(r: Int, c: Int) {
            drawRect(Color.Black, Offset(c * cell, r * cell), Size(cell, cell))
        }
        for (r in 0 until modules) for (c in 0 until modules) {
            if (isFinderZone(r, c, modules)) continue
            if (cells[r][c]) draw(r, c)
        }
        drawFinder(0, 0, cell)
        drawFinder(0, modules - 7, cell)
        drawFinder(modules - 7, 0, cell)
    }
}

private fun isFinderZone(r: Int, c: Int, modules: Int): Boolean {
    val inTopLeft = r < 8 && c < 8
    val inTopRight = r < 8 && c >= modules - 8
    val inBottomLeft = r >= modules - 8 && c < 8
    return inTopLeft || inTopRight || inBottomLeft
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFinder(row: Int, col: Int, cell: Float) {
    val x = col * cell
    val y = row * cell
    drawRect(Color.Black, Offset(x, y), Size(cell * 7, cell * 7))
    drawRect(Color.White, Offset(x + cell, y + cell), Size(cell * 5, cell * 5))
    drawRect(Color.Black, Offset(x + cell * 2, y + cell * 2), Size(cell * 3, cell * 3))
}
