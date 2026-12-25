package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "liquid_ai_voice_settings")

data class VoiceSettings(
    val voiceName: String = "",
    val voiceLocale: String = "",
    val speechSpeed: Float = 1.0f,
    val speechPitch: Float = 0.0f,
    val autoSpeak: Boolean = true
)

class VoicePreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val VOICE_NAME = stringPreferencesKey("voice_name")
        val VOICE_LOCALE = stringPreferencesKey("voice_locale")
        val SPEECH_SPEED = floatPreferencesKey("speech_speed")
        val SPEECH_PITCH = floatPreferencesKey("speech_pitch")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
    }

    val voiceSettingsFlow: Flow<VoiceSettings> = context.dataStore.data.map { preferences ->
        VoiceSettings(
            voiceName = preferences[PreferencesKeys.VOICE_NAME] ?: "",
            voiceLocale = preferences[PreferencesKeys.VOICE_LOCALE] ?: "",
            speechSpeed = preferences[PreferencesKeys.SPEECH_SPEED] ?: 1.0f,
            speechPitch = preferences[PreferencesKeys.SPEECH_PITCH] ?: 0.0f,
            autoSpeak = preferences[PreferencesKeys.AUTO_SPEAK] ?: true
        )
    }

    suspend fun updateVoice(voiceName: String, locale: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VOICE_NAME] = voiceName
            preferences[PreferencesKeys.VOICE_LOCALE] = locale
        }
    }

    suspend fun updateSpeechSpeed(speed: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SPEECH_SPEED] = speed.coerceIn(0.75f, 1.5f)
        }
    }

    suspend fun updateSpeechPitch(pitch: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SPEECH_PITCH] = pitch.coerceIn(-6.0f, 6.0f)
        }
    }

    suspend fun updateAutoSpeak(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_SPEAK] = enabled
        }
    }
}
