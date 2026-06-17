package com.example.sonam_saving.data.remote.api

import com.example.sonam_saving.data.remote.dto.finance.CreateTransactionRequest
import com.example.sonam_saving.data.remote.dto.finance.CreateTransactionResponse
import com.example.sonam_saving.data.remote.dto.finance.PaginatedDto
import com.example.sonam_saving.data.remote.dto.finance.TransactionDto
import com.example.sonam_saving.data.remote.dto.finance.UpdateTransactionRequest
import com.example.sonam_saving.data.remote.envelope.ApiEnvelope
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TransactionApiService {
    @GET("transactions")
    suspend fun getTransactions(
        @Query("type") type: String? = null,
        @Query("source") source: String? = null,
        @Query("categoryId") categoryId: String? = null,
        @Query("start") start: String? = null,
        @Query("end") end: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): ApiEnvelope<PaginatedDto<TransactionDto>>

    @GET("transactions/{id}")
    suspend fun getTransaction(@Path("id") id: String): ApiEnvelope<TransactionDto>

    @POST("transactions")
    suspend fun createTransaction(@Body body: CreateTransactionRequest): ApiEnvelope<CreateTransactionResponse>

    @PUT("transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: String,
        @Body body: UpdateTransactionRequest
    ): ApiEnvelope<Unit>

    @DELETE("transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: String): ApiEnvelope<Unit>
}
