package com.example.recipepractice.feature.details


import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.recipepractice.R
 import com.example.recipepractice.core.di.neywork.ApiEndpoints
import com.example.recipepractice.core.di.theme.AppColors
import com.example.recipepractice.core.di.ui.ErrorState
import com.example.recipepractice.core.di.ui.FavoriteButton
import com.example.recipepractice.core.di.ui.MessageState
import com.example.recipepractice.core.di.ui.NetworkImage
import com.example.recipepractice.core.di.ui.ShimmerBox
import com.example.recipepractice.core.di.ui.pressScale
import com.example.recipepractice.core.di.ui.staggeredEnter
import com.example.recipepractice.data.model.RecipeModel
import kotlinx.coroutines.launch

private val HeaderHeight = 300.dp

private enum class DetailsTab(val titleRes: Int) {
    Overview(R.string.tab_overview),
    Ingredients(R.string.tab_ingredients),
    Steps(R.string.tab_steps),
}

@Composable
fun DetailsScreen(
    onBack: () -> Unit,
    viewModel: DetailsViewModel = viewModel(factory = DetailsViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(AppColors.Background)) {
        Header(state = state, onBack = onBack, onEvent = viewModel::onEvent)
        AnimatedContent(
            targetState = when {
                state.recipe != null -> 0
                state.errorRes != null -> 1
                else -> 2
            },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "detailsBody",
            modifier = Modifier.weight(1f),
        ) { mode ->
            when (mode) {
                0 -> state.recipe?.let { RecipeTabs(it) }
                1 -> ErrorState(messageRes = state.errorRes ?: R.string.error_generic, onRetry = { viewModel.onEvent(DetailsEvent.Retry) })
                else -> DetailsLoading()
            }
        }
    }

    if (state.showImagePreview) {
        ImagePreviewDialog(url = state.image, name = state.name, onDismiss = { viewModel.onEvent(DetailsEvent.CloseImagePreview) })
    }
}

@Composable
private fun Header(state: DetailsState, onBack: () -> Unit, onEvent: (DetailsEvent) -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(HeaderHeight)
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)),
    ) {
        NetworkImage(
            url = state.image,
            contentDescription = state.name,
            modifier = Modifier.fillMaxSize().clickable { onEvent(DetailsEvent.OpenImagePreview) },
        )
        Box(Modifier.fillMaxSize().background(AppColors.HeaderImageScrim))

        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            CircleIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack)
            FavoriteButton(
                isFavorite = state.isFavorite,
                onToggle = { onEvent(DetailsEvent.ToggleFavorite) },
                size = 44.dp,
                background = AppColors.Surface,
                idleTint = AppColors.Favorite,
            )
        }

        Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
            val recipe = state.recipe
            if (recipe != null && recipe.category.isNotEmpty()) {
                Surface(color = AppColors.Primary, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        listOf(recipe.category, recipe.area).filter { it.isNotEmpty() }.joinToString(" • "),
                        style = MaterialTheme.typography.labelMedium,
                        color = AppColors.TextOnDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
            Text(
                state.name,
                style = MaterialTheme.typography.headlineSmall,
                color = AppColors.TextOnDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CircleIconButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier
            .size(44.dp)
            .pressScale(interaction, 0.85f)
            .clip(CircleShape)
            .background(AppColors.Surface)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = AppColors.TextPrimary)
    }
}

@Composable
private fun RecipeTabs(recipe: RecipeModel) {
    val tabs = DetailsTab.entries
    val pagerState = rememberPagerState { tabs.size }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = AppColors.Background,
            contentColor = AppColors.Primary,
            indicator = {
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(pagerState.currentPage, matchContentSize = true),
                    width = 48.dp,
                    color = AppColors.Primary,
                )
            },
            divider = {},
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = pagerState.currentPage == index
                val color by animateColorAsState(if (selected) AppColors.Primary else AppColors.TextSecondary, label = "tabColor")
                Tab(
                    selected = selected,
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    text = { Text(stringResource(tab.titleRes), color = color, style = MaterialTheme.typography.titleSmall) },
                )
            }
        }
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            when (tabs[page]) {
                DetailsTab.Overview -> OverviewTab(recipe)
                DetailsTab.Ingredients -> IngredientsTab(recipe)
                DetailsTab.Steps -> StepsTab(recipe)
            }
        }
    }
}

private val tabPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp)

@Composable
private fun OverviewTab(recipe: RecipeModel) {
    val notAvailable = stringResource(R.string.not_available)
    LazyColumn(contentPadding = tabPadding, verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.navigationBarsPadding()) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoCard(Icons.Rounded.Category, stringResource(R.string.label_category), recipe.category.ifEmpty { notAvailable }, Modifier.weight(1f).staggeredEnter(0))
                InfoCard(Icons.Rounded.Public, stringResource(R.string.label_cuisine), recipe.area.ifEmpty { notAvailable }, Modifier.weight(1f).staggeredEnter(1))
            }
        }
        item {
            InfoCard(
                Icons.Rounded.Kitchen,
                stringResource(R.string.label_ingredients_count),
                recipe.ingredients.size.toString(),
                Modifier.fillMaxWidth().staggeredEnter(2),
            )
        }
        item {
            Text(
                stringResource(R.string.video_tutorial),
                style = MaterialTheme.typography.titleLarge,
                color = AppColors.TextPrimary,
                modifier = Modifier.padding(top = 8.dp).staggeredEnter(3),
            )
        }
        item {
            val videoId = recipe.youtubeId
            if (videoId != null) VideoCard(videoId = videoId, url = recipe.youtube, modifier = Modifier.staggeredEnter(4))
            else VideoUnavailable(Modifier.staggeredEnter(4))
        }
    }
}

