package com.example.sonam_saving.data.repository

import android.util.Log
import com.example.sonam_saving.core.result.Result
import com.example.sonam_saving.data.remote.api.DeviceApiService
import com.example.sonam_saving.data.remote.dto.device.RegisterDeviceRequest
import com.example.sonam_saving.data.remote.dto.device.UnregisterDeviceRequest
import com.example.sonam_saving.data.remote.envelope.safeApiCall
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class PushRepository(
    private val deviceApi: DeviceApiService
) {
    suspend fun registerCurrentToken(): Result<Unit> {
        val token = currentToken() ?: return Result.Success(Unit)
        return registerToken(token)
    }

    suspend fun registerToken(token: String): Result<Unit> =
        safeApiCall { deviceApi.register(RegisterDeviceRequest(fcmToken = token, platform = "android")) }

    suspend fun unregisterCurrentToken(): Result<Unit> {
        val token = currentToken() ?: return Result.Success(Unit)
        return safeApiCall { deviceApi.unregister(UnregisterDeviceRequest(fcmToken = token)) }
    }

    private suspend fun currentToken(): String? = suspendCancellableCoroutine { cont ->
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token -> cont.resume(token) }
            .addOnFailureListener { e ->
                Log.w("PushRepository", "Failed to get FCM token", e)
                cont.resume(null)
            }
    }
}
