package com.example.sonam_saving.data.remote.envelope

import com.google.gson.JsonElement

data class ApiEnvelope<T>(
    val statusCode: Int,
    val message: JsonElement? = null,
    val data: T? = null,
    val error: String? = null
)
