package com.example.recipepractice


 import com.example.recipepractice.data.NetworkModule
import com.example.recipepractice.data.model.MealsResponse
import com.example.recipepractice.data.model.RecipeModel
import com.example.recipepractice.feature.home.HomeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeModelTest {

    private val sample = """
        {"meals":[{"idMeal":"52772","strMeal":"Teriyaki Chicken Casserole","strCategory":"Chicken",
        "strArea":"Japanese","strInstructions":"Preheat oven to 350.\r\nCombine soy sauce.\r\n\r\nSTEP 3 Bake 1.5 hours.",
        "strMealThumb":"https://x/img.jpg","strYoutube":"https://www.youtube.com/watch?v=4aZr5hZXP_s",
        "strIngredient1":"soy sauce","strMeasure1":"3/4 cup","strIngredient2":"water","strMeasure2":" ",
        "strIngredient3":"","strMeasure3":"","strIngredient4":null,"strMeasure4":null}]}
    """.trimIndent()

    private fun parse(): RecipeModel =
        NetworkModule.json.decodeFromString(MealsResponse.serializer(), sample).toRecipes().single()

    @Test
    fun parsesFieldsAndSkipsEmptyIngredients() {
        val recipe = parse()
        assertEquals("52772", recipe.id)
        assertEquals("Japanese", recipe.area)
        assertEquals(2, recipe.ingredients.size)
        assertEquals("3/4 cup", recipe.ingredients[0].measure)
        assertEquals("", recipe.ingredients[1].measure)
    }

    @Test
    fun splitsStepsOnLinesAndStripsStepHeadings() {
        assertEquals(listOf("Preheat oven to 350.", "Combine soy sauce.", "Bake 1.5 hours."), parse().steps)
    }

    @Test
    fun splitsSingleParagraphBySentenceWithoutBreakingDecimals() {
        val steps = RecipeModel.splitSteps("Add 1.5 cups flour. Stir well. Bake.")
        assertEquals(listOf("Add 1.5 cups flour.", "Stir well.", "Bake."), steps)
    }

    @Test
    fun extractsYoutubeId() {
        assertEquals("4aZr5hZXP_s", parse().youtubeId)
        assertEquals("abcDEF123", RecipeModel.extractYoutubeId("https://youtu.be/abcDEF123?t=3"))
        assertNull(RecipeModel.extractYoutubeId(""))
    }

    @Test
    fun nullMealsMeansEmptyList() {
        val empty = NetworkModule.json.decodeFromString(MealsResponse.serializer(), """{"meals":null}""")
        assertTrue(empty.toRecipes().isEmpty())
    }

    @Test
    fun countsActiveFilters() {
        assertEquals(0, HomeState().activeFilterCount)
        assertEquals(2, HomeState(query = "pie", selectedArea = "Indian").activeFilterCount)
    }
}