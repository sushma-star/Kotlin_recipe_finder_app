package com.example.recipepractice.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.recipepractice.R
import com.example.recipepractice.core.di.theme.AppColors
import com.example.recipepractice.data.model.RecipeModel
import com.example.recipepractice.feature.details.DetailsScreen
import com.example.recipepractice.feature.favorites.FavoritesScreen
import com.example.recipepractice.feature.home.HomeScreen

private const val NAV_ANIM_MS = 350

private data class BottomTab(val route: Any, val labelRes: Int, val icon: ImageVector, val selectedIcon: ImageVector)

private val bottomTabs = listOf(
    BottomTab(RecipesRoute, R.string.nav_recipes, Icons.Rounded.RestaurantMenu, Icons.Rounded.RestaurantMenu),
    BottomTab(FavoritesRoute, R.string.nav_favorites, Icons.Rounded.FavoriteBorder, Icons.Rounded.Favorite),
)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val onRecipesTab = destination?.hasRoute<RecipesRoute>() == true
    val onFavoritesTab = destination?.hasRoute<FavoritesRoute>() == true
    val showBottomBar = onRecipesTab || onFavoritesTab

    val openDetails: (RecipeModel) -> Unit = { recipe ->
        navController.navigate(DetailsRoute(id = recipe.id, name = recipe.name, image = recipe.image))
    }
    // Space reserved so list content can scroll above the floating bottom bar.
    val bottomBarSpace = PaddingValues(bottom = 96.dp)

    Box(Modifier.fillMaxSize().background(AppColors.Background)) {
        NavHost(
            navController = navController,
            startDestination = RecipesRoute,
            enterTransition = { fadeIn(tween(NAV_ANIM_MS)) },
            exitTransition = { fadeOut(tween(NAV_ANIM_MS)) },
        ) {
            composable<RecipesRoute> {
                HomeScreen(onRecipeClick = openDetails, contentPadding = bottomBarSpace)
            }
            composable<FavoritesRoute> {
                FavoritesScreen(onRecipeClick = openDetails, contentPadding = bottomBarSpace)
            }
            composable<DetailsRoute>(
                enterTransition = { slideInHorizontally(tween(NAV_ANIM_MS)) { it } + fadeIn(tween(NAV_ANIM_MS)) },
                exitTransition = { fadeOut(tween(NAV_ANIM_MS)) },
                popEnterTransition = { fadeIn(tween(NAV_ANIM_MS)) },
                popExitTransition = { slideOutHorizontally(tween(NAV_ANIM_MS)) { it } + fadeOut(tween(NAV_ANIM_MS)) },
            ) {
                DetailsScreen(onBack = { navController.popBackStack() })
            }
        }

        AnimatedVisibility(
            visible = showBottomBar,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            FloatingBottomBar(
                selectedIndex = if (onFavoritesTab) 1 else 0,
                onSelect = { tab ->
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        }
    }
}

/** Rounded floating bottom bar; the selected tab expands into a pill with its label. */
@Composable
private fun FloatingBottomBar(selectedIndex: Int, onSelect: (BottomTab) -> Unit) {
    Surface(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = AppColors.Surface,
        shadowElevation = 12.dp,
    ) {
        Row(
            Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            bottomTabs.forEachIndexed { index, tab ->
                BottomBarItem(tab = tab, selected = index == selectedIndex, onClick = { onSelect(tab) })
            }
        }
    }
}

@Composable
private fun BottomBarItem(tab: BottomTab, selected: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val bg by animateColorAsState(if (selected) AppColors.PrimarySoft else AppColors.Surface, label = "tabBg")
    val tint by animateColorAsState(if (selected) AppColors.Primary else AppColors.TextSecondary, label = "tabTint")
    val iconScale by animateFloatAsState(
        if (selected) 1.15f else 1f,
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
        label = "tabScale",
    )
    Row(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (selected) tab.selectedIcon else tab.icon,
            contentDescription = stringResource(tab.labelRes),
            tint = tint,
            modifier = Modifier.graphicsLayer { scaleX = iconScale; scaleY = iconScale },
        )
        AnimatedVisibility(
            visible = selected,
            enter = expandHorizontally() + fadeIn() + scaleIn(),
            exit = shrinkHorizontally() + fadeOut() + scaleOut(),
        ) {
            Row {
                Spacer(Modifier.width(8.dp))
                Text(stringResource(tab.labelRes), style = MaterialTheme.typography.titleSmall, color = tint)
            }
        }
    }
}