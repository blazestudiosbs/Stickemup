package com.example.stickemup.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.random.Random

data class LeaderboardEntry(
    val id: Int,
    val rank: Int,
    val playerName: String,
    val timeMs: Long,
    val likes: Int = 0
)

class LeaderboardRepository {
    
    // Names for computer-generated rival times (not real players)
    private val playerPool = listOf(
        "StickNija", "Draft_Dash", "Shadow_Runner", "Line_Warrior", 
        "Doodle_King", "Ink_Slinger", "Pencil_Power", "Sketch_Ace",
        "Eraser_End", "Graphite_Pro", "Carbon_Copy", "Canvas_Hero"
    )

    private val likesStore = mutableMapOf<Int, Int>()

    fun getGlobalLeaderboard(levelIndex: Int): Flow<List<LeaderboardEntry>> = flow {
        // Short delay keeps the loading state visible
        delay(300)
        
        // Generate consistent mock data based on level index
        val random = Random(levelIndex.toLong() + 42)
        val baseTime = (levelIndex + 1) * 35000L // Approx 35s per stage
        
        val entries = (1..15).map { rank ->
            val id = (levelIndex * 100) + rank
            val playerName = if (rank == 1) "Rival_Ace" else playerPool.random(random)
            val timeOffset = (rank - 1) * 1200L + random.nextLong(0, 500)
            LeaderboardEntry(
                id = id,
                rank = rank,
                playerName = playerName,
                timeMs = baseTime + timeOffset,
                likes = likesStore[id] ?: (random.nextInt(0, 50) + (15 - rank) * 10)
            )
        }
        
        emit(entries)
    }

    suspend fun toggleLike(entryId: Int) {
        val current = likesStore[entryId] ?: 0
        likesStore[entryId] = current + 1
    }
}
