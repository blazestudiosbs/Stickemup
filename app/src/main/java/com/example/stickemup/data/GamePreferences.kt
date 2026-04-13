package com.example.stickemup.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class Difficulty {
    NORMAL, EXPERT
}

class GamePreferences(private val context: Context) {
    companion object {
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val HIGH_SCORES = stringPreferencesKey("high_scores") // Format: "levelIndex:score,levelIndex:score"
    }

    val difficulty: Flow<Difficulty> = context.dataStore.data
        .map { preferences ->
            val diffString = preferences[DIFFICULTY] ?: Difficulty.NORMAL.name
            try {
                Difficulty.valueOf(diffString)
            } catch (e: Exception) {
                Difficulty.NORMAL
            }
        }

    val highScores: Flow<Map<Int, Int>> = context.dataStore.data
        .map { preferences ->
            val scoresString = preferences[HIGH_SCORES] ?: ""
            if (scoresString.isEmpty()) return@map emptyMap()
            
            scoresString.split(",").mapNotNull {
                val parts = it.split(":")
                if (parts.size == 2) {
                    parts[0].toIntOrNull()?.let { level ->
                        parts[1].toIntOrNull()?.let { score ->
                            level to score
                        }
                    }
                } else null
            }.toMap()
        }

    suspend fun setDifficulty(difficulty: Difficulty) {
        context.dataStore.edit { preferences ->
            preferences[DIFFICULTY] = difficulty.name
        }
    }

    suspend fun saveHighScore(levelIndex: Int, score: Int) {
        context.dataStore.edit { preferences ->
            val currentScores = (preferences[HIGH_SCORES] ?: "").split(",")
                .mapNotNull {
                    val parts = it.split(":")
                    if (parts.size == 2) parts[0].toIntOrNull()?.let { l -> parts[1].toIntOrNull()?.let { s -> l to s } } else null
                }.toMap().toMutableMap()
            
            val existing = currentScores[levelIndex] ?: 0
            if (score > existing) {
                currentScores[levelIndex] = score
                preferences[HIGH_SCORES] = currentScores.map { "${it.key}:${it.value}" }.joinToString(",")
            }
        }
    }
}
