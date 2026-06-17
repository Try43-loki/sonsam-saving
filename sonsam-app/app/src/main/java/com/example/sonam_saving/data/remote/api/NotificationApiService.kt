package com.example.sonam_saving.data.remote.api

import com.example.sonam_saving.data.remote.dto.finance.NotificationDto
import com.example.sonam_saving.data.remote.dto.finance.NotificationSettingsDto
import com.example.sonam_saving.data.remote.dto.finance.NotificationSettingsRequest
import com.example.sonam_saving.data.remote.dto.finance.PaginatedDto
import com.example.sonam_saving.data.remote.envelope.ApiEnvelope
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface NotificationApiService {
    @GET("notifications")
    suspend fun getNotifications(
        @Query("isRead") isRead: Boolean? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): ApiEnvelope<PaginatedDto<NotificationDto>>

    @GET("notifications/settings")
    suspend fun getSettings(): ApiEnvelope<NotificationSettingsDto>

    @PUT("notifications/read-all")
    suspend fun markAllRead(): ApiEnvelope<Unit>

    @PUT("notifications/{id}/read")
    suspend fun markRead(@Path("id") id: String): ApiEnvelope<Unit>

    @POST("notifications/settings")
    suspend fun saveSettings(@Body body: NotificationSettingsRequest): ApiEnvelope<NotificationSettingsDto>
}
