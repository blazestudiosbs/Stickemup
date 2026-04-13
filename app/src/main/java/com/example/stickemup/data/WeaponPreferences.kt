package com.example.stickemup.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WeaponPreferences(private val context: Context) {
    companion object {
        val UNLOCKED_WEAPONS = stringPreferencesKey("unlocked_weapons")
        val SELECTED_WEAPON_ID = stringPreferencesKey("selected_weapon_id")
        val DISCOVERED_SECRET_WEAPONS = stringPreferencesKey("discovered_secret_weapons")
    }

    val unlockedWeaponIds: Flow<List<String>> = context.dataStore.data
        .map { preferences ->
            val weaponsString = preferences[UNLOCKED_WEAPONS] ?: "std,rapid,heavy,rev" 
            val secretString = preferences[DISCOVERED_SECRET_WEAPONS] ?: ""
            (weaponsString.split(",") + secretString.split(",")).filter { it.isNotEmpty() }.distinct()
        }

    val discoveredSecretWeaponIds: Flow<List<String>> = context.dataStore.data
        .map { preferences ->
            val secretString = preferences[DISCOVERED_SECRET_WEAPONS] ?: ""
            secretString.split(",").filter { it.isNotEmpty() }
        }

    val selectedWeaponId: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[SELECTED_WEAPON_ID] ?: "std"
        }

    suspend fun discoverSecretWeapon(weaponId: String) {
        context.dataStore.edit { preferences ->
            val currentSecrets = preferences[DISCOVERED_SECRET_WEAPONS]?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()
            if (!currentSecrets.contains(weaponId)) {
                preferences[DISCOVERED_SECRET_WEAPONS] = (currentSecrets + weaponId).joinToString(",")
            }
        }
    }

    suspend fun unlockWeapon(weaponId: String) {
        context.dataStore.edit { preferences ->
            val currentWeapons = preferences[UNLOCKED_WEAPONS]?.split(",")?.filter { it.isNotEmpty() } ?: listOf("std")
            if (!currentWeapons.contains(weaponId)) {
                preferences[UNLOCKED_WEAPONS] = (currentWeapons + weaponId).joinToString(",")
            }
        }
    }

    suspend fun selectWeapon(weaponId: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_WEAPON_ID] = weaponId
        }
    }
}
