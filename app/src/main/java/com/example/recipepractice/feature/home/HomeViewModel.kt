package com.example.recipepractice.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.recipepractice.RecipeFinderApp
import com.example.recipepractice.core.di.ui.toMessageRes
import com.example.recipepractice.data.model.RecipeModel
import com.example.recipepractice.data.repository.FavoritesRepository
import com.example.recipepractice.data.repository.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val recipeRepository: RecipeRepository,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadFilters()
        loadRecipes(debounce = false)
        viewModelScope.launch {
            favoritesRepository.favoriteIds.collect { ids -> _state.update { it.copy(favoriteIds = ids) } }
        }
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.QueryChanged -> {
                // Searching by name replaces any category/area filter (the API supports one at a time).
                _state.update { it.copy(query = event.query, selectedCategory = null, selectedArea = null) }
                loadRecipes(debounce = true)
            }
            HomeEvent.ClearSearch -> {
                _state.update { it.copy(query = "") }
                loadRecipes(debounce = false)
            }
            is HomeEvent.CategorySelected -> {
                _state.update { it.copy(selectedCategory = event.category, selectedArea = null, query = "") }
                loadRecipes(debounce = false)
            }
            is HomeEvent.AreaSelected -> {
                _state.update { it.copy(selectedArea = event.area, selectedCategory = null, query = "") }
                loadRecipes(debounce = false)
            }
            HomeEvent.ClearAll -> {
                _state.update { it.copy(query = "", selectedCategory = null, selectedArea = null) }
                loadRecipes(debounce = false)
            }
            HomeEvent.ToggleLayout -> _state.update { it.copy(isGrid = !it.isGrid) }
            HomeEvent.ToggleSort -> _state.update {
                val order = if (it.sortOrder == SortOrder.AZ) SortOrder.ZA else SortOrder.AZ
                it.copy(sortOrder = order, recipes = it.recipes.sortedBy(order))
            }
            is HomeEvent.ToggleFavorite -> viewModelScope.launch { favoritesRepository.toggle(event.recipe) }
            HomeEvent.Retry -> {
                if (_state.value.categories.isEmpty() || _state.value.areas.isEmpty()) loadFilters()
                loadRecipes(debounce = false)
            }
        }
    }

    private fun loadFilters() {
        viewModelScope.launch {
            recipeRepository.categories().onSuccess { list -> _state.update { it.copy(categories = list) } }
        }
        viewModelScope.launch {
            recipeRepository.areas().onSuccess { list -> _state.update { it.copy(areas = list.sorted()) } }
        }
    }

    private fun loadRecipes(debounce: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (debounce) delay(SEARCH_DEBOUNCE_MS)
            _state.update { it.copy(isLoading = true, errorRes = null) }

            val current = _state.value
            val result = when {
                current.selectedCategory != null -> recipeRepository.byCategory(current.selectedCategory)
                current.selectedArea != null -> recipeRepository.byArea(current.selectedArea)
                else -> recipeRepository.search(current.query.trim())
            }

            result
                .onSuccess { list ->
                    _state.update { it.copy(isLoading = false, recipes = list.sortedBy(it.sortOrder)) }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, recipes = emptyList(), errorRes = error.toMessageRes()) }
                }
        }
    }

    private fun List<RecipeModel>.sortedBy(order: SortOrder): List<RecipeModel> = when (order) {
        SortOrder.AZ -> sortedBy { it.name.lowercase() }
        SortOrder.ZA -> sortedByDescending { it.name.lowercase() }
    }

    companion object {
        private const val SEARCH_DEBOUNCE_MS = 400L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as RecipeFinderApp
                HomeViewModel(app.container.recipeRepository, app.container.favoritesRepository)
            }
        }
    }
}