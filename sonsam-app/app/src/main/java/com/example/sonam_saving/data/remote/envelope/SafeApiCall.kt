package com.example.sonam_saving.data.remote.envelope

import com.example.sonam_saving.core.result.Result
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import retrofit2.HttpException
import java.io.IOException

suspend inline fun <T> safeApiCall(
    crossinline apiCall: suspend () -> ApiEnvelope<T>
): Result<T> = try {
    val envelope = apiCall()
    when {
        envelope.statusCode in 200..299 -> {
            @Suppress("UNCHECKED_CAST")
            Result.Success((envelope.data ?: Unit) as T)
        }
        envelope.statusCode == 401 -> {
            Result.Unauthorized()
        }
        else -> {
            val message = when (val msg = envelope.message) {
                is JsonArray -> msg.map { it.asString }.joinToString("\n")
                else -> msg?.asString ?: envelope.error ?: "Unknown error"
            }
            Result.Error(
                statusCode = envelope.statusCode,
                message = message,
                error = envelope.error
            )
        }
    }
} catch (e: HttpException) {
    try {
        val errorBody = e.response()?.errorBody()?.string()
        val envelope = com.google.gson.Gson().fromJson(errorBody, ApiEnvelope::class.java)
        val message = when (val msg = envelope.message) {
            is JsonArray -> msg.map { it.asString }.joinToString("\n")
            else -> msg?.asString ?: envelope.error ?: "Unknown error"
        }
        when {
            e.code() == 401 -> Result.Unauthorized()
            else -> Result.Error(
                statusCode = e.code(),
                message = message,
                error = envelope.error
            )
        }
    } catch (parseError: Exception) {
        Result.Error(
            statusCode = e.code(),
            message = e.message ?: "HTTP Error ${e.code()}",
            error = e.message
        )
    }
} catch (e: IOException) {
    Result.Error(message = "Network error: ${e.message ?: "No internet connection"}")
} catch (e: Exception) {
    Result.Error(message = "Unexpected error: ${e.message ?: "Unknown"}")
}
