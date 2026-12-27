package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppDesignStyle
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.harmonyPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "harmony_preferences"
)

data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.AMOLED,
    val designStyle: AppDesignStyle = AppDesignStyle.MATERIAL_3,
    val decorativeAnimations: Boolean = true,
    val dynamicColor: Boolean = false,
    val songSortOrder: SongSortOrder = SongSortOrder.TITLE,
    val albumSortOrder: AlbumSortOrder = AlbumSortOrder.NAME,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatModeState = RepeatModeState.OFF,
    val lastSongId: String? = null,
    val lastPositionMs: Long = 0L,
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DESIGN_STYLE = stringPreferencesKey("design_style")
        val DECORATIVE_ANIMATIONS = booleanPreferencesKey("decorative_animations")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val SONG_SORT = stringPreferencesKey("song_sort_order")
        val ALBUM_SORT = stringPreferencesKey("album_sort_order")
        val SHUFFLE = booleanPreferencesKey("shuffle_enabled")
        val REPEAT = stringPreferencesKey("repeat_mode")
        val LAST_SONG_ID = stringPreferencesKey("last_song_id")
        val LAST_POSITION_MS = longPreferencesKey("last_position_ms")
    }

    val preferencesFlow: Flow<UserPreferences> = context.harmonyPrefsDataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let { name ->
            AppThemeMode.entries.firstOrNull { it.name == name }
        } ?: AppThemeMode.AMOLED
        val design = prefs[Keys.DESIGN_STYLE]?.let { name ->
            AppDesignStyle.entries.firstOrNull { it.name == name }
        } ?: AppDesignStyle.MATERIAL_3
        val songSort = prefs[Keys.SONG_SORT]?.let { name ->
            SongSortOrder.entries.firstOrNull { it.name == name }
        } ?: SongSortOrder.TITLE
        val albumSort = prefs[Keys.ALBUM_SORT]?.let { name ->
            AlbumSortOrder.entries.firstOrNull { it.name == name }
        } ?: AlbumSortOrder.NAME
        val repeat = prefs[Keys.REPEAT]?.let { name ->
            RepeatModeState.entries.firstOrNull { it.name == name }
        } ?: RepeatModeState.OFF
        UserPreferences(
            themeMode = theme,
            designStyle = design,
            decorativeAnimations = prefs[Keys.DECORATIVE_ANIMATIONS] ?: true,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            songSortOrder = songSort,
            albumSortOrder = albumSort,
            shuffleEnabled = prefs[Keys.SHUFFLE] ?: false,
            repeatMode = repeat,
            lastSongId = prefs[Keys.LAST_SONG_ID],
            lastPositionMs = prefs[Keys.LAST_POSITION_MS] ?: 0L,
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.harmonyPrefsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDesignStyle(style: AppDesignStyle) {
        context.harmonyPrefsDataStore.edit { it[Keys.DESIGN_STYLE] = style.name }
    }

    suspend fun setDecorativeAnimations(enabled: Boolean) {
        context.harmonyPrefsDataStore.edit { it[Keys.DECORATIVE_ANIMATIONS] = enabled }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.harmonyPrefsDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setSongSortOrder(order: SongSortOrder) {
        context.harmonyPrefsDataStore.edit { it[Keys.SONG_SORT] = order.name }
    }

    suspend fun setAlbumSortOrder(order: AlbumSortOrder) {
        context.harmonyPrefsDataStore.edit { it[Keys.ALBUM_SORT] = order.name }
    }

    suspend fun setShuffle(enabled: Boolean) {
        context.harmonyPrefsDataStore.edit { it[Keys.SHUFFLE] = enabled }
    }

    suspend fun setRepeatMode(mode: RepeatModeState) {
        context.harmonyPrefsDataStore.edit { it[Keys.REPEAT] = mode.name }
    }

    suspend fun saveLastPlayback(songId: String?, positionMs: Long) {
        context.harmonyPrefsDataStore.edit {
            if (songId != null) {
                it[Keys.LAST_SONG_ID] = songId
            }
            it[Keys.LAST_POSITION_MS] = positionMs.coerceAtLeast(0L)
        }
    }
}
