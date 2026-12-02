package com.example.recipepractice.core.di.di

import android.content.Context
 import com.example.recipepractice.data.NetworkModule
import com.example.recipepractice.data.local.FavoritesStore
import com.example.recipepractice.data.remote.MealApiService
import com.example.recipepractice.data.repository.FavoritesRepository
import com.example.recipepractice.data.repository.RecipeRepository

/** Simple manual dependency container (same role as Get.put in the Flutter app). */
class AppContainer(context: Context) {
    private val api: MealApiService = NetworkModule.retrofit.create(MealApiService::class.java)

    val recipeRepository = RecipeRepository(api)
    val favoritesRepository = FavoritesRepository(FavoritesStore(context, NetworkModule.json))
}