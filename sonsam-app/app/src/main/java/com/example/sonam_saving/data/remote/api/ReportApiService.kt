package com.example.sonam_saving.data.remote.api

import com.example.sonam_saving.data.remote.dto.finance.CategoryReportDto
import com.example.sonam_saving.data.remote.dto.finance.MonthlyReportDto
import com.example.sonam_saving.data.remote.dto.finance.TrendDto
import com.example.sonam_saving.data.remote.dto.finance.WeeklyReportDto
import com.example.sonam_saving.data.remote.envelope.ApiEnvelope
import retrofit2.http.GET
import retrofit2.http.Query

interface ReportApiService {
    @GET("reports/monthly")
    suspend fun getMonthly(
        @Query("month") month: Int,
        @Query("year") year: Int
    ): ApiEnvelope<MonthlyReportDto>

    @GET("reports/category")
    suspend fun getCategory(
        @Query("type") type: String,
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null
    ): ApiEnvelope<CategoryReportDto>

    @GET("reports/trends")
    suspend fun getTrends(@Query("months") months: Int? = null): ApiEnvelope<List<TrendDto>>

    @GET("reports/weekly")
    suspend fun getWeekly(
        @Query("month") month: Int,
        @Query("year") year: Int
    ): ApiEnvelope<List<WeeklyReportDto>>
}
