package com.example.recipepractice.core.di.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.recipepractice.R
import com.example.recipepractice.core.di.theme.AppColors

val DropdownHeight = 52.dp

/**
 * App-wide dropdown: fixed height field that opens a searchable, scrollable bottom sheet.
 * Every filter in the app uses this so all dropdowns look and behave the same.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchableDropdown(
    label: String,
    options: List<String>,
    selected: String?,
    onSelected: (String?) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val hasValue = selected != null
    val borderColor by animateColorAsState(if (hasValue) AppColors.Primary else AppColors.Divider, label = "ddBorder")

    Surface(
        modifier = modifier
            .height(DropdownHeight)
            .pressScale(interaction, 0.97f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(interactionSource = interaction, indication = null) { open = true },
        shape = RoundedCornerShape(14.dp),
        color = if (hasValue) AppColors.PrimarySoft else AppColors.Surface,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 2.dp,
    ) {
        Row(Modifier.padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = AppColors.TextSecondary)
                AnimatedContent(
                    targetState = selected ?: stringResource(R.string.filter_any),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "ddValue",
                ) { value ->
                    Text(
                        value,
                        style = MaterialTheme.typography.titleSmall,
                        color = AppColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Box(
                Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = hasValue) { onSelected(null) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (hasValue) Icons.Rounded.Close else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (hasValue) stringResource(R.string.clear) else null,
                    tint = if (hasValue) AppColors.Primary else AppColors.TextSecondary,
                )
            }
        }
    }

    if (open) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var query by remember { mutableStateOf("") }
        val filtered = remember(query, options) {
            if (query.isBlank()) options else options.filter { it.contains(query.trim(), ignoreCase = true) }
        }
        ModalBottomSheet(
            onDismissRequest = { open = false },
            sheetState = sheetState,
            containerColor = AppColors.Surface,
        ) {
            Column(Modifier.padding(horizontal = 16.dp).navigationBarsPadding()) {
                Text(label, style = MaterialTheme.typography.titleLarge, color = AppColors.TextPrimary)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.dropdown_search_hint, label.lowercase())) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Primary,
                        cursorColor = AppColors.Primary,
                    ),
                )
                Spacer(Modifier.height(8.dp))
                if (filtered.isEmpty()) {
                    Text(
                        stringResource(R.string.dropdown_no_match),
                        modifier = Modifier.padding(vertical = 24.dp).fillMaxWidth(),
                        color = AppColors.TextSecondary,
                    )
                }
                LazyColumn(
                    modifier = Modifier.heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    itemsIndexed(filtered, key = { _, item -> item }) { index, option ->
                        val isSelected = option == selected
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredEnter(index)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelected(option)
                                    open = false
                                },
                            color = if (isSelected) AppColors.PrimarySoft else AppColors.Background,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    option,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isSelected) AppColors.PrimaryDark else AppColors.TextPrimary,
                                )
                                if (isSelected) Icon(Icons.Rounded.Check, contentDescription = null, tint = AppColors.Primary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}