package com.example.sonam_saving.data.remote.api

import com.example.sonam_saving.data.remote.dto.finance.CategoryDto
import com.example.sonam_saving.data.remote.envelope.ApiEnvelope
import retrofit2.http.GET
import retrofit2.http.Query

interface CategoryApiService {
    @GET("categories")
    suspend fun getCategories(@Query("type") type: String? = null): ApiEnvelope<List<CategoryDto>>
}
