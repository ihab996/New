package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.WorkData
import com.example.data.model.WorkItem
import com.example.ui.components.FilterPillRow
import com.example.ui.components.GreekText
import com.example.ui.components.PillOption
import com.example.ui.theme.HellenicTheme
import com.example.viewmodel.LearningUiState

@Composable
fun WorkScreen(
    uiState: LearningUiState,
    onCategoryChange: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val categoryOptions = remember {
        WorkData.categories.map { PillOption(it.id, it.labelArabic, "work_cat_${it.id}") }
    }

    val filteredItems = remember(
        uiState.activeWorkCategory,
        uiState.workSearchQuery,
        uiState.showWorkFavoritesOnly,
        uiState.favoriteWorkIds,
    ) {
        val query = uiState.workSearchQuery.trim().lowercase()
        WorkData.items.filter { item ->
            val matchFav = !uiState.showWorkFavoritesOnly || uiState.favoriteWorkIds.contains(item.id)
            val matchCat = uiState.showWorkFavoritesOnly ||
                uiState.activeWorkCategory == "all" ||
                item.cat == uiState.activeWorkCategory
            val matchQuery = query.isEmpty() ||
                item.arabic.lowercase().contains(query) ||
                item.greek.lowercase().contains(query) ||
                item.translit.lowercase().contains(query) ||
                (item.noteArabic?.lowercase()?.contains(query) == true)
            matchFav && matchCat && matchQuery
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("work_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Text(
                    text = stringResource(R.string.work_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                )
            }
            FilledTonalButton(
                onClick = onToggleFavoritesFilter,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .testTag("work_fav_filter_button"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (uiState.showWorkFavoritesOnly) {
                        HellenicTheme.extended.steel
                    } else {
                        HellenicTheme.extended.steelContainer
                    },
                    contentColor = if (uiState.showWorkFavoritesOnly) {
                        Color.White
                    } else {
                        HellenicTheme.extended.steel
                    },
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(R.string.work_favorites_count, uiState.favoriteWorkIds.size),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Architectural Steel Blueprint Hero Banner
            item {
                BlueprintBannerCard(
                    totalCount = WorkData.items.size,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            // Live Arabic/Greek Search Bar
            item {
                OutlinedTextField(
                    value = uiState.workSearchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("work_search_input"),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.work_search_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = HellenicTheme.extended.steel,
                        )
                    },
                    trailingIcon = if (uiState.workSearchQuery.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.testTag("work_clear_search_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.work_clear_search),
                                )
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = HellenicTheme.extended.steel,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )
            }

            // Category Pills
            item {
                FilterPillRow(
                    options = categoryOptions,
                    selected = if (uiState.showWorkFavoritesOnly) "__fav__" else uiState.activeWorkCategory,
                    onSelect = onCategoryChange,
                    selectedContainerColor = HellenicTheme.extended.steel,
                    selectedLabelColor = Color.White,
                )
            }

            if (filteredItems.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(36.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = if (uiState.showWorkFavoritesOnly) {
                                    Icons.Rounded.BookmarkBorder
                                } else {
                                    Icons.Rounded.Search
                                },
                                contentDescription = null,
                                tint = HellenicTheme.extended.steel.copy(alpha = 0.55f),
                                modifier = Modifier.size(48.dp),
                            )
                            Text(
                                text = stringResource(
                                    if (uiState.showWorkFavoritesOnly && uiState.workSearchQuery.isBlank()) {
                                        R.string.work_empty_fav
                                    } else {
                                        R.string.work_empty_search
                                    },
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    val isFav = uiState.favoriteWorkIds.contains(item.id)
                    WorkItemCard(
                        item = item,
                        isFavorite = isFav,
                        isSpeaking = uiState.speakingText == item.greek,
                        onToggleFavorite = { onToggleFavorite(item.id) },
                        onSpeak = { onSpeak(item.greek) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun BlueprintBannerCard(
    totalCount: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF172D40),
                        Color(0xFF284B68),
                        Color(0xFF0B5E8A),
                    ),
                ),
            ),
    ) {
        // Architectural blueprint grid & subtle rebar cross-section art
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridStep = 28.dp.toPx()
            val lineColor = Color.White.copy(alpha = 0.08f)
            var x = 0f
            while (x < size.width) {
                drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += gridStep
            }
            var y = 0f
            while (y < size.height) {
                drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += gridStep
            }
            // Stylized diagonal steel rebar bars accent on the left edge (RTL far side)
            val barColor = Color(0xFFFFC170).copy(alpha = 0.22f)
            drawLine(
                color = barColor,
                start = Offset(24.dp.toPx(), size.height * 0.2f),
                end = Offset(86.dp.toPx(), size.height * 0.2f),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = barColor,
                start = Offset(24.dp.toPx(), size.height * 0.42f),
                end = Offset(66.dp.toPx(), size.height * 0.42f),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color.White.copy(alpha = 0.14f),
                start = Offset(38.dp.toPx(), 16.dp.toPx()),
                end = Offset(38.dp.toPx(), size.height - 16.dp.toPx()),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Construction,
                            contentDescription = null,
                            tint = Color(0xFFFFC170),
                            modifier = Modifier.size(16.dp),
                        )
                        GreekText(
                            text = "Οπλισμός • Φ12",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Surface(
                    color = Color(0xFFFFC170).copy(alpha = 0.24f),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "$totalCount مصطلح وجملة",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFE5BF),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "لغة الموقع والحدادة المعمارية",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )
                Text(
                    text = stringResource(R.string.work_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun WorkItemCard(
    item: WorkItem,
    isFavorite: Boolean,
    isSpeaking: Boolean,
    onToggleFavorite: () -> Unit,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val catLabel = remember(item.cat) {
        WorkData.categories.firstOrNull { it.id == item.cat }?.labelArabic ?: ""
    }
    val isSafety = item.cat == "safety"
    val accentColor = when {
        isSafety -> HellenicTheme.extended.gold
        item.isSentence -> MaterialTheme.colorScheme.primary
        else -> HellenicTheme.extended.steel
    }
    val badgeBg = when {
        isSafety -> HellenicTheme.extended.goldContainer
        item.isSentence -> MaterialTheme.colorScheme.primaryContainer
        else -> HellenicTheme.extended.steelContainer
    }
    val badgeText = when {
        isSafety -> HellenicTheme.extended.onGoldContainer
        item.isSentence -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> HellenicTheme.extended.onSteelContainer
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = catLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = stringResource(if (item.isSentence) R.string.work_badge_sentence else R.string.work_badge_term),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("work_fav_${item.id}"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = stringResource(
                            if (isFavorite) R.string.cd_remove_work_item else R.string.cd_save_work_item,
                        ),
                        tint = accentColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GreekText(
                    text = item.greek,
                    style = MaterialTheme.typography.titleLarge,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = item.translit,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = item.arabic,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            if (!item.noteArabic.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(badgeBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Text(
                            text = item.noteArabic,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            FilledTonalButton(
                onClick = onSpeak,
                modifier = Modifier.testTag("speak_work_${item.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isSpeaking) accentColor else badgeBg,
                    contentColor = if (isSpeaking) Color.White else accentColor,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = stringResource(R.string.cd_speak),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(R.string.vocab_listen),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
