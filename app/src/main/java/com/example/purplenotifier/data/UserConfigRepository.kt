package com.example.purplenotifier.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// Import your models explicitly
import com.example.purplenotifier.data.UserConfig
import com.example.purplenotifier.data.CharacterConfig

private val Context.dataStore by preferencesDataStore(name = "user_config")

class UserConfigRepository(private val context: Context) {

    private val charactersKey = stringPreferencesKey("characters")

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun loadUserConfig(): UserConfig {
        val prefs = context.dataStore.data.first()
        val charsJson = prefs[charactersKey] ?: "[]"
        val chars: List<CharacterConfig> = json.decodeFromString(charsJson)
        return UserConfig(characters = chars)
    }

    suspend fun saveUserConfig(userConfig: UserConfig) {
        val charsJson = json.encodeToString(userConfig.characters)
        context.dataStore.edit { prefs ->
            prefs[charactersKey] = charsJson
        }
    }

}
