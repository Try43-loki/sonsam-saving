package com.example.sonam_saving.data.remote.dto.device

data class RegisterDeviceRequest(
    val fcmToken: String,
    val platform: String = "android"
)

data class UnregisterDeviceRequest(
    val fcmToken: String
)
