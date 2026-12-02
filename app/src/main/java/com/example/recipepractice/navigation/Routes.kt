package com.example.recipepractice.navigation


import kotlinx.serialization.Serializable

@Serializable
data object RecipesRoute

@Serializable
data object FavoritesRoute

/** name + image are passed so the header shows instantly while full details load. */
@Serializable
data class DetailsRoute(val id: String, val name: String, val image: String)