package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GreekTtsManager
import com.example.audio.TtsPlaybackEvent
import com.example.data.local.AppDatabase
import com.example.data.local.UserStatsEntity
import com.example.data.model.AppTab
import com.example.data.model.GrammarAndDialogueData
import com.example.data.model.LetterType
import com.example.data.model.QuizMode
import com.example.data.model.QuizQuestion
import com.example.data.model.RomanceAndQuizData
import com.example.data.repository.LearningRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class VocabLearnedFilter { ALL, UNLEARNED, LEARNED }

data class QuizSessionState(
    val mode: QuizMode? = null,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val score: Int = 0,
    val isFinished: Boolean = false,
    val isNewBest: Boolean = false,
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentIndex)
    val scorePercent: Int
        get() = if (questions.isEmpty()) 0 else ((score * 100f) / questions.size).toInt()
}

data class LearningUiState(
    val currentTab: AppTab = AppTab.HOME,
    val learnedVocabIds: Set<String> = emptySet(),
    val completedDialogueIds: Set<String> = emptySet(),
    val favoriteRomanceIds: Set<String> = emptySet(),
    val favoriteWorkIds: Set<String> = emptySet(),
    val stats: UserStatsEntity = UserStatsEntity(),
    val alphabetFilter: LetterType? = null,
    val activeVocabCategory: String = "all",
    val vocabLearnedFilter: VocabLearnedFilter = VocabLearnedFilter.ALL,
    val activeDialogueId: String = "d1",
    val activeRomanceCategory: String = "all",
    val showRomanceFavoritesOnly: Boolean = false,
    val activeWorkCategory: String = "all",
    val workSearchQuery: String = "",
    val showWorkFavoritesOnly: Boolean = false,
    val isPlayingDialogue: Boolean = false,
    val activeDialogueLineIndex: Int? = null,
    val speakingText: String? = null,
    val quiz: QuizSessionState = QuizSessionState(),
)

sealed interface UiToastEvent {
    data class MessageRes(val resId: Int) : UiToastEvent
}

private data class FilterState(
    val currentTab: AppTab = AppTab.HOME,
    val alphabetFilter: LetterType? = null,
    val activeVocabCategory: String = "all",
    val vocabLearnedFilter: VocabLearnedFilter = VocabLearnedFilter.ALL,
    val activeDialogueId: String = "d1",
    val activeRomanceCategory: String = "all",
    val showRomanceFavoritesOnly: Boolean = false,
    val activeWorkCategory: String = "all",
    val workSearchQuery: String = "",
    val showWorkFavoritesOnly: Boolean = false,
)

class HellenicViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LearningRepository(AppDatabase.getInstance(application).progressDao())

    private val _toastEvents = MutableSharedFlow<UiToastEvent>(extraBufferCapacity = 4)
    val toastEvents: SharedFlow<UiToastEvent> = _toastEvents.asSharedFlow()

    private val ttsManager = GreekTtsManager(application) { event ->
        when (event) {
            TtsPlaybackEvent.Unavailable ->
                _toastEvents.tryEmit(UiToastEvent.MessageRes(com.example.R.string.tts_unavailable))
            TtsPlaybackEvent.FallbackVoiceUsed ->
                _toastEvents.tryEmit(UiToastEvent.MessageRes(com.example.R.string.tts_fallback_notice))
        }
    }

    private val filters = MutableStateFlow(FilterState())
    private val quizState = MutableStateFlow(QuizSessionState())

    private val persistenceState = combine(
        repository.learnedVocabIds,
        repository.completedDialogueIds,
        repository.favoriteRomanceIds,
        repository.favoriteWorkIds,
        repository.stats,
    ) { learned, dialogues, romanceFavs, workFavs, stats ->
        Tuple5(learned, dialogues, romanceFavs, workFavs, stats)
    }

    private val playbackState = combine(
        ttsManager.isPlayingDialogue,
        ttsManager.activeDialogueLineIndex,
        ttsManager.speakingTokenText,
    ) { playing, lineIdx, speaking ->
        Triple(playing, lineIdx, speaking)
    }

    val uiState: StateFlow<LearningUiState> = combine(
        persistenceState,
        filters,
        playbackState,
        quizState,
    ) { persisted, f, playback, quiz ->
        LearningUiState(
            currentTab = f.currentTab,
            learnedVocabIds = persisted.a,
            completedDialogueIds = persisted.b,
            favoriteRomanceIds = persisted.c,
            favoriteWorkIds = persisted.d,
            stats = persisted.e,
            alphabetFilter = f.alphabetFilter,
            activeVocabCategory = f.activeVocabCategory,
            vocabLearnedFilter = f.vocabLearnedFilter,
            activeDialogueId = f.activeDialogueId,
            activeRomanceCategory = f.activeRomanceCategory,
            showRomanceFavoritesOnly = f.showRomanceFavoritesOnly,
            activeWorkCategory = f.activeWorkCategory,
            workSearchQuery = f.workSearchQuery,
            showWorkFavoritesOnly = f.showWorkFavoritesOnly,
            isPlayingDialogue = playback.first,
            activeDialogueLineIndex = playback.second,
            speakingText = playback.third,
            quiz = quiz,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LearningUiState(),
    )

    init {
        viewModelScope.launch {
            repository.recordDailyVisit()
        }
    }

    fun selectTab(tab: AppTab) {
        if (tab != AppTab.DIALOGUES) {
            ttsManager.stop()
        }
        filters.value = filters.value.copy(currentTab = tab)
    }

    fun setAlphabetFilter(type: LetterType?) {
        filters.value = filters.value.copy(alphabetFilter = type)
    }

    fun selectVocabCategory(catId: String) {
        filters.value = filters.value.copy(activeVocabCategory = catId)
    }

    fun setVocabLearnedFilter(filter: VocabLearnedFilter) {
        filters.value = filters.value.copy(vocabLearnedFilter = filter)
    }

    fun toggleVocabLearned(id: String) {
        viewModelScope.launch {
            repository.toggleVocabLearned(id)
        }
    }

    fun selectDialogue(id: String) {
        ttsManager.stop()
        filters.value = filters.value.copy(activeDialogueId = id)
    }

    fun toggleDialogueCompleted(id: String) {
        viewModelScope.launch {
            val completed = repository.toggleDialogueCompleted(id)
            if (completed) {
                _toastEvents.tryEmit(UiToastEvent.MessageRes(com.example.R.string.dialogue_toast_complete))
            }
        }
    }

    fun togglePlayActiveDialogue() {
        if (ttsManager.isPlayingDialogue.value) {
            ttsManager.stop()
            return
        }
        val activeId = filters.value.activeDialogueId
        val dialogue = GrammarAndDialogueData.dialogues.firstOrNull { it.id == activeId } ?: return
        ttsManager.playDialogue(dialogue.lines.map { it.greek })
    }

    fun stopAudio() {
        ttsManager.stop()
    }

    fun speak(greekText: String) {
        ttsManager.speakSingle(greekText)
    }

    fun selectRomanceCategory(catId: String) {
        filters.value = filters.value.copy(
            activeRomanceCategory = catId,
            showRomanceFavoritesOnly = false,
        )
    }

    fun toggleRomanceFavoritesFilter() {
        filters.value = filters.value.copy(
            showRomanceFavoritesOnly = !filters.value.showRomanceFavoritesOnly,
        )
    }

    fun toggleRomanceFavorite(id: String) {
        viewModelScope.launch {
            val added = repository.toggleRomanceFavorite(id)
            if (added) {
                _toastEvents.tryEmit(UiToastEvent.MessageRes(com.example.R.string.romance_toast_fav_added))
            }
        }
    }

    fun selectWorkCategory(catId: String) {
        filters.value = filters.value.copy(
            activeWorkCategory = catId,
            showWorkFavoritesOnly = false,
        )
    }

    fun updateWorkSearchQuery(query: String) {
        filters.value = filters.value.copy(workSearchQuery = query)
    }

    fun toggleWorkFavoritesFilter() {
        filters.value = filters.value.copy(
            showWorkFavoritesOnly = !filters.value.showWorkFavoritesOnly,
        )
    }

    fun toggleWorkFavorite(id: String) {
        viewModelScope.launch {
            val added = repository.toggleWorkFavorite(id)
            if (added) {
                _toastEvents.tryEmit(UiToastEvent.MessageRes(com.example.R.string.work_toast_fav_added))
            }
        }
    }

    fun startQuiz(mode: QuizMode) {
        ttsManager.stop()
        val questions = RomanceAndQuizData.buildQuizQuestions(mode)
        quizState.value = QuizSessionState(
            mode = mode,
            questions = questions,
            currentIndex = 0,
            selectedOptionIndex = null,
            score = 0,
            isFinished = false,
            isNewBest = false,
        )
    }

    fun answerQuizOption(optionIndex: Int) {
        val current = quizState.value
        if (current.selectedOptionIndex != null || current.isFinished) return
        val question = current.currentQuestion ?: return
        val isCorrect = question.options.getOrNull(optionIndex)?.isCorrect == true
        quizState.value = current.copy(
            selectedOptionIndex = optionIndex,
            score = if (isCorrect) current.score + 1 else current.score,
        )
    }

    fun advanceQuiz() {
        val current = quizState.value
        if (current.selectedOptionIndex == null) return
        val nextIndex = current.currentIndex + 1
        if (nextIndex >= current.questions.size) {
            val percent = current.scorePercent
            viewModelScope.launch {
                val isNewBest = repository.recordQuizResult(percent)
                quizState.value = current.copy(isFinished = true, isNewBest = isNewBest)
            }
        } else {
            quizState.value = current.copy(
                currentIndex = nextIndex,
                selectedOptionIndex = null,
            )
        }
    }

    fun resetQuizToModePicker() {
        ttsManager.stop()
        quizState.value = QuizSessionState()
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.release()
    }

    private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
}
