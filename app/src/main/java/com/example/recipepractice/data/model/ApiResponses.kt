package com.example.recipepractice.data.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/** search.php / lookup.php / filter.php — "meals" is null when nothing matches. */
@Serializable
data class MealsResponse(
    val meals: List<JsonObject>? = null,
) {
    fun toRecipes(): List<RecipeModel> = meals.orEmpty().map(RecipeModel::fromJson)
}

/** categories.php */
@Serializable
data class CategoriesResponse(
    val categories: List<CategoryModel>? = null,
)

@Serializable
data class CategoryModel(
    @SerialName("strCategory") val name: String = "",
)

/** list.php?a=list */
@Serializable
data class AreasResponse(
    val meals: List<AreaModel>? = null,
)

@Serializable
data class AreaModel(
    @SerialName("strArea") val name: String = "",
)