package com.example.sonam_saving.data.remote.api

import com.example.sonam_saving.data.remote.dto.finance.CreateTransferRequest
import com.example.sonam_saving.data.remote.dto.finance.CreateTransferResponse
import com.example.sonam_saving.data.remote.dto.finance.TransferHistoryDto
import com.example.sonam_saving.data.remote.envelope.ApiEnvelope
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface TransferApiService {
    @POST("transfer")
    suspend fun createTransfer(@Body body: CreateTransferRequest): ApiEnvelope<CreateTransferResponse>

    @GET("transfer/history")
    suspend fun getHistory(
        @Query("direction") direction: String? = null,
        @Query("start") start: String? = null,
        @Query("end") end: String? = null
    ): ApiEnvelope<List<TransferHistoryDto>>
}
