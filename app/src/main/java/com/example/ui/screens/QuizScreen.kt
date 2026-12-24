package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.QuizMode
import com.example.ui.components.GreekText
import com.example.ui.components.ProgressBarTrack
import com.example.ui.components.SpeakIconButton
import com.example.ui.theme.HellenicTheme
import com.example.viewmodel.LearningUiState
import com.example.viewmodel.QuizSessionState

@Composable
fun QuizScreen(
    uiState: LearningUiState,
    onStartQuiz: (QuizMode) -> Unit,
    onSelectOption: (Int) -> Unit,
    onAdvance: () -> Unit,
    onBackToModes: () -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val quiz = uiState.quiz
    when {
        quiz.mode == null -> QuizModePicker(
            bestScore = uiState.stats.bestQuizScorePercent,
            quizzesTaken = uiState.stats.quizzesTaken,
            onStartQuiz = onStartQuiz,
            modifier = modifier,
        )
        quiz.isFinished -> QuizResultView(
            quiz = quiz,
            onRetry = { onStartQuiz(quiz.mode) },
            onBackToModes = onBackToModes,
            modifier = modifier,
        )
        else -> ActiveQuizQuestionView(
            quiz = quiz,
            speakingText = uiState.speakingText,
            onSelectOption = onSelectOption,
            onAdvance = onAdvance,
            onBackToModes = onBackToModes,
            onSpeak = onSpeak,
            modifier = modifier,
        )
    }
}

