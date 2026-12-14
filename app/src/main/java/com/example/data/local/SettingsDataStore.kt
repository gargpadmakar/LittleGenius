package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppThemeOption
import com.example.domain.model.AppearanceMode
import com.example.domain.model.ContinueLearningInfo
import com.example.domain.model.LearningCategory
import com.example.domain.model.ParentSettings
import com.example.domain.model.SpeechSpeed
import com.example.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.parentSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "little_genius_settings"
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val SOUND_EFFECTS_ENABLED = booleanPreferencesKey("sound_effects_enabled")
        val AUTO_SPEAK_ON_CARD = booleanPreferencesKey("auto_speak_on_card")
        val SPEECH_SPEED = stringPreferencesKey("speech_speed")
        val HINDI_PROMPT_ENABLED = booleanPreferencesKey("hindi_prompt_enabled")
        val VOICE_ACTIVITIES_ENABLED = booleanPreferencesKey("voice_activities_enabled")
        val AUDIO_VOLUME_PERCENT = intPreferencesKey("audio_volume_percent")
        val DAILY_TIME_LIMIT_MINUTES = intPreferencesKey("daily_time_limit_minutes")
        val HIDDEN_CATEGORY_IDS = stringSetPreferencesKey("hidden_category_ids")
        val LAST_CATEGORY_ID = stringPreferencesKey("last_category_id")
        val LAST_ITEM_LABEL = stringPreferencesKey("last_item_label")
        val LAST_ITEM_INDEX = intPreferencesKey("last_item_index")
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
        val APPEARANCE_MODE = stringPreferencesKey("appearance_mode")
    }

    private val safePreferencesFlow: Flow<Preferences> = context.parentSettingsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    val settingsFlow: Flow<ParentSettings> = safePreferencesFlow.map { prefs ->
        val speedName = prefs[Keys.SPEECH_SPEED] ?: SpeechSpeed.NORMAL.name
        val speed = runCatching { SpeechSpeed.valueOf(speedName) }.getOrDefault(SpeechSpeed.NORMAL)
        ParentSettings(
            voiceEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS_ENABLED] ?: true,
            autoSpeakOnCard = prefs[Keys.AUTO_SPEAK_ON_CARD] ?: true,
            speechSpeed = speed,
            hindiPromptEnabled = prefs[Keys.HINDI_PROMPT_ENABLED] ?: true,
            voiceActivitiesEnabled = prefs[Keys.VOICE_ACTIVITIES_ENABLED] ?: true,
            audioVolumePercent = (prefs[Keys.AUDIO_VOLUME_PERCENT] ?: 100).coerceIn(0, 100),
            dailyTimeLimitMinutes = (prefs[Keys.DAILY_TIME_LIMIT_MINUTES] ?: 0).coerceAtLeast(0),
            hiddenCategoryIds = prefs[Keys.HIDDEN_CATEGORY_IDS] ?: emptySet()
        )
    }

    val continueLearningFlow: Flow<ContinueLearningInfo> = safePreferencesFlow.map { prefs ->
        val catId = prefs[Keys.LAST_CATEGORY_ID] ?: LearningCategory.ENGLISH_ABCD.id
        val category = LearningCategory.entries.firstOrNull { it.id == catId } ?: LearningCategory.ENGLISH_ABCD
        val label = prefs[Keys.LAST_ITEM_LABEL] ?: "A – Apple"
        val index = prefs[Keys.LAST_ITEM_INDEX] ?: 0
        ContinueLearningInfo(
            category = category,
            lastItemLabel = label,
            itemIndex = index
        )
    }

    val themePreferenceFlow: Flow<ThemePreference> = safePreferencesFlow.map { prefs ->
        ThemePreference(
            themeOption = AppThemeOption.fromId(prefs[Keys.SELECTED_THEME]),
            appearanceMode = AppearanceMode.fromId(prefs[Keys.APPEARANCE_MODE])
        )
    }

    suspend fun readInitialThemePreference(): ThemePreference =
        runCatching { themePreferenceFlow.first() }.getOrDefault(ThemePreference())

    suspend fun setSelectedTheme(themeOption: AppThemeOption) {
        runCatching {
            context.parentSettingsDataStore.edit { it[Keys.SELECTED_THEME] = themeOption.id }
        }
    }

    suspend fun setAppearanceMode(mode: AppearanceMode) {
        runCatching {
            context.parentSettingsDataStore.edit { it[Keys.APPEARANCE_MODE] = mode.id }
        }
    }

    suspend fun resetThemeDefaults() {
        runCatching {
            context.parentSettingsDataStore.edit {
                it[Keys.SELECTED_THEME] = AppThemeOption.LITTLE_SUNSHINE.id
                it[Keys.APPEARANCE_MODE] = AppearanceMode.SYSTEM.id
            }
        }
    }

    suspend fun setVoiceEnabled(enabled: Boolean) {
        runCatching {
            context.parentSettingsDataStore.edit { it[Keys.VOICE_ENABLED] = enabled }
        }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        runCatching {
            context.parentSettingsDataStore.edit { it[Keys.SOUND_EFFECTS_ENABLED] = enabled }
        }
    }

    suspend fun setAutoSpeakOnCard(enabled: Boolean) {
        runCatching {
            context.parentSettingsDataStore.edit { it[Keys.AUTO_SPEAK_ON_CARD] = enabled }
        }
    }

    suspend fun setSpeechSpeed(speed: SpeechSpeed) {
        runCatching {
            context.parentSettingsDataStore.edit { it[Keys.SPEECH_SPEED] = speed.name }
        }
    }

    suspend fun setHindiPromptEnabled(enabled: Boolean) {
        runCatching {
            context.parentSettingsDataStore.edit { it[Keys.HINDI_PROMPT_ENABLED] = enabled }
        }
    }

    suspend fun setVoiceActivitiesEnabled(enabled: Boolean) {
        runCatching {
            context.parentSettingsDataStore.edit { it[Keys.VOICE_ACTIVITIES_ENABLED] = enabled }
        }
    }

    suspend fun setAudioVolumePercent(percent: Int) {
        runCatching {
            context.parentSettingsDataStore.edit { it[Keys.AUDIO_VOLUME_PERCENT] = percent.coerceIn(0, 100) }
        }
    }

    suspend fun setDailyTimeLimitMinutes(minutes: Int) {
        runCatching {
            context.parentSettingsDataStore.edit { it[Keys.DAILY_TIME_LIMIT_MINUTES] = minutes.coerceAtLeast(0) }
        }
    }

    suspend fun setCategoryHidden(categoryId: String, hidden: Boolean) {
        runCatching {
            context.parentSettingsDataStore.edit { prefs ->
                val current = prefs[Keys.HIDDEN_CATEGORY_IDS] ?: emptySet()
                prefs[Keys.HIDDEN_CATEGORY_IDS] = if (hidden) current + categoryId else current - categoryId
            }
        }
    }

    suspend fun setLastLearningActivity(category: LearningCategory, itemLabel: String, itemIndex: Int) {
        runCatching {
            context.parentSettingsDataStore.edit {
                it[Keys.LAST_CATEGORY_ID] = category.id
                it[Keys.LAST_ITEM_LABEL] = itemLabel
                it[Keys.LAST_ITEM_INDEX] = itemIndex
            }
        }
    }
}
