package com.example.recipepractice.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Serializable
data class IngredientModel(
    val name: String,
    val measure: String = "",
)

@Serializable
data class RecipeModel(
    val id: String,
    val name: String,
    val image: String = "",
    val category: String = "",
    val area: String = "",
    val instructions: String = "",
    val youtube: String = "",
    val ingredients: List<IngredientModel> = emptyList(),
) {
    /** Instructions broken into readable steps (handles "STEP 1" headings and plain paragraphs). */
    val steps: List<String> get() = splitSteps(instructions)

    /** YouTube video id, or null when the recipe has no valid video link. */
    val youtubeId: String? get() = extractYoutubeId(youtube)

    companion object {
        private const val MAX_INGREDIENTS = 20
        private val STEP_HEADING = Regex("""^(step\s*\d+[:.)]?|\d+[.)])\s*""", RegexOption.IGNORE_CASE)
        private val SENTENCE_END = Regex("""(?<=[.!?])\s+(?=[A-Z])""")
        private val YOUTUBE_ID = Regex("""^[A-Za-z0-9_-]{6,}$""")

        /** Builds a recipe from a raw TheMealDB "meal" object (search, lookup or filter result). */
        fun fromJson(json: JsonObject): RecipeModel {
            fun field(key: String) = (json[key] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()

            val ingredients = (1..MAX_INGREDIENTS).mapNotNull { i ->
                val name = field("strIngredient$i")
                if (name.isEmpty()) null else IngredientModel(name, field("strMeasure$i"))
            }

            return RecipeModel(
                id = field("idMeal"),
                name = field("strMeal"),
                image = field("strMealThumb"),
                category = field("strCategory"),
                area = field("strArea"),
                instructions = field("strInstructions"),
                youtube = field("strYoutube"),
                ingredients = ingredients,
            )
        }

        fun splitSteps(instructions: String): List<String> {
            val lines = instructions
                .split('\n', '\r')
                .map { it.trim().replace(STEP_HEADING, "").trim() }
                .filter { it.isNotEmpty() }

            val paragraphs = if (lines.size > 1) lines else listOf(instructions.trim())
            return paragraphs
                .flatMap { p -> if (lines.size > 1) listOf(p) else p.split(SENTENCE_END) }
                .map { it.trim() }
                .filter { it.isNotEmpty() && it.any(Char::isLetter) }
        }

        fun extractYoutubeId(url: String): String? {
            if (url.isBlank()) return null
            val id = when {
                "v=" in url -> url.substringAfter("v=").substringBefore('&')
                "youtu.be/" in url -> url.substringAfter("youtu.be/").substringBefore('?')
                "/embed/" in url -> url.substringAfter("/embed/").substringBefore('?')
                "/shorts/" in url -> url.substringAfter("/shorts/").substringBefore('?')
                else -> ""
            }.trim()
            return id.takeIf { YOUTUBE_ID.matches(it) }
        }
    }
}
