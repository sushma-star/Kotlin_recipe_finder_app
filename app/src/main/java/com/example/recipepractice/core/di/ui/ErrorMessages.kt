package com.example.recipepractice.core.di.ui


import androidx.annotation.StringRes
import com.example.recipepractice.R
import com.example.recipepractice.data.repository.AppError

@StringRes
fun Throwable.toMessageRes(): Int = when (this){
    AppError. Network ->R.string.error_network
    AppError .NotFound -> R.string .error_not_found
    else -> R.string.error_generic
}
