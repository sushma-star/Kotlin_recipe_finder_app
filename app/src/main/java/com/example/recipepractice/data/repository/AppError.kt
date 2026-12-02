package com.example.recipepractice.data.repository

/** Typed failures returned by the repositories; mapped to user messages in core/di/ui/ErrorMessages.kt. */
sealed class AppError : Exception() {
    data object Network : AppError()
    data object NotFound : AppError()
    data object Unknown : AppError()
}
