package com.example.sonam_saving.data.remote.api

import com.example.sonam_saving.data.remote.dto.finance.MeDto
import com.example.sonam_saving.data.remote.dto.finance.UpdateUserRequest
import com.example.sonam_saving.data.remote.envelope.ApiEnvelope
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

interface UserApiService {
    @GET("users/me")
    suspend fun getMe(): ApiEnvelope<MeDto>

    @PUT("users/me")
    suspend fun updateMe(@Body body: UpdateUserRequest): ApiEnvelope<Unit>
}
