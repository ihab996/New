package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.model.GrammarAndDialogueData
import com.example.data.model.RomanceAndQuizData
import com.example.data.model.VocabData
import com.example.data.model.WorkData

private data class ReviewCard(
    val id: String,
    val section: String,
    val greek: String,
    val translit: String,
    val arabic: String,
)

@Composable
fun DailyReviewScreen(
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dailyCards = remember {
        val seed = java.time.LocalDate.now().toEpochDay()

        val work = WorkData.items
            .filter { it.isSentence }
            .shuffled(java.util.Random(seed))
            .take(12)
            .map {
                ReviewCard(
                    it.id,
                    "الإنشاءات والهندسة",
                    it.greek,
                    it.translit,
                    it.arabic
                )
            }

        val vocab = VocabData.items
            .shuffled(java.util.Random(seed + 11L))
            .take(6)
            .map {
                ReviewCard(
                    it.id,
                    "مفردات يومية",
                    it.greek,
                    it.translit,
                    it.arabic
                )
            }

        val romance = RomanceAndQuizData.romancePhrases
            .shuffled(java.util.Random(seed + 23L))
            .take(6)
            .map {
                ReviewCard(
                    it.id,
                    "الرومانسية والحياة الزوجية",
                    it.greek,
                    it.translit,
                    it.arabic
                )
            }

        val dialogue = GrammarAndDialogueData.dialogues
            .flatMap { lesson ->
                lesson.lines.mapIndexed { index, line ->
                    ReviewCard(
                        "${lesson.id}_$index",
                        "حوارات مسموعة: ${lesson.title}",
                        line.greek,
                        line.translit,
                        line.arabic
                    )
                }
            }
            .shuffled(java.util.Random(seed + 37L))
            .take(6)

        (work + vocab + romance + dialogue)
            .shuffled(java.util.Random(seed + 51L))
    }

    val context = LocalContext.current
    val dayKey = java.time.LocalDate.now().toString()

    val prefs = remember(context) {
        context.getSharedPreferences(
            "daily_review_progress",
            android.content.Context.MODE_PRIVATE
        )
    }

    var reviewedIds by remember(dayKey) {
        mutableStateOf(
            prefs.getStringSet("reviewed_$dayKey", emptySet())
                ?.toSet() ?: emptySet()
        )
    }

    var difficultIds by remember(dayKey) {
        mutableStateOf(
            prefs.getStringSet("difficult_$dayKey", emptySet())
                ?.toSet() ?: emptySet()
        )
    }

    var revealedIds by remember {
        mutableStateOf(setOf<String>())
    }

    var showPendingOnly by rememberSaveable {
        mutableStateOf(false)
    }

    var showDifficultOnly by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(reviewedIds, difficultIds, dayKey) {
        prefs.edit()
            .putStringSet("reviewed_$dayKey", reviewedIds.toSet())
            .putStringSet("difficult_$dayKey", difficultIds.toSet())
            .apply()
    }

    val progress = if (dailyCards.isEmpty()) {
        0f
    } else {
        reviewedIds.size.toFloat() / dailyCards.size
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "المراجعة اليومية",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "مراجعة متنوعة وثابتة لهذا اليوم: مفردات، حوارات، رومانسية، وجمل من موقع البناء."
        )

        Spacer(Modifier.height(12.dp))

        ElevatedCard {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "إنجاز اليوم",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text("${reviewedIds.size} / ${dailyCards.size}")
                }

                Spacer(Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth()
                )

                if (reviewedIds.size == dailyCards.size) {
                    Spacer(Modifier.height(6.dp))

                    Text(
                        "أحسنت! أكملت مراجعة اليوم. عد غداً لمجموعة جديدة.",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !showPendingOnly && !showDifficultOnly,
                onClick = {
                    showPendingOnly = false
                    showDifficultOnly = false
                },
                label = { Text("كل البطاقات") }
            )

            FilterChip(
                selected = showPendingOnly,
                onClick = {
                    showPendingOnly = !showPendingOnly
                    showDifficultOnly = false
                },
                label = { Text("غير المراجعة فقط") }
            )

            FilterChip(
                selected = showDifficultOnly,
                onClick = {
                    showDifficultOnly = !showDifficultOnly
                    showPendingOnly = false
                },
                label = { Text("الصعبة") }
            )

            TextButton(
                onClick = {
                    reviewedIds = emptySet()
                    difficultIds = emptySet()
                    revealedIds = emptySet()
                }
            ) {
                Text("إعادة اليوم")
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                dailyCards.filter {
                    (!showPendingOnly || it.id !in reviewedIds) &&
                    (!showDifficultOnly || it.id in difficultIds)
                },
                key = { it.id }
            ) { card ->

                ElevatedCard {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            card.section,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            card.greek,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            card.translit,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (card.id in revealedIds) {
                            Text(
                                card.arabic,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        } else {
                            Text(
                                "حاول تذكر المعنى قبل إظهاره.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(
                                onClick = {
                                    revealedIds =
                                        if (card.id in revealedIds) {
                                            revealedIds - card.id
                                        } else {
                                            revealedIds + card.id
                                        }
                                }
                            ) {
                                Text(
                                    if (card.id in revealedIds)
                                        "إخفاء الترجمة"
                                    else
                                        "إظهار الترجمة"
                                )
                            }

                            Row(
                                verticalAlignment =
                                    androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        difficultIds =
                                            if (card.id in difficultIds) {
                                                difficultIds - card.id
                                            } else {
                                                difficultIds + card.id
                                            }
                                    }
                                ) {
                                    Text(
                                        if (card.id in difficultIds)
                                            "★ صعبة"
                                        else
                                            "☆ صعبة"
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        onSpeak(card.greek)
                                    }
                                ) {
                                    Icon(
                                        Icons.Rounded.VolumeUp,
                                        contentDescription = "استمع"
                                    )
                                }

                                Checkbox(
                                    checked = card.id in reviewedIds,
                                    onCheckedChange = { checked ->
                                        reviewedIds =
                                            if (checked) {
                                                reviewedIds + card.id
                                            } else {
                                                reviewedIds - card.id
                                            }
                                    }
                                )

                                Text("تمت")
                            }
                        }
                    }
                }
            }
        }
    }
}
