package com.example.recipepractice.feature.favorites

import com.example.recipepractice.data.model.RecipeModel


data class FavoritesState(
    val favorites: List<RecipeModel> = emptyList(),
    val isLoading: Boolean = true,
)

sealed interface FavoritesEvent {
    data class Remove(val recipe: RecipeModel) : FavoritesEvent
}