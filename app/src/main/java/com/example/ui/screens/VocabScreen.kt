package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.VocabData
import com.example.data.model.VocabItem
import com.example.ui.components.FilterPillRow
import com.example.ui.components.GreekText
import com.example.ui.components.PillOption
import com.example.ui.components.ProgressBarTrack
import com.example.ui.components.SpeakIconButton
import com.example.ui.theme.HellenicTheme
import com.example.viewmodel.LearningUiState
import com.example.viewmodel.VocabLearnedFilter

@Composable
fun VocabScreen(
    uiState: LearningUiState,
    onCategoryChange: (String) -> Unit,
    onLearnedFilterChange: (VocabLearnedFilter) -> Unit,
    onToggleLearned: (String) -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val flippedStates = remember { mutableStateMapOf<String, Boolean>() }

    val categoryOptions = remember {
        VocabData.categories.map { PillOption(it.id, it.labelArabic, "vocab_cat_${it.id}") }
    }
    val statusOptions = listOf(
        PillOption(VocabLearnedFilter.ALL, stringResource(R.string.vocab_filter_all), "vocab_status_all"),
        PillOption(VocabLearnedFilter.UNLEARNED, stringResource(R.string.vocab_filter_unlearned), "vocab_status_unlearned"),
        PillOption(VocabLearnedFilter.LEARNED, stringResource(R.string.vocab_filter_learned), "vocab_status_learned"),
    )

    val filteredItems = remember(uiState.activeVocabCategory, uiState.vocabLearnedFilter, uiState.learnedVocabIds) {
        VocabData.items.filter { item ->
            val matchCat = uiState.activeVocabCategory == "all" || item.cat == uiState.activeVocabCategory
            val isLearned = uiState.learnedVocabIds.contains(item.id)
            val matchStatus = when (uiState.vocabLearnedFilter) {
                VocabLearnedFilter.ALL -> true
                VocabLearnedFilter.LEARNED -> isLearned
                VocabLearnedFilter.UNLEARNED -> !isLearned
            }
            matchCat && matchStatus
        }
    }

    val totalInCat = remember(uiState.activeVocabCategory) {
        VocabData.items.count { uiState.activeVocabCategory == "all" || it.cat == uiState.activeVocabCategory }
    }
    val learnedInCat = remember(uiState.activeVocabCategory, uiState.learnedVocabIds) {
        VocabData.items.count {
            (uiState.activeVocabCategory == "all" || it.cat == uiState.activeVocabCategory) &&
                uiState.learnedVocabIds.contains(it.id)
        }
    }
    val catProgress = if (totalInCat > 0) learnedInCat.toFloat() / totalInCat else 0f

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.vocab_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Surface(
                    color = HellenicTheme.extended.oliveContainer,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "$learnedInCat / $totalInCat",
                        style = MaterialTheme.typography.labelLarge,
                        color = HellenicTheme.extended.onOliveContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }
            ProgressBarTrack(
                progress = catProgress,
                color = HellenicTheme.extended.olive,
                trackColor = HellenicTheme.extended.oliveContainer,
                heightDp = 7,
            )
        }

        FilterPillRow(
            options = categoryOptions,
            selected = uiState.activeVocabCategory,
            onSelect = onCategoryChange,
        )

        Spacer(modifier = Modifier.height(6.dp))

        FilterPillRow(
            options = statusOptions,
            selected = uiState.vocabLearnedFilter,
            onSelect = onLearnedFilterChange,
            selectedContainerColor = HellenicTheme.extended.olive,
            selectedLabelColor = MaterialTheme.colorScheme.onTertiary,
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Style,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        modifier = Modifier.size(52.dp),
                    )
                    Text(
                        text = if (uiState.vocabLearnedFilter == VocabLearnedFilter.LEARNED) {
                            stringResource(R.string.vocab_empty_learned)
                        } else {
                            stringResource(R.string.vocab_empty_unlearned)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    val isFlipped = flippedStates[item.id] == true
                    val isLearned = uiState.learnedVocabIds.contains(item.id)
                    VocabFlashcard(
                        item = item,
                        isFlipped = isFlipped,
                        isLearned = isLearned,
                        isSpeaking = uiState.speakingText == item.greek,
                        onFlip = { flippedStates[item.id] = !isFlipped },
                        onToggleLearned = { onToggleLearned(item.id) },
                        onSpeak = { onSpeak(item.greek) },
                    )
                }
            }
        }
    }
}

@Composable
private fun VocabFlashcard(
    item: VocabItem,
    isFlipped: Boolean,
    isLearned: Boolean,
    isSpeaking: Boolean,
    onFlip: () -> Unit,
    onToggleLearned: () -> Unit,
    onSpeak: () -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "flashcardFlip",
    )
    val catLabel = remember(item.cat) {
        VocabData.categories.firstOrNull { it.id == item.cat }?.labelArabic ?: ""
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vocab_card_${item.id}")
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onFlip),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (rotation > 90f) {
                HellenicTheme.extended.oliveContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    if (rotation > 90f) rotationY = 180f
                }
                .padding(16.dp),
        ) {
            if (rotation <= 90f) {
                // Front side: Greek word + transliteration + audio
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = catLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                        SpeakIconButton(
                            isSpeaking = isSpeaking,
                            onClick = onSpeak,
                            testTag = "speak_vocab_${item.id}",
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .padding(vertical = 18.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        GreekText(
                            text = item.greek,
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp, lineHeight = 34.sp),
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = item.translit,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flip,
                                contentDescription = stringResource(R.string.cd_flip_card),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(R.string.vocab_tap_to_flip),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        LearnedToggleButton(
                            isLearned = isLearned,
                            onClick = onToggleLearned,
                            testTag = "toggle_learned_${item.id}",
                        )
                    }
                }
            } else {
                // Back side: Arabic meaning
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GreekText(
                            text = item.greek,
                            style = MaterialTheme.typography.titleLarge,
                            color = HellenicTheme.extended.olive,
                            fontWeight = FontWeight.Bold,
                        )
                        SpeakIconButton(
                            isSpeaking = isSpeaking,
                            onClick = onSpeak,
                            containerColor = HellenicTheme.extended.oliveContainer,
                            contentColor = HellenicTheme.extended.olive,
                            activeContainerColor = HellenicTheme.extended.olive,
                            testTag = "speak_vocab_back_${item.id}",
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = item.arabic,
                            style = MaterialTheme.typography.headlineLarge,
                            color = HellenicTheme.extended.onOliveContainer,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = item.translit,
                            style = MaterialTheme.typography.bodyMedium,
                            color = HellenicTheme.extended.onOliveContainer.copy(alpha = 0.78f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        LearnedToggleButton(
                            isLearned = isLearned,
                            onClick = onToggleLearned,
                            testTag = "toggle_learned_back_${item.id}",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LearnedToggleButton(
    isLearned: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = if (isLearned) {
                HellenicTheme.extended.olive
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            contentColor = if (isLearned) {
                MaterialTheme.colorScheme.onTertiary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        ),
    ) {
        Icon(
            imageVector = if (isLearned) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = stringResource(R.string.cd_learned_toggle),
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = if (isLearned) stringResource(R.string.vocab_learned) else stringResource(R.string.vocab_mark_learned),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
