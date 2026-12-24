package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "progress_flags")
data class ProgressFlagEntity(
    @PrimaryKey val id: String,
    val type: String, // "vocab", "dialogue", "romance_fav"
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val id: Int = 1,
    val streakDays: Int = 1,
    val lastVisitEpochDay: Long = 0L,
    val bestQuizScorePercent: Int = 0,
    val quizzesTaken: Int = 0,
)

@Dao
interface ProgressDao {
    @Query("SELECT id FROM progress_flags WHERE type = :type")
    fun observeIdsByType(type: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlag(flag: ProgressFlagEntity)

    @Query("DELETE FROM progress_flags WHERE id = :id AND type = :type")
    suspend fun deleteFlag(id: String, type: String)

    @Query("SELECT COUNT(*) FROM progress_flags WHERE id = :id AND type = :type")
    suspend fun countFlag(id: String, type: String): Int

    @Query("SELECT * FROM user_stats WHERE id = 1")
    fun observeStats(): Flow<UserStatsEntity?>

    @Query("SELECT * FROM user_stats WHERE id = 1")
    suspend fun getStatsOnce(): UserStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStats(stats: UserStatsEntity)
}
