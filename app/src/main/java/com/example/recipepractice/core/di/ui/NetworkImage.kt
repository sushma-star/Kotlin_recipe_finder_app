package com.example.recipepractice.core.di.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.SubcomposeAsyncImage
import com.example.recipepractice.core.di.theme.AppColors

/** Network image with shimmer while loading and an icon on failure (replaces CachedNetworkImage). */
@Composable
fun NetworkImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    SubcomposeAsyncImage(
        model = url,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
        loading = { ShimmerBox(Modifier.fillMaxSize()) },
        error = {
            Box(Modifier.fillMaxSize().background(AppColors.SurfaceVariant), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.BrokenImage, contentDescription = null, tint = AppColors.TextSecondary)
            }
        },
    )
}