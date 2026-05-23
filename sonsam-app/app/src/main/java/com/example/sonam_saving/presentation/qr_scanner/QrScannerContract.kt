package com.example.sonam_saving.presentation.qr_scanner

// STATE
data class QrScannerState(
    val isLoading: Boolean = false,
    val scannedResult: String? = null,
    val error: String? = null,
    val isScanning: Boolean = false
)

// INTENT
sealed class QrScannerIntent {
    object StartScanning : QrScannerIntent()
    object StopScanning : QrScannerIntent()
    data class QrCodeScanned(val result: String) : QrScannerIntent()
    object ClearResult : QrScannerIntent()
}

// EFFECT
sealed class QrScannerEffect {
    data class NavigateWithResult(val result: String) : QrScannerEffect()
    data class ShowError(val message: String) : QrScannerEffect()
    data class ShowSuccess(val message: String) : QrScannerEffect()
}
