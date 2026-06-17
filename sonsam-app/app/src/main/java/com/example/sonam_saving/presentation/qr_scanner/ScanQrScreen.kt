package com.example.sonam_saving.presentation.qr_scanner

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

private val ScanBackground = Color(0xFF0A0F1C)
private val ScanAccent = Color(0xFF3B82F6)

@Composable
fun ScanQrScreen(
    onClose: () -> Unit,
    onScanned: (account: String) -> Unit
) {
    val context = LocalContext.current
    var flashOn by remember { mutableStateOf(false) }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(ScanBackground)
    ) {
        if (hasPermission) {
            CameraPreview(
                flashOn = flashOn,
                onQrDetected = onScanned,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top bar
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleControl(Icons.Filled.Close, "Close") { onClose() }
            Text(
                "Scan QR",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            CircleControl(
                if (flashOn) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                "Toggle flash",
                enabled = hasPermission
            ) { if (hasPermission) flashOn = !flashOn }
        }

        ScanFrame(
            modifier = Modifier
                .align(Alignment.Center)
                .size(260.dp)
        )

        // Bottom hint
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (hasPermission) {
                Text(
                    "Align the receiver's QR code inside the frame.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            } else {
                PermissionRequest { permissionLauncher.launch(Manifest.permission.CAMERA) }
            }
        }
    }
}

@Composable
private fun CameraPreview(
    flashOn: Boolean,
    onQrDetected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var handled by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { analysisExecutor.shutdown() }
    }

    LaunchedEffect(flashOn, camera) {
        camera?.cameraControl?.enableTorch(flashOn)
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val providerFuture = ProcessCameraProvider.getInstance(ctx)
            providerFuture.addListener({
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val scanner = BarcodeScanning.getClient(
                    BarcodeScannerOptions.Builder()
                        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                        .build()
                )
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .apply {
                        setAnalyzer(analysisExecutor) { imageProxy: ImageProxy ->
                            val mediaImage = imageProxy.image
                            if (mediaImage == null) {
                                imageProxy.close()
                                return@setAnalyzer
                            }
                            val input = InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )
                            scanner.process(input)
                                .addOnSuccessListener { codes ->
                                    val value = codes.firstOrNull()?.rawValue
                                    if (!value.isNullOrBlank() && !handled) {
                                        handled = true
                                        onQrDetected(value)
                                    }
                                }
                                .addOnCompleteListener { imageProxy.close() }
                        }
                    }
                try {
                    provider.unbindAll()
                    camera = provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis
                    )
                } catch (_: Exception) {
                    // Device without a usable back camera; overlay still shown.
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )
}

@Composable
private fun PermissionRequest(onRequest: () -> Unit) {
    Column(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onRequest)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Outlined.PhotoCamera,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Camera permission required.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Text(
            "Tap to allow access.",
            style = MaterialTheme.typography.labelMedium,
            color = ScanAccent,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CircleControl(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(0.12f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = Color.White.copy(if (enabled) 1f else 0.4f))
    }
}

@Composable
private fun ScanFrame(modifier: Modifier) {
    val transition = rememberInfiniteTransition(label = "scanline")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanline"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(0.04f))
    ) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val corner = 44.dp.toPx()
            val stroke = 5.dp.toPx()
            val r = 28.dp.toPx()
            fun cap() = Stroke(width = stroke, cap = StrokeCap.Round)
            // top-left
            drawArc(ScanAccent, 180f, 90f, false, topLeft = Offset(0f, 0f), size = Size(r * 2, r * 2), style = cap())
            drawLine(ScanAccent, Offset(0f, r), Offset(0f, corner), stroke, StrokeCap.Round)
            drawLine(ScanAccent, Offset(r, 0f), Offset(corner, 0f), stroke, StrokeCap.Round)
            // top-right
            drawArc(ScanAccent, 270f, 90f, false, topLeft = Offset(size.width - r * 2, 0f), size = Size(r * 2, r * 2), style = cap())
            drawLine(ScanAccent, Offset(size.width, r), Offset(size.width, corner), stroke, StrokeCap.Round)
            drawLine(ScanAccent, Offset(size.width - r, 0f), Offset(size.width - corner, 0f), stroke, StrokeCap.Round)
            // bottom-left
            drawArc(ScanAccent, 90f, 90f, false, topLeft = Offset(0f, size.height - r * 2), size = Size(r * 2, r * 2), style = cap())
            drawLine(ScanAccent, Offset(0f, size.height - r), Offset(0f, size.height - corner), stroke, StrokeCap.Round)
            drawLine(ScanAccent, Offset(r, size.height), Offset(corner, size.height), stroke, StrokeCap.Round)
            // bottom-right
            drawArc(ScanAccent, 0f, 90f, false, topLeft = Offset(size.width - r * 2, size.height - r * 2), size = Size(r * 2, r * 2), style = cap())
            drawLine(ScanAccent, Offset(size.width, size.height - r), Offset(size.width, size.height - corner), stroke, StrokeCap.Round)
            drawLine(ScanAccent, Offset(size.width - r, size.height), Offset(size.width - corner, size.height), stroke, StrokeCap.Round)
            // moving scan line
            val y = size.height * (0.15f + 0.7f * progress)
            drawLine(ScanAccent, Offset(size.width * 0.12f, y), Offset(size.width * 0.88f, y), 3.dp.toPx(), StrokeCap.Round)
        }
    }
}
