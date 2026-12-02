package com.example.recipepractice.data.local


import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.recipepractice.data.model.RecipeModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

private val Context.favoritesDataStore: DataStore<Preferences> by preferencesDataStore(name = "favorites")

/** Persists favorite recipes on the device (replaces the Flutter app's Hive box). */
class FavoritesStore(context: Context, private val json: Json) {

    private val dataStore = context.applicationContext.favoritesDataStore
    private val key = stringPreferencesKey("favorite_recipes")
    private val serializer = ListSerializer(RecipeModel.serializer())

    val favorites: Flow<List<RecipeModel>> = dataStore.data.map { prefs -> decode(prefs[key]) }

    suspend fun toggle(recipe: RecipeModel) {
        dataStore.edit { prefs ->
            val current = decode(prefs[key])
            val updated = if (current.any { it.id == recipe.id }) {
                current.filterNot { it.id == recipe.id }
            } else {
                listOf(recipe) + current
            }
            prefs[key] = json.encodeToString(serializer, updated)
        }
    }

    private fun decode(raw: String?): List<RecipeModel> =
        if (raw.isNullOrBlank()) emptyList()
        else runCatching { json.decodeFromString(serializer, raw) }.getOrDefault(emptyList())
}
