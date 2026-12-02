package com.example.recipepractice.data.repository

import com.example.recipepractice.data.model.RecipeModel
import com.example.recipepractice.data.remote.MealApiService
import kotlinx.coroutines.CancellationException
import java.io.IOException

class RecipeRepository(private val api: MealApiService) {

    suspend fun search(query: String): Result<List<RecipeModel>> =
        safeCall { api.searchRecipes(query).toRecipes() }

    suspend fun detail(id: String): Result<RecipeModel> =
        safeCall { api.getRecipeDetail(id).toRecipes().firstOrNull() ?: throw AppError.NotFound }

    suspend fun categories(): Result<List<String>> =
        safeCall { api.getCategories().categories.orEmpty().map { it.name }.filter { it.isNotBlank() } }

    suspend fun areas(): Result<List<String>> =
        safeCall { api.getAreas().meals.orEmpty().map { it.name }.filter { it.isNotBlank() } }

    suspend fun byCategory(category: String): Result<List<RecipeModel>> =
        safeCall { api.filterByCategory(category).toRecipes() }

    suspend fun byArea(area: String): Result<List<RecipeModel>> =
        safeCall { api.filterByArea(area).toRecipes() }

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: AppError) {
        Result.failure(e)
    } catch (e: IOException) {
        Result.failure(AppError.Network)
    } catch (e: Exception) {
        Result.failure(AppError.Unknown)
    }
}