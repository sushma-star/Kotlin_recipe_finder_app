package com.example.recipepractice.data.repository

import com.example.recipepractice.data.local.FavoritesStore
import com.example.recipepractice.data.model.RecipeModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


class FavoritesRepository(private val store: FavoritesStore) {

    val favorites: Flow<List<RecipeModel>> = store.favorites

    val favoriteIds: Flow<Set<String>> = store.favorites.map { list -> list.map { it.id }.toSet() }

    suspend fun toggle(recipe: RecipeModel) = store.toggle(recipe)
}