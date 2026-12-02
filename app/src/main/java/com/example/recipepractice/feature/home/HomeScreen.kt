package com.example.recipepractice.feature.home


import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.recipepractice.R
import com.example.recipepractice.core.di.theme.AppColors
import com.example.recipepractice.core.di.ui.ErrorState
import com.example.recipepractice.core.di.ui.FavoriteButton
import com.example.recipepractice.core.di.ui.GradientHeader
import com.example.recipepractice.core.di.ui.MessageState
import com.example.recipepractice.core.di.ui.NetworkImage
import com.example.recipepractice.core.di.ui.SearchableDropdown
import com.example.recipepractice.core.di.ui.ShimmerBox
import com.example.recipepractice.core.di.ui.pressScale
import com.example.recipepractice.core.di.ui.staggeredEnter
import com.example.recipepractice.data.model.RecipeModel

private const val GRID_COLUMNS = 2
private const val SHIMMER_ITEMS = 6

@Composable
fun HomeScreen(
    onRecipeClick: (RecipeModel) -> Unit,
    contentPadding: PaddingValues,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeContent(state = state, onEvent = viewModel::onEvent, onRecipeClick = onRecipeClick, contentPadding = contentPadding)
}

@Composable
private fun HomeContent(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    onRecipeClick: (RecipeModel) -> Unit,
    contentPadding: PaddingValues,
) {
    Column(Modifier.fillMaxSize().background(AppColors.Background)) {
        GradientHeader(
            title = stringResource(R.string.home_title),
            subtitle = stringResource(R.string.home_subtitle),
            actions = {
                val rotation by animateFloatAsState(if (state.sortOrder == SortOrder.AZ) 0f else 180f, label = "sortRot")
                IconButton(onClick = { onEvent(HomeEvent.ToggleSort) }) {
                    Icon(
                        Icons.Rounded.SortByAlpha,
                        contentDescription = stringResource(if (state.sortOrder == SortOrder.AZ) R.string.sort_za else R.string.sort_az),
                        tint = AppColors.TextOnDark,
                        modifier = Modifier.graphicsLayer { rotationX = rotation },
                    )
                }
                IconButton(onClick = { onEvent(HomeEvent.ToggleLayout) }) {
                    AnimatedContent(
                        targetState = state.isGrid,
                        transitionSpec = { (scaleIn() + fadeIn()) togetherWith (scaleOut() + fadeOut()) },
                        label = "layoutIcon",
                    ) { grid ->
                        Icon(
                            if (grid) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                            contentDescription = stringResource(if (grid) R.string.switch_to_list else R.string.switch_to_grid),
                            tint = AppColors.TextOnDark,
                        )
                    }
                }
            },
            bottomContent = {
                Spacer(Modifier.height(14.dp))
                SearchField(query = state.query, onEvent = onEvent, modifier = Modifier.padding(end = 12.dp))
            },
        )

        FilterRow(state = state, onEvent = onEvent)

        Box(Modifier.weight(1f)) {
            AnimatedContent(
                targetState = when {
                    state.isLoading -> ContentMode.Loading
                    state.errorRes != null -> ContentMode.Error
                    state.recipes.isEmpty() -> ContentMode.Empty
                    else -> ContentMode.Results
                },
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "homeContent",
            ) { mode ->
                when (mode) {
                    ContentMode.Loading -> LoadingPlaceholders(isGrid = state.isGrid, contentPadding = contentPadding)
                    ContentMode.Error -> ErrorState(messageRes = state.errorRes ?: R.string.error_generic, onRetry = { onEvent(HomeEvent.Retry) })
                    ContentMode.Empty -> MessageState(
                        icon = Icons.Rounded.RestaurantMenu,
                        title = stringResource(R.string.no_recipes_title),
                        message = stringResource(R.string.no_recipes_message),
                        actionLabel = if (state.activeFilterCount > 0) stringResource(R.string.clear_all) else null,
                        onAction = { onEvent(HomeEvent.ClearAll) },
                    )
                    ContentMode.Results -> AnimatedContent(
                        targetState = state.isGrid,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "layoutSwitch",
                    ) { grid ->
                        if (grid) {
                            RecipeGrid(state, onEvent, onRecipeClick, contentPadding)
                        } else {
                            RecipeList(state, onEvent, onRecipeClick, contentPadding)
                        }
                    }
                }
            }
        }
    }
}

private enum class ContentMode { Loading, Error, Empty, Results }

@Composable
private fun SearchField(query: String, onEvent: (HomeEvent) -> Unit, modifier: Modifier = Modifier) {
    val focusManager = LocalFocusManager.current
    TextField(
        value = query,
        onValueChange = { onEvent(HomeEvent.QueryChanged(it)) },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AppColors.Primary) },
        trailingIcon = {
            AnimatedVisibility(visible = query.isNotEmpty(), enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
                IconButton(onClick = {
                    onEvent(HomeEvent.ClearSearch)
                    focusManager.clearFocus()
                }) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.clear))
                }
            }
        },
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = AppColors.Surface,
            unfocusedContainerColor = AppColors.Surface,
            focusedIndicatorColor = AppColors.Transparent,
            unfocusedIndicatorColor = AppColors.Transparent,
            cursorColor = AppColors.Primary,
        ),
    )
}

