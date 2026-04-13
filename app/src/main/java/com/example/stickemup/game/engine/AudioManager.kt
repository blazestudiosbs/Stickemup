package com.example.stickemup.game.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.util.Log
import com.example.stickemup.R

class AudioManager(private val context: Context) {
    private var soundPool: SoundPool
    private val soundMap = mutableMapOf<String, Int>()
    private var bgmPlayer: MediaPlayer? = null

    init {
        Log.d("STICKEMUP", "AudioManager: Init starting")
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        
        soundPool = SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(audioAttributes)
            .build()

        loadSound("shoot", R.raw.sfx_shoot)
        loadSound("jump", R.raw.sfx_jump)
        loadSound("hit", R.raw.sfx_hit)
        loadSound("enemy_death", R.raw.sfx_enemy_death)
        loadSound("victory", R.raw.sfx_victory)
        loadSound("defeat", R.raw.sfx_defeat)
        loadSound("powerup", R.raw.sfx_powerup)
        Log.d("STICKEMUP", "AudioManager: Init complete")
    }

    private fun loadSound(name: String, resId: Int) {
        try {
            soundMap[name] = soundPool.load(context, resId, 1)
        } catch (e: Exception) {
            Log.e("STICKEMUP", "AudioManager: Error loading sound $name", e)
        }
    }

    fun playSound(name: String) {
        soundMap[name]?.let { id ->
            try {
                // Add pitch randomization (0.9 to 1.1) for more organic feel
                val pitch = 0.9f + (Math.random() * 0.2).toFloat()
                soundPool.play(id, 1f, 1f, 1, 0, pitch)
            } catch (e: Exception) {
                Log.e("STICKEMUP", "AudioManager: Error playing sound $name", e)
            }
        }
    }

    fun startBGM() {
        startBGMInternal(R.raw.bgm_main)
    }

    fun startVictoryBGM() {
        Log.d("STICKEMUP", "AudioManager: startVictoryBGM called")
        // Note: Using sfx_victory as a placeholder since bgm_victory doesn't exist yet
        // In a real scenario, the user would provide bgm_victory.
        startBGMInternal(R.raw.sfx_victory)
    }

    private fun startBGMInternal(resId: Int) {
        Log.d("STICKEMUP", "AudioManager: startBGMInternal called with resId $resId")
        try {
            stopBGM() // Stop any current BGM before starting new one
            
            Log.d("STICKEMUP", "AudioManager: Creating bgmPlayer")
            bgmPlayer = try {
                MediaPlayer.create(context, resId)
            } catch (e: Exception) {
                Log.e("STICKEMUP", "AudioManager: MediaPlayer.create failed for $resId", e)
                null
            }
            
            bgmPlayer?.apply {
                try {
                    isLooping = true
                    setVolume(0.5f, 0.5f)
                    start()
                } catch (e: Exception) {
                    Log.e("STICKEMUP", "AudioManager: MediaPlayer configuration failed for $resId", e)
                }
            }
        } catch (e: Exception) {
            Log.e("STICKEMUP", "AudioManager: Error in startBGMInternal for $resId", e)
        }
    }

    fun pauseBGM() {
        Log.d("STICKEMUP", "AudioManager: pauseBGM called")
        try {
            if (bgmPlayer?.isPlaying == true) {
                bgmPlayer?.pause()
            }
        } catch (e: Exception) {
            Log.e("STICKEMUP", "AudioManager: Error in pauseBGM", e)
        }
    }

    fun stopBGM() {
        try {
            bgmPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            bgmPlayer = null
        }
    }

    fun release() {
        soundPool.release()
        stopBGM()
    }
}
