package com.example.voice

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID
import kotlin.math.pow

private const val TAG = "TextToSpeechHelper"

data class VoiceInfo(
    val name: String,
    val locale: Locale,
    val isNetworkRequired: Boolean,
    val quality: String,
    val displayName: String
)

class TextToSpeechHelper(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _availableVoices = MutableStateFlow<List<VoiceInfo>>(emptyList())
    val availableVoices: StateFlow<List<VoiceInfo>> = _availableVoices.asStateFlow()

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private var currentVoiceName: String = ""
    private var currentSpeed: Float = 1.0f
    private var currentPitch: Float = 0.0f // semitones

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to instantiate TextToSpeech", e)
            isInitialized = false
            _isReady.value = false
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            _isReady.value = true
            setupProgressListener()
            loadAvailableVoices()
            Log.d(TAG, "TextToSpeech initialized successfully.")
        } else {
            Log.w(TAG, "TextToSpeech initialization status: $status (TTS may be unavailable on this device)")
            isInitialized = false
            _isReady.value = false
        }
    }

    private fun setupProgressListener() {
        try {
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                    Log.w(TAG, "TTS playback error code: $errorCode for utterance $utteranceId")
                }
            })
        } catch (e: Exception) {
            Log.w(TAG, "Failed to set utterance progress listener", e)
        }
    }

    fun loadAvailableVoices() {
        if (!isInitialized) return
        try {
            val voices = tts?.voices ?: emptySet()
            val list = voices.mapNotNull { voice ->
                try {
                    val locale = voice?.locale ?: Locale.getDefault()
                    val lang = locale.displayLanguage.ifBlank { "Default" }
                    val country = locale.displayCountry.orEmpty()
                    val locDesc = if (country.isNotBlank()) "$lang ($country)" else lang
                    val rawName = voice?.name ?: "voice"
                    val displayName = "$locDesc • ${rawName.substringAfterLast("-", rawName).take(12)}"
                    val quality = when (voice?.quality) {
                        Voice.QUALITY_VERY_HIGH -> "Very High"
                        Voice.QUALITY_HIGH -> "High"
                        Voice.QUALITY_NORMAL -> "Normal"
                        Voice.QUALITY_LOW -> "Low"
                        else -> "Standard"
                    }

                    VoiceInfo(
                        name = rawName,
                        locale = locale,
                        isNetworkRequired = voice?.isNetworkConnectionRequired ?: false,
                        quality = quality,
                        displayName = displayName
                    )
                } catch (e: Exception) {
                    null
                }
            }.sortedWith(compareBy({ it.locale.displayLanguage }, { it.displayName }))

            _availableVoices.value = list
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load voices", e)
        }
    }

    fun applySettings(voiceName: String, speed: Float, pitchSemitones: Float) {
        currentVoiceName = voiceName
        currentSpeed = speed
        currentPitch = pitchSemitones

        if (!isInitialized) return

        try {
            tts?.setSpeechRate(speed.coerceIn(0.75f, 1.5f))

            // Convert semitones to pitch factor: 2^(pitch / 12)
            val pitchMultiplier = 2.0f.pow(pitchSemitones / 12.0f).coerceIn(0.5f, 2.0f)
            tts?.setPitch(pitchMultiplier)

            if (voiceName.isNotBlank()) {
                val found = tts?.voices?.find { it.name == voiceName }
                if (found != null) {
                    tts?.voice = found
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error applying voice settings", e)
        }
    }

    fun speak(text: String, onComplete: (() -> Unit)? = null) {
        if (!isInitialized) {
            Log.w(TAG, "TextToSpeech not yet initialized, cannot speak.")
            return
        }

        val cleanText = sanitizeTextForSpeech(text)
        if (cleanText.isBlank()) return

        try {
            // Apply current settings before speaking
            applySettings(currentVoiceName, currentSpeed, currentPitch)

            val utteranceId = UUID.randomUUID().toString()
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }

            val wanted = when {
            cleanText.any { it in '\u0A80'..'\u0AFF' } -> "gu"
            cleanText.any { it in '\u0904'..'\u0939' } -> "hi"
            else -> "en"
        }
        val current = tts?.voice?.locale?.language.orEmpty()
        if (wanted != "en" && current != wanted || wanted == "en" && (current == "hi" || current == "gu")) tts?.language = Locale(wanted, "IN")
        tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to speak text", e)
            _isSpeaking.value = false
        }
    }

    fun stop() {
        try {
            tts?.stop()
            _isSpeaking.value = false
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop TTS", e)
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
            isInitialized = false
            _isReady.value = false
        } catch (e: Exception) {
            Log.e(TAG, "Failed to shutdown TTS", e)
        }
    }

    private fun sanitizeTextForSpeech(text: String): String {
        return text
            .replace(Regex("```[\\s\\S]*?```"), "Code snippet omitted.") // skip long code blocks for natural speech
            .replace(Regex("[*#_`~>]"), "") // strip markdown symbols
            .replace(Regex("\\[(.*?)\\]\\(.*?\\)"), "$1") // strip markdown links
            .trim()
    }
}