@Composable
private fun FilterRow(state: HomeState, onEvent: (HomeEvent) -> Unit) {
    Column(Modifier.padding(horizontal = 12.dp).padding(top = 12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SearchableDropdown(
                label = stringResource(R.string.filter_category),
                options = state.categories,
                selected = state.selectedCategory,
                onSelected = { onEvent(HomeEvent.CategorySelected(it)) },
                leadingIcon = Icons.Rounded.Category,
                modifier = Modifier.weight(1f),
            )
            SearchableDropdown(
                label = stringResource(R.string.filter_area),
                options = state.areas,
                selected = state.selectedArea,
                onSelected = { onEvent(HomeEvent.AreaSelected(it)) },
                leadingIcon = Icons.Rounded.Public,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedContent(targetState = state.activeFilterCount, label = "filterCount") { count ->
                Text(
                    stringResource(R.string.active_filters, count),
                    style = MaterialTheme.typography.titleSmall,
                    color = AppColors.TextPrimary,
                )
            }
            if (!state.isLoading && state.errorRes == null) {
                Text(
                    "  •  " + pluralStringResource(R.plurals.results_count, state.recipes.size, state.recipes.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.TextSecondary,
                )
            }
            Spacer(Modifier.weight(1f))
            AnimatedVisibility(visible = state.activeFilterCount > 0, enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
                TextButton(onClick = { onEvent(HomeEvent.ClearAll) }) {
                    Text(stringResource(R.string.clear_all), color = AppColors.Primary)
                }
            }
        }
    }
}

@Composable
private fun RecipeGrid(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    onRecipeClick: (RecipeModel) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(GRID_COLUMNS),
        contentPadding = listPadding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        itemsIndexed(state.recipes, key = { _, r -> r.id }) { index, recipe ->
            RecipeGridCard(
                recipe = recipe,
                isFavorite = recipe.id in state.favoriteIds,
                onClick = { onRecipeClick(recipe) },
                onToggleFavorite = { onEvent(HomeEvent.ToggleFavorite(recipe)) },
                modifier = Modifier.animateItem().staggeredEnter(index),
            )
        }
    }
}

@Composable
private fun RecipeList(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    onRecipeClick: (RecipeModel) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        contentPadding = listPadding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        itemsIndexed(state.recipes, key = { _, r -> r.id }) { index, recipe ->
            RecipeListCard(
                recipe = recipe,
                isFavorite = recipe.id in state.favoriteIds,
                onClick = { onRecipeClick(recipe) },
                onToggleFavorite = { onEvent(HomeEvent.ToggleFavorite(recipe)) },
                modifier = Modifier.animateItem().staggeredEnter(index),
            )
        }
    }
}

private fun listPadding(outer: PaddingValues) = PaddingValues(
    start = 12.dp, end = 12.dp, top = 8.dp,
    bottom = outer.calculateBottomPadding() + 16.dp,
)

@Composable
private fun RecipeGridCard(
    recipe: RecipeModel,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    Card(
        modifier = modifier
            .aspectRatio(0.78f)
            .pressScale(interaction)
            .clip(RoundedCornerShape(20.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Box(Modifier.fillMaxSize()) {
            NetworkImage(url = recipe.image, contentDescription = recipe.name, modifier = Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(AppColors.ImageBottomScrim))
            FavoriteButton(
                isFavorite = isFavorite,
                onToggle = onToggleFavorite,
                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
            )
            Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                if (recipe.category.isNotEmpty() || recipe.area.isNotEmpty()) {
                    Surface(color = AppColors.Primary, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            listOf(recipe.category, recipe.area).filter { it.isNotEmpty() }.joinToString(" • "),
                            style = MaterialTheme.typography.labelMedium,
                            color = AppColors.TextOnDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Text(
                    recipe.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = AppColors.TextOnDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun RecipeListCard(
    recipe: RecipeModel,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction, 0.98f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            NetworkImage(
                url = recipe.image,
                contentDescription = recipe.name,
                modifier = Modifier.size(76.dp).clip(RoundedCornerShape(14.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(recipe.name, style = MaterialTheme.typography.titleMedium, color = AppColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                val meta = listOf(recipe.category, recipe.area).filter { it.isNotEmpty() }.joinToString(" • ")
                if (meta.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(meta, style = MaterialTheme.typography.bodyMedium, color = AppColors.Primary)
                }
            }
            FavoriteButton(
                isFavorite = isFavorite,
                onToggle = onToggleFavorite,
                background = AppColors.PrimarySoft,
                idleTint = AppColors.Primary,
            )
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AppColors.TextSecondary)
        }
    }
}

@Composable
private fun LoadingPlaceholders(isGrid: Boolean, contentPadding: PaddingValues) {
    if (isGrid) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(GRID_COLUMNS),
            contentPadding = listPadding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            userScrollEnabled = false,
        ) {
            items(SHIMMER_ITEMS) {
                ShimmerBox(Modifier.aspectRatio(0.78f), RoundedCornerShape(20.dp))
            }
        }
    } else {
        LazyColumn(
            contentPadding = listPadding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            userScrollEnabled = false,
        ) {
            items(SHIMMER_ITEMS) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(AppColors.Surface).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ShimmerBox(Modifier.size(76.dp), RoundedCornerShape(14.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        ShimmerBox(Modifier.fillMaxWidth().height(14.dp), RoundedCornerShape(6.dp))
                        Spacer(Modifier.height(8.dp))
                        ShimmerBox(Modifier.width(120.dp).height(12.dp), RoundedCornerShape(6.dp))
                    }
                }
            }
        }
    }
}