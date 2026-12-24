package com.example.data.repository

import com.example.data.local.ProgressDao
import com.example.data.local.ProgressFlagEntity
import com.example.data.local.UserStatsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

class LearningRepository(private val dao: ProgressDao) {
    val learnedVocabIds: Flow<Set<String>> =
        dao.observeIdsByType(TYPE_VOCAB).map { it.toSet() }

    val completedDialogueIds: Flow<Set<String>> =
        dao.observeIdsByType(TYPE_DIALOGUE).map { it.toSet() }

    val favoriteRomanceIds: Flow<Set<String>> =
        dao.observeIdsByType(TYPE_ROMANCE_FAV).map { it.toSet() }

    val favoriteWorkIds: Flow<Set<String>> =
        dao.observeIdsByType(TYPE_WORK_FAV).map { it.toSet() }

    val stats: Flow<UserStatsEntity> =
        dao.observeStats().map { it ?: UserStatsEntity() }

    suspend fun toggleVocabLearned(id: String): Boolean = toggleFlag(id, TYPE_VOCAB)

    suspend fun toggleDialogueCompleted(id: String): Boolean = toggleFlag(id, TYPE_DIALOGUE)

    suspend fun toggleRomanceFavorite(id: String): Boolean = toggleFlag(id, TYPE_ROMANCE_FAV)

    suspend fun toggleWorkFavorite(id: String): Boolean = toggleFlag(id, TYPE_WORK_FAV)

    private suspend fun toggleFlag(id: String, type: String): Boolean {
        val exists = dao.countFlag(id, type) > 0
        if (exists) {
            dao.deleteFlag(id, type)
            return false
        } else {
            dao.insertFlag(ProgressFlagEntity(id = id, type = type))
            return true
        }
    }

    suspend fun recordDailyVisit() {
        val todayEpochDay = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val current = dao.getStatsOnce()
        if (current == null) {
            dao.upsertStats(
                UserStatsEntity(
                    id = 1,
                    streakDays = 1,
                    lastVisitEpochDay = todayEpochDay,
                    bestQuizScorePercent = 0,
                    quizzesTaken = 0,
                )
            )
            return
        }
        val diff = todayEpochDay - current.lastVisitEpochDay
        val newStreak = when {
            diff <= 0L -> current.streakDays.coerceAtLeast(1)
            diff == 1L -> current.streakDays + 1
            else -> 1
        }
        if (diff != 0L) {
            dao.upsertStats(current.copy(streakDays = newStreak, lastVisitEpochDay = todayEpochDay))
        }
    }

    suspend fun recordQuizResult(scorePercent: Int): Boolean {
        val todayEpochDay = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val current = dao.getStatsOnce() ?: UserStatsEntity(
            id = 1,
            streakDays = 1,
            lastVisitEpochDay = todayEpochDay,
        )
        val isNewBest = scorePercent > current.bestQuizScorePercent
        dao.upsertStats(
            current.copy(
                bestQuizScorePercent = maxOf(current.bestQuizScorePercent, scorePercent),
                quizzesTaken = current.quizzesTaken + 1,
                lastVisitEpochDay = todayEpochDay,
            )
        )
        return isNewBest
    }

    private companion object {
        const val TYPE_VOCAB = "vocab"
        const val TYPE_DIALOGUE = "dialogue"
        const val TYPE_ROMANCE_FAV = "romance_fav"
        const val TYPE_WORK_FAV = "work_fav"
    }
}
