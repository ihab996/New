package com.example.data.model

import androidx.compose.runtime.Immutable

enum class AppTab(val labelResId: Int) {
    HOME(com.example.R.string.nav_home),
    ALPHABET(com.example.R.string.nav_alphabet),
    VOCAB(com.example.R.string.nav_vocab),
    GRAMMAR(com.example.R.string.nav_grammar),
    DIALOGUES(com.example.R.string.nav_dialogues),
    ROMANCE(com.example.R.string.nav_romance),
    WORK(com.example.R.string.nav_work),
    DAILY_REVIEW(com.example.R.string.nav_daily_review),
    QUIZ(com.example.R.string.nav_quiz),
}

enum class LetterType { VOWEL, CONSONANT }

@Immutable
data class GreekLetter(
    val id: String,
    val upper: String,
    val lower: String,
    val nameGreek: String,
    val nameArabic: String,
    val soundArabic: String,
    val tipArabic: String,
    val exampleGreek: String,
    val exampleTranslit: String,
    val exampleArabic: String,
    val type: LetterType,
)

@Immutable
data class VocabCategory(
    val id: String,
    val labelArabic: String,
)

@Immutable
data class VocabItem(
    val id: String,
    val cat: String,
    val greek: String,
    val translit: String,
    val arabic: String,
)

@Immutable
data class GrammarRow(
    val label: String,
    val example: String,
    val translit: String,
    val arabic: String,
)

@Immutable
data class GrammarLesson(
    val id: String,
    val title: String,
    val badge: String,
    val explanation: String,
    val rows: List<GrammarRow>,
)

@Immutable
data class DialogueLine(
    val speaker: String,
    val greek: String,
    val translit: String,
    val arabic: String,
)

@Immutable
data class DialogueLesson(
    val id: String,
    val title: String,
    val subtitle: String,
    val lines: List<DialogueLine>,
)

@Immutable
data class RomanceCategory(
    val id: String,
    val labelArabic: String,
)

@Immutable
data class RomancePhrase(
    val id: String,
    val cat: String,
    val greek: String,
    val translit: String,
    val arabic: String,
)

@Immutable
data class WorkCategory(
    val id: String,
    val labelArabic: String,
)

@Immutable
data class WorkItem(
    val id: String,
    val cat: String,
    val greek: String,
    val translit: String,
    val arabic: String,
    val isSentence: Boolean = false,
    val noteArabic: String? = null,
)

enum class QuizMode { ALL, ALPHABET, GRAMMAR, WORK }

@Immutable
data class QuizOption(
    val label: String,
    val isCorrect: Boolean,
    val isGreek: Boolean = false,
)

@Immutable
data class QuizQuestion(
    val prompt: String,
    val target: String,
    val isTargetGreek: Boolean,
    val speakText: String?,
    val options: List<QuizOption>,
    val explanation: String,
)
