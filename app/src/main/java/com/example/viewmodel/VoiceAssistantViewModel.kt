package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiRepository
import com.example.ai.ChatMessagePrompt
import com.example.ai.GroqAiRepository
import com.example.data.local.ConversationEntity
import com.example.data.local.LiquidDatabase
import com.example.data.local.MessageEntity
import com.example.data.preferences.VoicePreferencesRepository
import com.example.data.preferences.VoiceSettings
import com.example.data.repository.ConversationRepository
import com.example.ui.components.OrbState
import com.example.voice.SpeechRecognizerHelper
import com.example.voice.SpeechState
import com.example.voice.TextToSpeechHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AssistantUiState(
    val currentConversationId: Long? = null,
    val conversationTitle: String = "Liquid AI",
    val messages: List<MessageEntity> = emptyList(),
    val orbState: OrbState = OrbState.Idle,
    val recognizedText: String = "",
    val streamingAiResponse: String = "",
    val isGenerating: Boolean = false,
    val statusMessage: String = "Thinking...",
    val isSpeaking: Boolean = false,
    val speakingMessageId: Long? = null,
    val errorMessage: String? = null,
    val lastFailedQuery: String? = null,
    val lastFailedWasVoice: Boolean = false
)

class VoiceAssistantViewModel @JvmOverloads constructor(
    application: Application,
    private val aiRepository: AiRepository = GroqAiRepository(application)
) : AndroidViewModel(application) {

    private val db = LiquidDatabase.getInstance(application)
    val conversationRepository = ConversationRepository(db.conversationDao())
    val preferencesRepository = VoicePreferencesRepository(application)

    val speechRecognizerHelper = SpeechRecognizerHelper(application)
    val textToSpeechHelper = TextToSpeechHelper(application)

    private val _uiState = MutableStateFlow(AssistantUiState())
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    val voiceSettings: StateFlow<VoiceSettings> = preferencesRepository.voiceSettingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, VoiceSettings())

    private var activeGenerationJob: Job? = null
    private var conversationObservationJob: Job? = null

    init {
        // Synchronize TTS settings whenever preferences change
        viewModelScope.launch {
            voiceSettings.collectLatest { settings ->
                textToSpeechHelper.applySettings(
                    voiceName = settings.voiceName,
                    speed = settings.speechSpeed,
                    pitchSemitones = settings.speechPitch
                )
            }
        }

        // Synchronize speaking state with TTS helper
        viewModelScope.launch {
            textToSpeechHelper.isSpeaking.collectLatest { isSpeaking ->
                _uiState.value = _uiState.value.copy(
                    isSpeaking = isSpeaking,
                    speakingMessageId = if (isSpeaking) _uiState.value.speakingMessageId else null
                )
                updateOrbState()
            }
        }

        // Synchronize speech recognizer state and RMS level
        viewModelScope.launch {
            speechRecognizerHelper.soundLevel.collectLatest { rms ->
                if (speechRecognizerHelper.speechState.value is SpeechState.Listening) {
                    _uiState.value = _uiState.value.copy(orbState = OrbState.Listening(rms))
                }
            }
        }

        viewModelScope.launch {
            speechRecognizerHelper.speechState.collectLatest { state ->
                when (state) {
                    is SpeechState.Idle -> {
                        updateOrbState()
                    }
                    is SpeechState.Listening -> {
                        _uiState.value = _uiState.value.copy(
                            orbState = OrbState.Listening(speechRecognizerHelper.soundLevel.value),
                            errorMessage = null
                        )
                    }
                    is SpeechState.Processing -> {
                        _uiState.value = _uiState.value.copy(orbState = OrbState.Thinking)
                    }
                    is SpeechState.Error -> {
                        _uiState.value = _uiState.value.copy(
                            orbState = OrbState.Idle,
                            errorMessage = state.message
                        )
                    }
                }
            }
        }
    }

    private fun updateOrbState() {
        val state = _uiState.value
        val newOrbState = when {
            speechRecognizerHelper.speechState.value is SpeechState.Listening ->
                OrbState.Listening(speechRecognizerHelper.soundLevel.value)
            state.isGenerating ->
                OrbState.Thinking
            state.isSpeaking ->
                OrbState.Speaking(0.7f)
            else ->
                OrbState.Idle
        }
        _uiState.value = _uiState.value.copy(orbState = newOrbState)
    }

    fun startListening(onPermissionRequired: () -> Unit) {
        textToSpeechHelper.stop()
        val tag = voiceSettings.value.voiceLocale
        speechRecognizerHelper.startListening(if (tag.isBlank()) java.util.Locale.getDefault() else java.util.Locale.forLanguageTag(tag)) { query ->
            _uiState.value = _uiState.value.copy(recognizedText = query)
            processUserQuery(query, isVoiceInitiated = true)
        }
    }

    fun stopListening() {
        speechRecognizerHelper.stopListening()
    }

    fun sendTextMessage(query: String) {
        if (query.isBlank()) return
        textToSpeechHelper.stop()
        processUserQuery(query.trim(), isVoiceInitiated = false)
    }

    private fun processUserQuery(query: String, isVoiceInitiated: Boolean) {
        activeGenerationJob?.cancel()
        activeGenerationJob = viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(
                    isGenerating = true,
                    streamingAiResponse = "",
                    errorMessage = null
                )
                updateOrbState()

                // Ensure a conversation exists in the database
                var convId = _uiState.value.currentConversationId
                if (convId == null) {
                    convId = conversationRepository.createConversation(query)
                    loadConversation(convId)
                }

                // Append user message to database
                val currentTitle = _uiState.value.conversationTitle.ifBlank { query.take(30) }
                conversationRepository.saveMessageAndUpdate(
                    conversationId = convId,
                    role = "user",
                    content = query,
                    currentTitle = currentTitle
                )

                // Build context history from current messages
                val contextHistory = _uiState.value.messages.map {
                    ChatMessagePrompt(role = it.role, text = it.content)
                }

                // Stream response from Groq GPT-OSS
                val responseAccumulator = StringBuilder()
                aiRepository.generateResponseStream(
                    prompt = query,
                    history = contextHistory
                ).collect { chunk ->
                    responseAccumulator.append(chunk)
                    _uiState.value = _uiState.value.copy(
                        streamingAiResponse = responseAccumulator.toString()
                    )
                }

                val finalAiResponse = responseAccumulator.toString().trim()
                if (finalAiResponse.isNotEmpty()) {
                    // Save AI response to DB
                    val savedAiMsgId = conversationRepository.saveMessageAndUpdate(
                        conversationId = convId,
                        role = "model",
                        content = finalAiResponse,
                        currentTitle = currentTitle
                    )

                    _uiState.value = _uiState.value.copy(
                        isGenerating = false,
                        streamingAiResponse = "",
                        lastFailedQuery = null
                    )
                    updateOrbState()

                    // Automatically speak if voice initiated or autoSpeak is on
                    if (isVoiceInitiated || voiceSettings.value.autoSpeak) {
                        speakMessage(savedAiMsgId, finalAiResponse)
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isGenerating = false,
                        streamingAiResponse = "",
                        errorMessage = "No response generated. Please try again.",
                        lastFailedQuery = query,
                        lastFailedWasVoice = isVoiceInitiated
                    )
                    updateOrbState()
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isGenerating = false,
                    streamingAiResponse = "",
                    errorMessage = e.localizedMessage ?: "Failed to generate AI response.",
                    lastFailedQuery = query,
                    lastFailedWasVoice = isVoiceInitiated
                )
                updateOrbState()
            }
        }
    }

    fun retryLastQuery() {
        val query = _uiState.value.lastFailedQuery ?: return
        val wasVoice = _uiState.value.lastFailedWasVoice
        _uiState.value = _uiState.value.copy(errorMessage = null)
        processUserQuery(query, isVoiceInitiated = wasVoice)
    }

    fun loadConversation(conversationId: Long) {
        conversationObservationJob?.cancel()
        conversationObservationJob = viewModelScope.launch {
            conversationRepository.getConversation(conversationId).collectLatest { convWithMsgs ->
                if (convWithMsgs != null) {
                    _uiState.value = _uiState.value.copy(
                        currentConversationId = convWithMsgs.conversation.id,
                        conversationTitle = convWithMsgs.conversation.title,
                        messages = convWithMsgs.messages
                    )
                }
            }
        }
    }

    fun startNewChat() {
        textToSpeechHelper.stop()
        conversationObservationJob?.cancel()
        _uiState.value = _uiState.value.copy(
            currentConversationId = null,
            conversationTitle = "New Conversation",
            messages = emptyList(),
            streamingAiResponse = "",
            isGenerating = false,
            errorMessage = null
        )
        updateOrbState()
    }

    fun speakMessage(messageId: Long, text: String) {
        if (_uiState.value.isSpeaking && _uiState.value.speakingMessageId == messageId) {
            stopSpeaking()
            return
        }

        _uiState.value = _uiState.value.copy(speakingMessageId = messageId)
        textToSpeechHelper.speak(text)
    }

    fun stopSpeaking() {
        textToSpeechHelper.stop()
        _uiState.value = _uiState.value.copy(isSpeaking = false, speakingMessageId = null)
        updateOrbState()
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    override fun onCleared() {
        super.onCleared()
        speechRecognizerHelper.destroy()
        textToSpeechHelper.shutdown()
    }
}
