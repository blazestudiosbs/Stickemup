package com.example.stickemup.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SkinPreferences(private val context: Context) {
    companion object {
        val SELECTED_SKIN_COLOR = stringPreferencesKey("selected_skin_color")
        val PURCHASED_SKINS = stringPreferencesKey("purchased_skins")
    }

    val selectedSkinColor: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[SELECTED_SKIN_COLOR] ?: "FF000000" // Default Black
        }

    val selectedSkin: Flow<com.example.stickemup.game.model.Skin> = selectedSkinColor
        .map { hex ->
            com.example.stickemup.game.model.Skin.values().find { it.colorHex == hex } 
                ?: com.example.stickemup.game.model.Skin.DEFAULT
        }

    val purchasedSkins: Flow<List<String>> = context.dataStore.data
        .map { preferences ->
            val skinsString = preferences[PURCHASED_SKINS] ?: "FF000000"
            skinsString.split(",").filter { it.isNotEmpty() }
        }

    suspend fun saveSelectedSkin(colorHex: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_SKIN_COLOR] = colorHex
        }
    }

    suspend fun purchaseSkin(colorHex: String) {
        context.dataStore.edit { preferences ->
            val currentSkins = preferences[PURCHASED_SKINS]?.split(",")?.filter { it.isNotEmpty() } ?: listOf("FF000000")
            if (!currentSkins.contains(colorHex)) {
                preferences[PURCHASED_SKINS] = (currentSkins + colorHex).joinToString(",")
            }
        }
    }
}
