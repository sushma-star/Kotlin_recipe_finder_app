package com.example.recipepractice.feature.home


import androidx.annotation.StringRes
import com.example.recipepractice.data.model.RecipeModel

enum class SortOrder { AZ, ZA }

/** Everything the Recipes screen renders. */
data class HomeState(
    val query: String = "",
    val recipes: List<RecipeModel> = emptyList(),
    val categories: List<String> = emptyList(),
    val areas: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val selectedArea: String? = null,
    val isLoading: Boolean = true,
    val isGrid: Boolean = true,
    val sortOrder: SortOrder = SortOrder.AZ,
    val favoriteIds: Set<String> = emptySet(),
    @StringRes val errorRes: Int? = null,
) {
    val activeFilterCount: Int
        get() = listOf(query.isNotBlank(), selectedCategory != null, selectedArea != null).count { it }
}

/** User actions on the Recipes screen. */
sealed interface HomeEvent {
    data class QueryChanged(val query: String) : HomeEvent
    data object ClearSearch : HomeEvent
    data class CategorySelected(val category: String?) : HomeEvent
    data class AreaSelected(val area: String?) : HomeEvent
    data object ClearAll : HomeEvent
    data object ToggleLayout : HomeEvent
    data object ToggleSort : HomeEvent
    data class ToggleFavorite(val recipe: RecipeModel) : HomeEvent
    data object Retry : HomeEvent
}