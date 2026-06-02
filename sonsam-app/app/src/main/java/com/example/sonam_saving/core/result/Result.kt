package com.example.sonam_saving.core.result

sealed class Result<T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error<T>(
        val statusCode: Int? = null,
        val message: String = "Unknown error",
        val error: String? = null
    ) : Result<T>()
    class Unauthorized<T> : Result<T>()
    class Loading<T> : Result<T>()
}
