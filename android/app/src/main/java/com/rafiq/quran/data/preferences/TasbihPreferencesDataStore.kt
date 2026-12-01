package com.rafiq.quran.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rafiq.quran.data.model.TasbihState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.tasbihDataStore: DataStore<Preferences> by preferencesDataStore(name = "rafiq_tasbih_prefs")

@Singleton
class TasbihPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val SELECTED_PHRASE = stringPreferencesKey("tasbih_phrase")
        val CURRENT_COUNT = intPreferencesKey("tasbih_current_count")
        val TARGET_COUNT = intPreferencesKey("tasbih_target_count")
        val TOTAL_LIFETIME = longPreferencesKey("tasbih_total_lifetime")
    }

    val tasbihStateFlow: Flow<TasbihState> = context.tasbihDataStore.data.map { prefs ->
        TasbihState(
            selectedPhrase = prefs[Keys.SELECTED_PHRASE] ?: "سبحان الله",
            currentCount = prefs[Keys.CURRENT_COUNT] ?: 0,
            targetCount = prefs[Keys.TARGET_COUNT] ?: 33,
            totalLifetimeCount = prefs[Keys.TOTAL_LIFETIME] ?: 0L
        )
    }

    suspend fun incrementCount() {
        context.tasbihDataStore.edit { prefs ->
            val current = prefs[Keys.CURRENT_COUNT] ?: 0
            val total = prefs[Keys.TOTAL_LIFETIME] ?: 0L
            prefs[Keys.CURRENT_COUNT] = current + 1
            prefs[Keys.TOTAL_LIFETIME] = total + 1L
        }
    }

    suspend fun resetCurrentCount() {
        context.tasbihDataStore.edit { prefs ->
            prefs[Keys.CURRENT_COUNT] = 0
        }
    }

    suspend fun setTargetCount(target: Int) {
        context.tasbihDataStore.edit { prefs ->
            prefs[Keys.TARGET_COUNT] = target.coerceAtLeast(1)
        }
    }

    suspend fun setSelectedPhrase(phrase: String) {
        context.tasbihDataStore.edit { prefs ->
            prefs[Keys.SELECTED_PHRASE] = phrase
            prefs[Keys.CURRENT_COUNT] = 0
        }
    }
}