@Composable
private fun QuizModePicker(
    bestScore: Int,
    quizzesTaken: Int,
    onStartQuiz: (QuizMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        Image(
            painter = painterResource(id = R.drawable.img_quiz_celebrate),
            contentDescription = stringResource(R.string.cd_quiz_trophy),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(164.dp)
                .clip(CircleShape),
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.quiz_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.quiz_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        // Best Score Summary Pill
        Surface(
            color = HellenicTheme.extended.goldContainer,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = HellenicTheme.extended.gold,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = stringResource(R.string.stat_best_score),
                        style = MaterialTheme.typography.titleMedium,
                        color = HellenicTheme.extended.onGoldContainer,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$bestScore%",
                        style = MaterialTheme.typography.headlineMedium,
                        color = HellenicTheme.extended.gold,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.stat_quizzes_taken, quizzesTaken),
                        style = MaterialTheme.typography.labelSmall,
                        color = HellenicTheme.extended.onGoldContainer.copy(alpha = 0.8f),
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = { onStartQuiz(QuizMode.ALL) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("quiz_start_all_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.quiz_start_all),
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { onStartQuiz(QuizMode.ALPHABET) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("quiz_start_alphabet_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.quiz_start_alphabet),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                OutlinedButton(
                    onClick = { onStartQuiz(QuizMode.GRAMMAR) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("quiz_start_grammar_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.quiz_start_grammar),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            OutlinedButton(
                onClick = { onStartQuiz(QuizMode.WORK) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("quiz_start_work_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    Icons.Rounded.Construction,
                    contentDescription = null,
                    tint = HellenicTheme.extended.steel,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.quiz_start_work),
                    style = MaterialTheme.typography.labelLarge,
                    color = HellenicTheme.extended.steel,
                )
            }
        }
    }
}

@Composable
private fun ActiveQuizQuestionView(
    quiz: QuizSessionState,
    speakingText: String?,
    onSelectOption: (Int) -> Unit,
    onAdvance: () -> Unit,
    onBackToModes: () -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val question = quiz.currentQuestion ?: return
    val isAnswered = quiz.selectedOptionIndex != null
    val selectedIdx = quiz.selectedOptionIndex
    val isCorrectSelection = selectedIdx != null && question.options.getOrNull(selectedIdx)?.isCorrect == true

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header + Progress
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OutlinedButton(
                onClick = onBackToModes,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("quiz_exit_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text(stringResource(R.string.quiz_back_to_modes), style = MaterialTheme.typography.labelMedium)
            }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50),
            ) {
                Text(
                    text = stringResource(R.string.quiz_score_label, quiz.score),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(R.string.quiz_question_counter, quiz.currentIndex + 1, quiz.questions.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ProgressBarTrack(
                progress = (quiz.currentIndex + 1).toFloat() / quiz.questions.size.coerceAtLeast(1),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                heightDp = 8,
            )
        }

        // Question Prompt Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (question.isTargetGreek) {
                        GreekText(
                            text = question.target,
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp, lineHeight = 38.sp),
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    } else {
                        Text(
                            text = question.target,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }

                    if (!question.speakText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.size(10.dp))
                        SpeakIconButton(
                            isSpeaking = speakingText == question.speakText,
                            onClick = { onSpeak(question.speakText) },
                            testTag = "quiz_speak_target",
                        )
                    }
                }
            }
        }

        // Options
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            question.options.forEachIndexed { idx, option ->
                val isSelected = selectedIdx == idx
                val showCorrect = isAnswered && option.isCorrect
                val showWrong = isAnswered && isSelected && !option.isCorrect

                val bgColor by animateColorAsState(
                    targetValue = when {
                        showCorrect -> HellenicTheme.extended.oliveContainer
                        showWrong -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surface
                    },
                    animationSpec = tween(220),
                    label = "optBg",
                )
                val borderColor = when {
                    showCorrect -> HellenicTheme.extended.olive
                    showWrong -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val contentColor = when {
                    showCorrect -> HellenicTheme.extended.onOliveContainer
                    showWrong -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_option_$idx")
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !isAnswered) { onSelectOption(idx) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = bgColor),
                    border = BorderStroke(if (showCorrect || showWrong) 2.dp else 1.dp, borderColor),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        if (option.isGreek) {
                            GreekText(
                                text = option.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = contentColor,
                                fontWeight = FontWeight.Bold,
                            )
                        } else {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = contentColor,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        if (showCorrect) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = HellenicTheme.extended.olive)
                        } else if (showWrong) {
                            Icon(Icons.Rounded.Cancel, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // Instant Explanation Card
        AnimatedVisibility(
            visible = isAnswered,
            enter = fadeIn(tween(220)) + expandVertically(tween(250)),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isCorrectSelection) {
                        HellenicTheme.extended.oliveContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isCorrectSelection) {
                                stringResource(R.string.quiz_correct)
                            } else {
                                stringResource(R.string.quiz_wrong)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isCorrectSelection) {
                                HellenicTheme.extended.olive
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isCorrectSelection) {
                                HellenicTheme.extended.onOliveContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                    }
                }

                Button(
                    onClick = onAdvance,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("quiz_next_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    val isLast = quiz.currentIndex == quiz.questions.lastIndex
                    Text(
                        text = stringResource(if (isLast) R.string.quiz_show_result else R.string.quiz_next),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun QuizResultView(
    quiz: QuizSessionState,
    onRetry: () -> Unit,
    onBackToModes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val percent = quiz.scorePercent
    val encouragement = when {
        percent >= 90 -> "ممتاز! مستواك رائع في اللغة اليونانية."
        percent >= 70 -> "أحسنت! تقدّم جميل، استمر في الممارسة."
        percent >= 50 -> "بداية جيدة! راجع البطاقات وحاول مجدداً."
        else -> "لا بأس، كل محاولة تقرّبك أكثر من الإتقان!"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Image(
            painter = painterResource(id = R.drawable.img_quiz_celebrate),
            contentDescription = stringResource(R.string.cd_quiz_trophy),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape),
        )

        if (quiz.isNewBest) {
            Surface(
                color = HellenicTheme.extended.goldContainer,
                shape = RoundedCornerShape(50),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = HellenicTheme.extended.gold,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.quiz_new_best),
                        style = MaterialTheme.typography.labelLarge,
                        color = HellenicTheme.extended.onGoldContainer,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.quiz_result_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${quiz.score} / ${quiz.questions.size}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = encouragement,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Button(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("quiz_retry_button"),
            shape = RoundedCornerShape(16.dp),
        ) {
            Icon(Icons.Rounded.Replay, contentDescription = null)
            Spacer(modifier = Modifier.size(8.dp))
            Text(stringResource(R.string.quiz_retry), style = MaterialTheme.typography.titleMedium)
        }

        OutlinedButton(
            onClick = onBackToModes,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("quiz_modes_button"),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(stringResource(R.string.quiz_back_to_modes), style = MaterialTheme.typography.titleMedium)
        }
    }
}
