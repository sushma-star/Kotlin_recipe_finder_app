package com.example.recipepractice.core.di.ui


import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com. example.recipepractice.R
import com.example.recipepractice.core.di.theme.AppColors

/** Heart toggle with a bouncy swap animation. */
@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    background: Color = AppColors.ScrimMedium,
    idleTint: Color = AppColors.TextOnDark,
) {
    val interaction = remember { MutableInteractionSource() }
    val tint by animateColorAsState(if (isFavorite) AppColors.Favorite else idleTint, label = "favTint")
    Box(
        modifier = modifier
            .size(size)
            .pressScale(interaction, 0.85f)
            .clip(CircleShape)
            .background(background)
            .clickable(interactionSource = interaction, indication = null, onClick = onToggle),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = isFavorite,
            transitionSpec = {
                scaleIn(spring(Spring.DampingRatioHighBouncy, Spring.StiffnessMediumLow)) togetherWith scaleOut()
            },
            label = "favIcon",
        ) { fav ->
            Icon(
                imageVector = if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = stringResource(if (fav) R.string.remove_favorite else R.string.add_favorite),
                tint = tint,
                modifier = Modifier.size(size * 0.55f),
            )
        }
    }
}