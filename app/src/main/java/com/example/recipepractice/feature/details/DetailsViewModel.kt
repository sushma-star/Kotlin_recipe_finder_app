package com.example.recipepractice.feature.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.example.recipepractice.RecipeFinderApp
import com.example.recipepractice.core.di.ui.toMessageRes
import com.example.recipepractice.data.model.RecipeModel
import com.example.recipepractice.data.repository.FavoritesRepository
import com.example.recipepractice.data.repository.RecipeRepository
import com.example.recipepractice.navigation.DetailsRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val recipeRepository: RecipeRepository,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<DetailsRoute>()

    private val _state = MutableStateFlow(DetailsState(id = route.id, name = route.name, image = route.image))
    val state: StateFlow<DetailsState> = _state.asStateFlow()

    init {
        load()
        viewModelScope.launch {
            favoritesRepository.favoriteIds.collect { ids -> _state.update { it.copy(isFavorite = route.id in ids) } }
        }
    }

    fun onEvent(event: DetailsEvent) {
        when (event) {
            DetailsEvent.Retry -> load()
            DetailsEvent.ToggleFavorite -> viewModelScope.launch {
                val s = _state.value
                favoritesRepository.toggle(s.recipe ?: RecipeModel(id = s.id, name = s.name, image = s.image))
            }
            DetailsEvent.OpenImagePreview -> _state.update { it.copy(showImagePreview = true) }
            DetailsEvent.CloseImagePreview -> _state.update { it.copy(showImagePreview = false) }
        }
    }

    /** Always fetches full details by id — list/filter results don't include ingredients or steps. */
    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorRes = null) }
            recipeRepository.detail(route.id)
                .onSuccess { recipe ->
                    _state.update {
                        it.copy(isLoading = false, recipe = recipe, name = recipe.name, image = recipe.image.ifEmpty { it.image })
                    }
                }
                .onFailure { error -> _state.update { it.copy(isLoading = false, errorRes = error.toMessageRes()) } }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as RecipeFinderApp
                DetailsViewModel(createSavedStateHandle(), app.container.recipeRepository, app.container.favoritesRepository)
            }
        }
    }
}