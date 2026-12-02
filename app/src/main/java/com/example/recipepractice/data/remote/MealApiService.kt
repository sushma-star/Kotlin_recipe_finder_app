package com.example.recipepractice.data.remote


 import com.example.recipepractice.core.di.neywork.ApiEndpoints
import com.example.recipepractice.data.model.AreasResponse
import com.example.recipepractice.data.model.CategoriesResponse
import com.example.recipepractice.data.model.MealsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface MealApiService {

    @GET(ApiEndpoints.SEARCH)
    suspend fun searchRecipes(@Query(ApiEndpoints.QUERY_SEARCH) query: String): MealsResponse

    @GET(ApiEndpoints.LOOKUP)
    suspend fun getRecipeDetail(@Query(ApiEndpoints.QUERY_ID) id: String): MealsResponse

    @GET(ApiEndpoints.CATEGORIES)
    suspend fun getCategories(): CategoriesResponse

    @GET(ApiEndpoints.LIST)
    suspend fun getAreas(@Query(ApiEndpoints.QUERY_AREA) list: String = ApiEndpoints.LIST_ALL): AreasResponse

    @GET(ApiEndpoints.FILTER)
    suspend fun filterByCategory(@Query(ApiEndpoints.QUERY_CATEGORY) category: String): MealsResponse

    @GET(ApiEndpoints.FILTER)
    suspend fun filterByArea(@Query(ApiEndpoints.QUERY_AREA) area: String): MealsResponse
}