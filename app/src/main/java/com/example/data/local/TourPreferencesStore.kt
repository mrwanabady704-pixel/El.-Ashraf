package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.TourLanguage
import com.example.data.model.TourPreferences
import com.example.data.seed.DefaultElAshrafTour
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tourDataStore: DataStore<Preferences> by preferencesDataStore(name = "el_ashraf_prefs")

class TourPreferencesStore(private val context: Context) {
    private object Keys {
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
        val AUTO_NARRATE = booleanPreferencesKey("auto_narrate")
        val BACKGROUND_MUSIC_ENABLED = booleanPreferencesKey("background_music_enabled")
        val TRANSITION_SFX_ENABLED = booleanPreferencesKey("transition_sfx_enabled")
        val CREATOR_EDIT_MODE = booleanPreferencesKey("creator_edit_mode")
        val VISITED_STOP_IDS = stringSetPreferencesKey("visited_stop_ids")
        val TOUR_SEEDED = booleanPreferencesKey("tour_seeded")
        val SEED_VERSION = intPreferencesKey("seed_version")
    }

    val preferencesFlow: Flow<TourPreferences> = context.tourDataStore.data.map { prefs ->
        TourPreferences(
            preferredLanguage = TourLanguage.fromCode(prefs[Keys.PREFERRED_LANGUAGE] ?: TourLanguage.AR.code),
            autoNarrate = prefs[Keys.AUTO_NARRATE] ?: false,
            backgroundMusicEnabled = prefs[Keys.BACKGROUND_MUSIC_ENABLED] ?: true,
            transitionSfxEnabled = prefs[Keys.TRANSITION_SFX_ENABLED] ?: true,
            creatorEditMode = prefs[Keys.CREATOR_EDIT_MODE] ?: false,
            visitedStopIds = prefs[Keys.VISITED_STOP_IDS] ?: setOf("stop_01"),
            tourSeeded = prefs[Keys.TOUR_SEEDED] ?: false,
            seedVersion = prefs[Keys.SEED_VERSION] ?: 0
        )
    }

    suspend fun setLanguage(language: TourLanguage) {
        context.tourDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_LANGUAGE] = language.code
        }
    }

    suspend fun setAutoNarrate(enabled: Boolean) {
        context.tourDataStore.edit { prefs ->
            prefs[Keys.AUTO_NARRATE] = enabled
        }
    }

    suspend fun setBackgroundMusicEnabled(enabled: Boolean) {
        context.tourDataStore.edit { prefs ->
            prefs[Keys.BACKGROUND_MUSIC_ENABLED] = enabled
        }
    }

    suspend fun setTransitionSfxEnabled(enabled: Boolean) {
        context.tourDataStore.edit { prefs ->
            prefs[Keys.TRANSITION_SFX_ENABLED] = enabled
        }
    }

    suspend fun setCreatorEditMode(enabled: Boolean) {
        context.tourDataStore.edit { prefs ->
            prefs[Keys.CREATOR_EDIT_MODE] = enabled
        }
    }

    suspend fun markStopVisited(stopId: String) {
        context.tourDataStore.edit { prefs ->
            val current = prefs[Keys.VISITED_STOP_IDS] ?: setOf("stop_01")
            if (stopId !in current) {
                prefs[Keys.VISITED_STOP_IDS] = (current + stopId).take(100).toSet()
            }
        }
    }

    suspend fun markSeeded(seedVersion: Int = DefaultElAshrafTour.CURRENT_SEED_VERSION) {
        context.tourDataStore.edit { prefs ->
            prefs[Keys.TOUR_SEEDED] = true
            prefs[Keys.SEED_VERSION] = seedVersion
        }
    }

    suspend fun setSeedVersion(seedVersion: Int) {
        context.tourDataStore.edit { prefs ->
            prefs[Keys.SEED_VERSION] = seedVersion
        }
    }

    suspend fun resetProgress() {
        context.tourDataStore.edit { prefs ->
            prefs[Keys.VISITED_STOP_IDS] = setOf("stop_01")
            prefs[Keys.TOUR_SEEDED] = true
            prefs[Keys.SEED_VERSION] = DefaultElAshrafTour.CURRENT_SEED_VERSION
        }
    }
}
