package com.example.sonam_saving.presentation.qr_scanner

import androidx.lifecycle.viewModelScope
import com.example.sonam_saving.core.base.BaseViewModel
import kotlinx.coroutines.launch

class QrScannerViewModel : BaseViewModel<QrScannerState, QrScannerIntent, QrScannerEffect>(QrScannerState()) {

    init {
        handleIntent(QrScannerIntent.StartScanning)
    }

    override fun handleIntent(intent: QrScannerIntent) {
        when (intent) {
            is QrScannerIntent.StartScanning -> startScanning()
            is QrScannerIntent.StopScanning -> stopScanning()
            is QrScannerIntent.QrCodeScanned -> handleQrCodeScanned(intent.result)
            is QrScannerIntent.ClearResult -> clearResult()
        }
    }

    private fun startScanning() {
        viewModelScope.launch {
            setState { copy(isScanning = true, error = null, scannedResult = null) }
            // TODO: Start QR code scanner camera
        }
    }

    private fun stopScanning() {
        viewModelScope.launch {
            setState { copy(isScanning = false) }
            // TODO: Stop QR code scanner camera
        }
    }

    private fun handleQrCodeScanned(result: String) {
        viewModelScope.launch {
            setState { copy(scannedResult = result, isScanning = false) }
            sendEffect(QrScannerEffect.ShowSuccess("QR Code scanned: $result"))
        }
    }

    private fun clearResult() {
        viewModelScope.launch {
            setState { copy(scannedResult = null, error = null) }
        }
    }
}