@Composable
private fun InfoCard(icon: ImageVector, title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(AppColors.PrimarySoft, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = AppColors.Primary)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelMedium, color = AppColors.TextSecondary)
                Text(value, style = MaterialTheme.typography.titleMedium, color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** YouTube thumbnail with a play button; opens the video in the YouTube app or browser. */
@Composable
private fun VideoCard(videoId: String, url: String, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .pressScale(interaction, 0.97f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(interactionSource = interaction, indication = null) { uriHandler.openUri(url) },
    ) {
        NetworkImage(url = ApiEndpoints.YOUTUBE_THUMBNAIL.format(videoId), contentDescription = null, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(AppColors.ScrimLight))
        Box(Modifier.align(Alignment.Center).size(64.dp).background(AppColors.Primary, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.watch_on_youtube), tint = AppColors.TextOnDark, modifier = Modifier.size(40.dp))
        }
        Surface(
            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
            color = AppColors.ScrimDark,
            shape = RoundedCornerShape(10.dp),
        ) {
            Text(
                stringResource(R.string.watch_on_youtube),
                style = MaterialTheme.typography.labelMedium,
                color = AppColors.TextOnDark,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun VideoUnavailable(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().height(180.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.SurfaceVariant),
    ) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Rounded.VideocamOff, contentDescription = null, tint = AppColors.TextSecondary, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.video_unavailable_title), style = MaterialTheme.typography.titleMedium, color = AppColors.TextPrimary)
            Text(stringResource(R.string.video_unavailable_message), style = MaterialTheme.typography.bodyMedium, color = AppColors.TextSecondary)
        }
    }
}

@Composable
private fun IngredientsTab(recipe: RecipeModel) {
    if (recipe.ingredients.isEmpty()) {
        MessageState(Icons.Rounded.Kitchen, stringResource(R.string.no_ingredients), "")
        return
    }
    // Tap an ingredient to tick it off while cooking.
    var checked by rememberSaveable(recipe.id) { mutableStateOf(setOf<Int>()) }
    LazyColumn(contentPadding = tabPadding, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.navigationBarsPadding()) {
        itemsIndexed(recipe.ingredients) { index, ingredient ->
            val isChecked = index in checked
            val container by animateColorAsState(if (isChecked) AppColors.PrimarySoft else AppColors.Surface, label = "ingBg")
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEnter(index)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { checked = if (isChecked) checked - index else checked + index },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = container),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    AnimatedContent(targetState = isChecked, label = "ingCheck") { c ->
                        Icon(
                            if (c) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = AppColors.Primary,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        ingredient.name,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isChecked) AppColors.TextSecondary else AppColors.TextPrimary,
                        textDecoration = if (isChecked) TextDecoration.LineThrough else null,
                    )
                    if (ingredient.measure.isNotEmpty()) {
                        Surface(color = AppColors.PrimarySoft, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                ingredient.measure,
                                style = MaterialTheme.typography.labelMedium,
                                color = AppColors.PrimaryDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepsTab(recipe: RecipeModel) {
    val steps = remember(recipe.instructions) { recipe.steps }
    if (steps.isEmpty()) {
        MessageState(Icons.Rounded.MenuBook, stringResource(R.string.no_instructions), "")
        return
    }
    LazyColumn(contentPadding = tabPadding, verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.navigationBarsPadding()) {
        itemsIndexed(steps) { index, step ->
            Card(
                modifier = Modifier.fillMaxWidth().staggeredEnter(index),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.Surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Row(Modifier.padding(14.dp)) {
                    Box(Modifier.size(34.dp).background(AppColors.HeaderGradient, CircleShape), contentAlignment = Alignment.Center) {
                        Text("${index + 1}", style = MaterialTheme.typography.titleSmall, color = AppColors.TextOnDark)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.step_number, index + 1), style = MaterialTheme.typography.labelMedium, color = AppColors.Primary)
                        Spacer(Modifier.height(2.dp))
                        Text(step, style = MaterialTheme.typography.bodyLarge, color = AppColors.TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailsLoading() {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ShimmerBox(Modifier.fillMaxWidth().height(44.dp), RoundedCornerShape(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ShimmerBox(Modifier.weight(1f).height(72.dp), RoundedCornerShape(18.dp))
            ShimmerBox(Modifier.weight(1f).height(72.dp), RoundedCornerShape(18.dp))
        }
        ShimmerBox(Modifier.fillMaxWidth().height(72.dp), RoundedCornerShape(18.dp))
        ShimmerBox(Modifier.fillMaxWidth().aspectRatio(16f / 9f), RoundedCornerShape(20.dp))
    }
}

/** Full-screen image with pinch-to-zoom and pan; double-tap resets, tap outside closes. */
@Composable
private fun ImagePreviewDialog(url: String, name: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        var scale by remember { mutableFloatStateOf(1f) }
        var offset by remember { mutableStateOf(Offset.Zero) }
        val transformState = rememberTransformableState { zoom, pan, _ ->
            scale = (scale * zoom).coerceIn(1f, 4f)
            offset = if (scale == 1f) Offset.Zero else offset + pan
        }
        Box(Modifier.fillMaxSize().background(AppColors.Black)) {
            NetworkImage(
                url = url,
                contentDescription = name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(onDoubleTap = { scale = 1f; offset = Offset.Zero })
                    }
                    .transformable(transformState)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    },
            )
            Box(Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp)) {
                CircleIconButton(Icons.Rounded.Close, stringResource(R.string.close), onDismiss)
            }
        }
    }
}