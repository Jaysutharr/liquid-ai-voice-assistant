package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.VoicePreferencesRepository
import com.example.data.preferences.VoiceSettings
import com.example.voice.TextToSpeechHelper
import com.example.voice.VoiceInfo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel @JvmOverloads constructor(
    application: Application,
    private val ttsHelper: TextToSpeechHelper = TextToSpeechHelper(application)
) : AndroidViewModel(application) {

    private val preferencesRepository = VoicePreferencesRepository(application)

    val voiceSettings: StateFlow<VoiceSettings> = preferencesRepository.voiceSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VoiceSettings())

    val availableVoices: StateFlow<List<VoiceInfo>> = ttsHelper.availableVoices
    val isSpeakingPreview: StateFlow<Boolean> = ttsHelper.isSpeaking

    fun selectVoice(voice: VoiceInfo) {
        viewModelScope.launch {
            preferencesRepository.updateVoice(
                voiceName = voice.name,
                locale = voice.locale.toLanguageTag()
            )
            ttsHelper.applySettings(
                voiceName = voice.name,
                speed = voiceSettings.value.speechSpeed,
                pitchSemitones = voiceSettings.value.speechPitch
            )
        }
    }

    fun updateSpeed(speed: Float) {
        viewModelScope.launch {
            preferencesRepository.updateSpeechSpeed(speed)
            ttsHelper.applySettings(
                voiceName = voiceSettings.value.voiceName,
                speed = speed,
                pitchSemitones = voiceSettings.value.speechPitch
            )
        }
    }

    fun updatePitch(pitch: Float) {
        viewModelScope.launch {
            preferencesRepository.updateSpeechPitch(pitch)
            ttsHelper.applySettings(
                voiceName = voiceSettings.value.voiceName,
                speed = voiceSettings.value.speechSpeed,
                pitchSemitones = pitch
            )
        }
    }

    fun toggleAutoSpeak(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateAutoSpeak(enabled)
        }
    }

    fun previewVoice() {
        if (ttsHelper.isSpeaking.value) {
            ttsHelper.stop()
        } else {
            ttsHelper.applySettings(
                voiceName = voiceSettings.value.voiceName,
                speed = voiceSettings.value.speechSpeed,
                pitchSemitones = voiceSettings.value.speechPitch
            )
            val tag = voiceSettings.value.voiceLocale
            ttsHelper.speak(when {
                tag.startsWith("gu") -> "નમસ્તે! હું લિક્વિડ AI છું. મારો અવાજ કેવો લાગે છે?"
                tag.startsWith("hi") -> "नमस्ते! मैं लिक्विड AI हूँ। मेरी आवाज़ कैसी लगती है?"
                else -> "Hello! I am Liquid AI, your personal voice assistant. How does my voice sound?"
            })
        }
    }
}
