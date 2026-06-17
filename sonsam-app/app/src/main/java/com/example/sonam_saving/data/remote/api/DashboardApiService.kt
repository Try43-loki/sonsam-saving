package com.example.sonam_saving.data.remote.api

import com.example.sonam_saving.data.remote.dto.finance.DashboardSummaryDto
import com.example.sonam_saving.data.remote.dto.finance.RecentTransactionDto
import com.example.sonam_saving.data.remote.envelope.ApiEnvelope
import retrofit2.http.GET
import retrofit2.http.Query

interface DashboardApiService {
    @GET("dashboard/summary")
    suspend fun getSummary(
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null
    ): ApiEnvelope<DashboardSummaryDto>

    @GET("dashboard/recent")
    suspend fun getRecent(@Query("limit") limit: Int? = null): ApiEnvelope<List<RecentTransactionDto>>
}
