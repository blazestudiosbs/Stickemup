package com.example.stickemup.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class PlayerStats(
    val totalEnemiesDefeated: Int = 0,
    val totalDeaths: Int = 0,
    val totalShotsFired: Int = 0,
    val totalJumps: Int = 0,
    val totalLevelsCompleted: Int = 0,
    val cumulativeScore: Long = 0L,
    val bestTimes: Map<Int, Long> = emptyMap(),
    val lastTimes: Map<Int, Long> = emptyMap(),
    val bestTimesExpert: Map<Int, Long> = emptyMap()
)

class StatsPreferences(private val context: Context) {
    companion object {
        private val ENEMIES_DEFEATED = intPreferencesKey("enemies_defeated")
        private val DEATHS = intPreferencesKey("deaths")
        private val SHOTS_FIRED = intPreferencesKey("shots_fired")
        private val JUMPS = intPreferencesKey("jumps")
        private val LEVELS_COMPLETED = intPreferencesKey("levels_completed")
        private val CUMULATIVE_SCORE = longPreferencesKey("cumulative_score")
        
        // Speedrun keys (level index is suffix)
        private fun bestTimeKey(levelIndex: Int) = longPreferencesKey("best_time_$levelIndex")
        private fun lastTimeKey(levelIndex: Int) = longPreferencesKey("last_time_$levelIndex")
        private fun bestTimeExpertKey(levelIndex: Int) = longPreferencesKey("best_time_expert_$levelIndex")
    }

    val stats: Flow<PlayerStats> = context.dataStore.data
        .map { preferences ->
            val bestTimes = mutableMapOf<Int, Long>()
            val lastTimes = mutableMapOf<Int, Long>()
            val bestTimesExpert = mutableMapOf<Int, Long>()
            for (i in 0 until 6) { // Supports up to Level 6
                bestTimes[i] = preferences[bestTimeKey(i)] ?: Long.MAX_VALUE
                lastTimes[i] = preferences[lastTimeKey(i)] ?: 0L
                bestTimesExpert[i] = preferences[bestTimeExpertKey(i)] ?: Long.MAX_VALUE
            }
            
            PlayerStats(
                totalEnemiesDefeated = preferences[ENEMIES_DEFEATED] ?: 0,
                totalDeaths = preferences[DEATHS] ?: 0,
                totalShotsFired = preferences[SHOTS_FIRED] ?: 0,
                totalJumps = preferences[JUMPS] ?: 0,
                totalLevelsCompleted = preferences[LEVELS_COMPLETED] ?: 0,
                cumulativeScore = preferences[CUMULATIVE_SCORE] ?: 0L,
                bestTimes = bestTimes,
                lastTimes = lastTimes,
                bestTimesExpert = bestTimesExpert
            )
        }

    suspend fun incrementEnemiesDefeated() {
        context.dataStore.edit { preferences ->
            val current = preferences[ENEMIES_DEFEATED] ?: 0
            preferences[ENEMIES_DEFEATED] = current + 1
        }
    }

    suspend fun incrementDeaths() {
        context.dataStore.edit { preferences ->
            val current = preferences[DEATHS] ?: 0
            preferences[DEATHS] = current + 1
        }
    }

    suspend fun incrementShotsFired() {
        context.dataStore.edit { preferences ->
            val current = preferences[SHOTS_FIRED] ?: 0
            preferences[SHOTS_FIRED] = current + 1
        }
    }

    suspend fun incrementJumps() {
        context.dataStore.edit { preferences ->
            val current = preferences[JUMPS] ?: 0
            preferences[JUMPS] = current + 1
        }
    }

    suspend fun incrementLevelsCompleted() {
        context.dataStore.edit { preferences ->
            val current = preferences[LEVELS_COMPLETED] ?: 0
            preferences[LEVELS_COMPLETED] = current + 1
        }
    }

    suspend fun addCumulativeScore(score: Long) {
        context.dataStore.edit { preferences ->
            val current = preferences[CUMULATIVE_SCORE] ?: 0L
            preferences[CUMULATIVE_SCORE] = current + score
        }
    }

    suspend fun saveLevelCompletionTime(levelIndex: Int, timeMs: Long, isExpert: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[lastTimeKey(levelIndex)] = timeMs
            
            val bestKey = if (isExpert) bestTimeExpertKey(levelIndex) else bestTimeKey(levelIndex)
            val currentBest = preferences[bestKey] ?: Long.MAX_VALUE
            if (timeMs < currentBest) {
                preferences[bestKey] = timeMs
            }
        }
    }

    suspend fun clearAllStats() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    suspend fun clearCumulativeScore() {
        context.dataStore.edit { preferences ->
            preferences[CUMULATIVE_SCORE] = 0L
        }
    }
}
