package com.example.sonam_saving.data.remote.api

import com.example.sonam_saving.data.remote.dto.finance.AccountDto
import com.example.sonam_saving.data.remote.dto.finance.AccountQrDto
import com.example.sonam_saving.data.remote.envelope.ApiEnvelope
import retrofit2.http.GET

interface AccountApiService {
    @GET("account/me")
    suspend fun getAccount(): ApiEnvelope<AccountDto>

    @GET("account/qr")
    suspend fun getAccountQr(): ApiEnvelope<AccountQrDto>
}
