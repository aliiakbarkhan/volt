package com.volt.music.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.volt.music.domain.model.RepeatMode
import com.volt.music.domain.model.SortOrder
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.voltDataStore: DataStore<Preferences> by preferencesDataStore(name = "volt_preferences")

data class UserSettings(
    val profileName: String = "Local Listener",
    val oledDeepBlack: Boolean = true,
    val gaplessPlayback: Boolean = true,
    val resumeAfterInterruption: Boolean = true,
    val showFormatBadges: Boolean = true,
    val equalizerEnabled: Boolean = false,
    val equalizerPresetIndex: Int = 0,
    val sortOrder: SortOrder = SortOrder.RECENTLY_ADDED,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF
)

data class RestoredPlaybackState(
    val lastSongId: Long?,
    val lastPositionMs: Long,
    val queueSongIds: List<Long>,
    val sourceLabel: String
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val OLED_DEEP_BLACK = booleanPreferencesKey("oled_deep_black")
        val GAPLESS_PLAYBACK = booleanPreferencesKey("gapless_playback")
        val RESUME_AFTER_INTERRUPTION = booleanPreferencesKey("resume_after_interruption")
        val SHOW_FORMAT_BADGES = booleanPreferencesKey("show_format_badges")
        val EQUALIZER_ENABLED = booleanPreferencesKey("equalizer_enabled")
        val EQUALIZER_PRESET = intPreferencesKey("equalizer_preset")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val SHUFFLE_ENABLED = booleanPreferencesKey("shuffle_enabled")
        val REPEAT_MODE = stringPreferencesKey("repeat_mode")
        val LAST_SONG_ID = longPreferencesKey("last_song_id")
        val LAST_POSITION_MS = longPreferencesKey("last_position_ms")
        val LAST_QUEUE_IDS = stringPreferencesKey("last_queue_ids")
        val LAST_SOURCE_LABEL = stringPreferencesKey("last_source_label")
    }

    val settingsFlow: Flow<UserSettings> = context.voltDataStore.data.map { prefs ->
        UserSettings(
            profileName = prefs[Keys.PROFILE_NAME] ?: "Local Listener",
            oledDeepBlack = prefs[Keys.OLED_DEEP_BLACK] ?: true,
            gaplessPlayback = prefs[Keys.GAPLESS_PLAYBACK] ?: true,
            resumeAfterInterruption = prefs[Keys.RESUME_AFTER_INTERRUPTION] ?: true,
            showFormatBadges = prefs[Keys.SHOW_FORMAT_BADGES] ?: true,
            equalizerEnabled = prefs[Keys.EQUALIZER_ENABLED] ?: false,
            equalizerPresetIndex = prefs[Keys.EQUALIZER_PRESET] ?: 0,
            sortOrder = prefs[Keys.SORT_ORDER]?.let { name ->
                SortOrder.entries.firstOrNull { it.name == name }
            } ?: SortOrder.RECENTLY_ADDED,
            shuffleEnabled = prefs[Keys.SHUFFLE_ENABLED] ?: false,
            repeatMode = prefs[Keys.REPEAT_MODE]?.let { name ->
                RepeatMode.entries.firstOrNull { it.name == name }
            } ?: RepeatMode.OFF
        )
    }

    suspend fun setProfileName(name: String) {
        val cleaned = name.trim().ifEmpty { "Local Listener" }
        context.voltDataStore.edit { it[Keys.PROFILE_NAME] = cleaned }
    }

    suspend fun setOledDeepBlack(enabled: Boolean) {
        context.voltDataStore.edit { it[Keys.OLED_DEEP_BLACK] = enabled }
    }

    suspend fun setGaplessPlayback(enabled: Boolean) {
        context.voltDataStore.edit { it[Keys.GAPLESS_PLAYBACK] = enabled }
    }

    suspend fun setResumeAfterInterruption(enabled: Boolean) {
        context.voltDataStore.edit { it[Keys.RESUME_AFTER_INTERRUPTION] = enabled }
    }

    suspend fun setShowFormatBadges(enabled: Boolean) {
        context.voltDataStore.edit { it[Keys.SHOW_FORMAT_BADGES] = enabled }
    }

    suspend fun setEqualizer(enabled: Boolean, presetIndex: Int) {
        context.voltDataStore.edit {
            it[Keys.EQUALIZER_ENABLED] = enabled
            it[Keys.EQUALIZER_PRESET] = presetIndex
        }
    }

    suspend fun setSortOrder(order: SortOrder) {
        context.voltDataStore.edit { it[Keys.SORT_ORDER] = order.name }
    }

    suspend fun setShuffleEnabled(enabled: Boolean) {
        context.voltDataStore.edit { it[Keys.SHUFFLE_ENABLED] = enabled }
    }

    suspend fun setRepeatMode(mode: RepeatMode) {
        context.voltDataStore.edit { it[Keys.REPEAT_MODE] = mode.name }
    }

    suspend fun saveLastPlayback(
        songId: Long?,
        positionMs: Long,
        queueSongIds: List<Long>,
        sourceLabel: String
    ) {
        context.voltDataStore.edit { prefs ->
            if (songId != null) {
                prefs[Keys.LAST_SONG_ID] = songId
            } else {
                prefs.remove(Keys.LAST_SONG_ID)
            }
            prefs[Keys.LAST_POSITION_MS] = positionMs.coerceAtLeast(0L)
            prefs[Keys.LAST_QUEUE_IDS] = queueSongIds.joinToString(",")
            prefs[Keys.LAST_SOURCE_LABEL] = sourceLabel
        }
    }

    suspend fun getRestoredPlaybackState(): RestoredPlaybackState {
        val prefs = context.voltDataStore.data.first()
        val rawIds = prefs[Keys.LAST_QUEUE_IDS].orEmpty()
        val ids = rawIds.split(",").mapNotNull { it.trim().toLongOrNull() }
        return RestoredPlaybackState(
            lastSongId = prefs[Keys.LAST_SONG_ID],
            lastPositionMs = prefs[Keys.LAST_POSITION_MS] ?: 0L,
            queueSongIds = ids,
            sourceLabel = prefs[Keys.LAST_SOURCE_LABEL] ?: "Local Library"
        )
    }

    suspend fun clearPlaybackState() {
        context.voltDataStore.edit { prefs ->
            prefs.remove(Keys.LAST_SONG_ID)
            prefs.remove(Keys.LAST_POSITION_MS)
            prefs.remove(Keys.LAST_QUEUE_IDS)
            prefs.remove(Keys.LAST_SOURCE_LABEL)
        }
    }
}
