package com.example.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AlphabetData
import com.example.data.model.GreekLetter
import com.example.data.model.LetterType
import com.example.ui.components.FilterPillRow
import com.example.ui.components.GreekText
import com.example.ui.components.PillOption
import com.example.ui.components.SpeakIconButton
import com.example.ui.theme.HellenicTheme
import com.example.viewmodel.LearningUiState

@Composable
fun AlphabetScreen(
    uiState: LearningUiState,
    onFilterChange: (LetterType?) -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredLetters = remember(uiState.alphabetFilter) {
        if (uiState.alphabetFilter == null) AlphabetData.letters
        else AlphabetData.letters.filter { it.type == uiState.alphabetFilter }
    }

    val filterOptions = listOf<PillOption<LetterType?>>(
        PillOption(null, stringResource(R.string.alphabet_filter_all), "alphabet_filter_all"),
        PillOption(LetterType.VOWEL, "${stringResource(R.string.alphabet_filter_vowels)} (7)", "alphabet_filter_vowels"),
        PillOption(LetterType.CONSONANT, "${stringResource(R.string.alphabet_filter_consonants)} (17)", "alphabet_filter_consonants"),
    )

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.alphabet_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.alphabet_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        FilterPillRow(
            options = filterOptions,
            selected = uiState.alphabetFilter,
            onSelect = onFilterChange,
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 168.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(filteredLetters, key = { it.id }) { letter ->
                LetterCard(
                    letter = letter,
                    isSpeaking = uiState.speakingText == letter.exampleGreek,
                    onSpeak = { onSpeak(letter.exampleGreek) },
                )
            }
        }
    }
}

@Composable
private fun LetterCard(
    letter: GreekLetter,
    isSpeaking: Boolean,
    onSpeak: () -> Unit,
) {
    val isVowel = letter.type == LetterType.VOWEL
    val typeBg = if (isVowel) HellenicTheme.extended.roseContainer else MaterialTheme.colorScheme.primaryContainer
    val typeFg = if (isVowel) HellenicTheme.extended.rose else MaterialTheme.colorScheme.primary

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    color = typeBg,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = if (isVowel) "علة" else "ساكن",
                        style = MaterialTheme.typography.labelSmall,
                        color = typeFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
                SpeakIconButton(
                    isSpeaking = isSpeaking,
                    onClick = onSpeak,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    testTag = "speak_letter_${letter.id}",
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                GreekText(
                    text = "${letter.upper}  ${letter.lower}",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp, lineHeight = 40.sp),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = letter.nameArabic,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                GreekText(
                    text = letter.nameGreek,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = "النطق: ${letter.soundArabic}",
                style = MaterialTheme.typography.labelLarge,
                color = typeFg,
                fontWeight = FontWeight.SemiBold,
            )

            Text(
                text = letter.tipArabic,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GreekText(
                        text = letter.exampleGreek,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = letter.exampleArabic,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Text(
                    text = letter.exampleTranslit,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
