package com.monora.library

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

private val Context.monoraDataStore by preferencesDataStore(name = "monora_data")

data class ListeningStats(
    val plays: Map<String, Int> = emptyMap(),
    val totalPlays: Int = 0
)

object LocalData {

    private val favoritesKey = stringSetPreferencesKey("favorites")
    private val statsKey = stringPreferencesKey("play_stats")
    private val themeKey = stringPreferencesKey("theme_mode")
    private val jamendoKeyPref = stringPreferencesKey("jamendo_key")
    private val artworkKey = stringPreferencesKey("download_artwork")

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val favoritesState = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = favoritesState.asStateFlow()

    private val statsState = MutableStateFlow(ListeningStats())
    val stats: StateFlow<ListeningStats> = statsState.asStateFlow()

    private val themeState = MutableStateFlow("system")
    val themeMode: StateFlow<String> = themeState.asStateFlow()

    private val jamendoKeyState = MutableStateFlow("")
    val jamendoKey: StateFlow<String> = jamendoKeyState.asStateFlow()

    private val artworkState = MutableStateFlow<Map<String, String>>(emptyMap())
    val artworkMap: StateFlow<Map<String, String>> = artworkState.asStateFlow()

    private lateinit var appContext: Context

    fun initialize(context: Context) {
        if (::appContext.isInitialized) return
        appContext = context.applicationContext
        scope.launch {
            val prefs = appContext.monoraDataStore.data.first()
            favoritesState.value = prefs[favoritesKey] ?: emptySet()
            val stored = prefs[statsKey] ?: "{}"
            val plays = runCatching {
                Json.parseToJsonElement(stored).jsonObject.entries.associate { (key, value) ->
                    key to (value.jsonPrimitive.content.toIntOrNull() ?: 0)
                }
            }.getOrDefault(emptyMap())
            statsState.value = ListeningStats(plays, plays.values.sum())
            themeState.value = prefs[themeKey] ?: "system"
            jamendoKeyState.value = prefs[jamendoKeyPref] ?: ""
            val storedArt = prefs[artworkKey] ?: "{}"
            val artMap = runCatching {
                Json.parseToJsonElement(storedArt).jsonObject.entries.associate { (key, value) ->
                    key to value.jsonPrimitive.content
                }
            }.getOrDefault(emptyMap())
            artworkState.value = artMap
        }
    }

    fun setJamendoKey(key: String) {
        jamendoKeyState.value = key
        scope.launch {
            appContext.monoraDataStore.edit { it[jamendoKeyPref] = key }
        }
    }

    fun setArtworkFor(fileName: String, coverUrl: String) {
        val updated = artworkState.value + (fileName to coverUrl)
        artworkState.value = updated
        scope.launch {
            val json = buildJsonObject {
                updated.forEach { (key, value) -> put(key, value) }
            }
            appContext.monoraDataStore.edit { it[artworkKey] = json.toString() }
        }
    }

    fun artworkFor(path: String): String? {
        val fileName = path.substringAfterLast('/')
        return artworkState.value.entries.firstOrNull { path.endsWith(it.key) }?.value
    }

    fun toggleFavorite(path: String) {
        val updated = favoritesState.value.toMutableSet()
        if (!updated.remove(path)) updated.add(path)
        favoritesState.value = updated
        scope.launch {
            appContext.monoraDataStore.edit { it[favoritesKey] = updated }
        }
    }

    fun isFavorite(path: String): Boolean = path in favoritesState.value

    fun recordPlay(path: String) {
        val current = statsState.value.plays
        val updated = current.toMutableMap()
        updated[path] = (updated[path] ?: 0) + 1
        val total = updated.values.sum()
        statsState.value = ListeningStats(updated, total)
        scope.launch {
            val json = buildJsonObject {
                updated.forEach { (key, value) -> put(key, value) }
            }
            appContext.monoraDataStore.edit {
                it[statsKey] = json.toString()
            }
        }
    }

    fun setThemeMode(mode: String) {
        themeState.value = mode
        scope.launch {
            appContext.monoraDataStore.edit { it[themeKey] = mode }
        }
    }
}
