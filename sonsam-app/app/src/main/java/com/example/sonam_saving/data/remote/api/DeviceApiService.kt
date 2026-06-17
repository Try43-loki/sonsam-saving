package com.example.sonam_saving.data.remote.api

import com.example.sonam_saving.data.remote.dto.device.RegisterDeviceRequest
import com.example.sonam_saving.data.remote.dto.device.UnregisterDeviceRequest
import com.example.sonam_saving.data.remote.envelope.ApiEnvelope
import retrofit2.http.Body
import retrofit2.http.POST

interface DeviceApiService {
    @POST("devices")
    suspend fun register(@Body body: RegisterDeviceRequest): ApiEnvelope<Unit>

    @POST("devices/unregister")
    suspend fun unregister(@Body body: UnregisterDeviceRequest): ApiEnvelope<Unit>
}
