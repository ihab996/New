package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AssetsLoader
import com.example.data.model.RomanceAndQuizData
import com.example.data.model.RomancePhrase
import com.example.ui.components.FilterPillRow
import com.example.ui.components.GreekText
import com.example.ui.components.PillOption
import com.example.ui.theme.HellenicTheme
import com.example.viewmodel.LearningUiState

@Composable
fun RomanceScreen(
    uiState: LearningUiState,
    onCategoryChange: (String) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val categoryOptions = remember {
        RomanceAndQuizData.romanceCategories.map { PillOption(it.id, it.labelArabic, "romance_cat_${it.id}") }
    }

    val context = LocalContext.current
    val allPhrases = remember(context) {
        val loadedIntimacy = try {
            AssetsLoader.loadIntimacyPhrases(context)
        } catch (_: Exception) {
            emptyList()
        }
        val existingIds = RomanceAndQuizData.romancePhrases.map { it.id }.toSet()
        RomanceAndQuizData.romancePhrases + loadedIntimacy.filterNot { it.id in existingIds }
    }

    val filteredPhrases = remember(
        allPhrases,
        uiState.activeRomanceCategory,
        uiState.showRomanceFavoritesOnly,
        uiState.favoriteRomanceIds,
    ) {
        if (uiState.showRomanceFavoritesOnly) {
            allPhrases.filter { uiState.favoriteRomanceIds.contains(it.id) }
        } else if (uiState.activeRomanceCategory == "all") {
            allPhrases
        } else {
            allPhrases.filter { it.cat == uiState.activeRomanceCategory }
        }
    }

    val intimacyCount = remember(allPhrases) {
        allPhrases.count { it.cat == "intimacy" }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "intimacy: $intimacyCount | all: ${allPhrases.size} | active: ${uiState.activeRomanceCategory}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
        )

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
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("romance_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Text(
                    text = stringResource(R.string.romance_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            FilledTonalButton(
                onClick = onToggleFavoritesFilter,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .testTag("romance_fav_filter_button"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (uiState.showRomanceFavoritesOnly) {
                        HellenicTheme.extended.rose
                    } else {
                        HellenicTheme.extended.roseContainer
                    },
                    contentColor = if (uiState.showRomanceFavoritesOnly) {
                        Color.White
                    } else {
                        HellenicTheme.extended.rose
                    },
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(R.string.romance_favorites_count, uiState.favoriteRomanceIds.size),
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
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .height(142.dp)
                        .clip(RoundedCornerShape(24.dp)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_romance_sunset),
                        contentDescription = stringResource(R.string.cd_romance_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xD8521322),
                                        Color(0x998C2B41),
                                        Color(0x330B5E8A),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        GreekText(
                            text = "Σ' αγαπώ",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.romance_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.94f),
                            maxLines = 2,
                        )
                    }
                }
            }

            item {
                FilterPillRow(
                    options = categoryOptions,
                    selected = if (uiState.showRomanceFavoritesOnly) "__fav__" else uiState.activeRomanceCategory,
                    onSelect = onCategoryChange,
                    selectedContainerColor = HellenicTheme.extended.rose,
                    selectedLabelColor = Color.White,
                )
            }

            if (filteredPhrases.isEmpty()) {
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
                                imageVector = Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = HellenicTheme.extended.rose.copy(alpha = 0.55f),
                                modifier = Modifier.size(48.dp),
                            )
                            Text(
                                text = stringResource(R.string.romance_empty_fav),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(filteredPhrases, key = { it.id }) { phrase ->
                    val isFav = uiState.favoriteRomanceIds.contains(phrase.id)
                    RomancePhraseCard(
                        phrase = phrase,
                        isFavorite = isFav,
                        isSpeaking = uiState.speakingText == phrase.greek,
                        onToggleFavorite = { onToggleFavorite(phrase.id) },
                        onSpeak = { onSpeak(phrase.greek) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RomancePhraseCard(
    phrase: RomancePhrase,
    isFavorite: Boolean,
    isSpeaking: Boolean,
    onToggleFavorite: () -> Unit,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val catLabel = remember(phrase.cat) {
        RomanceAndQuizData.romanceCategories.firstOrNull { it.id == phrase.cat }?.labelArabic ?: ""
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
                Surface(
                    color = HellenicTheme.extended.roseContainer,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = catLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = HellenicTheme.extended.onRoseContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("romance_fav_${phrase.id}"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = stringResource(
                            if (isFavorite) R.string.cd_unfavorite else R.string.cd_favorite,
                        ),
                        tint = HellenicTheme.extended.rose,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GreekText(
                    text = phrase.greek,
                    style = MaterialTheme.typography.headlineMedium,
                    color = HellenicTheme.extended.rose,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = phrase.translit,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = phrase.arabic,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            FilledTonalButton(
                onClick = onSpeak,
                modifier = Modifier.testTag("speak_romance_${phrase.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isSpeaking) {
                        HellenicTheme.extended.rose
                    } else {
                        HellenicTheme.extended.roseContainer
                    },
                    contentColor = if (isSpeaking) {
                        Color.White
                    } else {
                        HellenicTheme.extended.rose
                    },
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
