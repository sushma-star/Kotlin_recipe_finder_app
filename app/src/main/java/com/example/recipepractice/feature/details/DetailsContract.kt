package com.example.recipepractice.feature.details

import androidx.annotation.StringRes
import com.example.recipepractice.data.model.RecipeModel

data class DetailsState(
    val id: String,
    val name: String,
    val image: String,
    val recipe: RecipeModel? = null,
    val isLoading: Boolean = true,
    val isFavorite: Boolean = false,
    val showImagePreview: Boolean = false,
    @StringRes val errorRes: Int? = null,
)

sealed interface DetailsEvent {
    data object Retry : DetailsEvent
    data object ToggleFavorite : DetailsEvent
    data object OpenImagePreview : DetailsEvent
    data object CloseImagePreview : DetailsEvent
}