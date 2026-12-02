package com.example.recipepractice.feature.favorites

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.recipepractice.R
import com.example.recipepractice.core.di.theme.AppColors
import com.example.recipepractice.core.di.ui.FavoriteButton
import com.example.recipepractice.core.di.ui.GradientHeader
import com.example.recipepractice.core.di.ui.MessageState
import com.example.recipepractice.core.di.ui.NetworkImage
import com.example.recipepractice.core.di.ui.pressScale
import com.example.recipepractice.core.di.ui.staggeredEnter
import com.example.recipepractice.data.model.RecipeModel

@Composable
fun FavoritesScreen(
    onRecipeClick: (RecipeModel) -> Unit,
    contentPadding: PaddingValues,
    viewModel: FavoritesViewModel = viewModel(factory = FavoritesViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(AppColors.Background)) {
        GradientHeader(
            title = stringResource(R.string.favorites_title),
            subtitle = pluralStringResource(R.plurals.favorites_count, state.favorites.size, state.favorites.size),
        )
        AnimatedContent(
            targetState = state.favorites.isEmpty() && !state.isLoading,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "favContent",
        ) { empty ->
            if (empty) {
                MessageState(
                    icon = Icons.Rounded.FavoriteBorder,
                    title = stringResource(R.string.no_favorites_title),
                    message = stringResource(R.string.no_favorites_message),
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp, end = 16.dp, top = 16.dp,
                        bottom = contentPadding.calculateBottomPadding() + 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(state.favorites, key = { _, r -> r.id }) { index, recipe ->
                        FavoriteCard(
                            recipe = recipe,
                            onClick = { onRecipeClick(recipe) },
                            onRemove = { viewModel.onEvent(FavoritesEvent.Remove(recipe)) },
                            modifier = Modifier.animateItem().staggeredEnter(index),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteCard(recipe: RecipeModel, onClick: () -> Unit, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction, 0.98f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            NetworkImage(
                url = recipe.image,
                contentDescription = recipe.name,
                modifier = Modifier.size(116.dp).clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)),
            )
            Column(Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 12.dp)) {
                Text(recipe.name, style = MaterialTheme.typography.titleMedium, color = AppColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                val meta = listOf(recipe.category, recipe.area).filter { it.isNotEmpty() }.joinToString(" • ")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        meta.ifEmpty { stringResource(R.string.saved_recipe) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.TextSecondary,
                        maxLines = 1,
                    )
                }
            }
            Box(Modifier.padding(end = 12.dp)) {
                FavoriteButton(isFavorite = true, onToggle = onRemove, background = AppColors.PrimarySoft, idleTint = AppColors.Primary)
            }
        }
    }
}