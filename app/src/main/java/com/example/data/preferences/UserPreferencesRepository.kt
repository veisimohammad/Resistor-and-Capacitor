package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.ColorPalettePreset
import com.example.domain.model.RecentLookup
import com.example.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smd_toolkit_prefs")

data class UserPreferencesState(
    val language: AppLanguage = AppLanguage.PERSIAN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val palettePreset: ColorPalettePreset = ColorPalettePreset.PCB_EMERALD,
    val recentLookups: List<RecentLookup> = emptyList()
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PALETTE_PRESET = stringPreferencesKey("palette_preset")
        val RECENT_LOOKUPS = stringPreferencesKey("recent_lookups")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
        val language = AppLanguage.entries.firstOrNull { it.code == prefs[Keys.LANGUAGE] }
            ?: AppLanguage.PERSIAN
        val themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] }
            ?: ThemeMode.SYSTEM
        val palette = ColorPalettePreset.entries.firstOrNull { it.name == prefs[Keys.PALETTE_PRESET] }
            ?: ColorPalettePreset.PCB_EMERALD
        val recents = decodeRecents(prefs[Keys.RECENT_LOOKUPS].orEmpty())
        UserPreferencesState(
            language = language,
            themeMode = themeMode,
            palettePreset = palette,
            recentLookups = recents
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setPalettePreset(preset: ColorPalettePreset) {
        context.dataStore.edit { it[Keys.PALETTE_PRESET] = preset.name }
    }

    suspend fun recordLookup(lookup: RecentLookup) {
        context.dataStore.edit { prefs ->
            val current = decodeRecents(prefs[Keys.RECENT_LOOKUPS].orEmpty()).toMutableList()
            current.removeAll { it.isResistor == lookup.isResistor && it.code == lookup.code }
            current.add(0, lookup)
            val trimmed = current.take(8)
            prefs[Keys.RECENT_LOOKUPS] = encodeRecents(trimmed)
        }
    }

    suspend fun clearRecents() {
        context.dataStore.edit { it.remove(Keys.RECENT_LOOKUPS) }
    }

    private fun encodeRecents(items: List<RecentLookup>): String {
        return items.joinToString("\n") { item ->
            val type = if (item.isResistor) "R" else "C"
            "$type|${item.code.replace("|", "")}|${item.formattedValue.replace("|", "")}"
        }
    }

    private fun decodeRecents(raw: String): List<RecentLookup> {
        if (raw.isBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size == 3) {
                RecentLookup(
                    isResistor = parts[0] == "R",
                    code = parts[1],
                    formattedValue = parts[2]
                )
            } else {
                null
            }
        }
    }
}
