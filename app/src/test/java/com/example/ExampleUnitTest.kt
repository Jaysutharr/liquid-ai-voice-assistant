package com.example

import com.example.data.local.ConversationEntity
import com.example.data.local.MessageEntity
import com.example.ai.ChatMessagePrompt
import com.example.data.preferences.VoiceSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testConversationEntityCreation() {
        val now = System.currentTimeMillis()
        val conv = ConversationEntity(
            id = 1,
            title = "Quantum Physics",
            createdAt = now,
            updatedAt = now
        )
        assertEquals(1L, conv.id)
        assertEquals("Quantum Physics", conv.title)
        assertTrue(conv.createdAt > 0)
    }

    @Test
    fun testMessageEntityRoles() {
        val msgUser = MessageEntity(
            id = 10,
            conversationId = 1,
            role = "user",
            content = "Explain gravity"
        )
        val msgModel = MessageEntity(
            id = 11,
            conversationId = 1,
            role = "model",
            content = "Gravity is a fundamental interaction."
        )

        assertEquals("user", msgUser.role)
        assertEquals("model", msgModel.role)
        assertEquals(1L, msgUser.conversationId)
    }

    @Test
    fun testVoiceSettingsDefaults() {
        val settings = VoiceSettings()
        assertEquals(1.0f, settings.speechSpeed, 0.001f)
        assertEquals(0.0f, settings.speechPitch, 0.001f)
        assertTrue(settings.autoSpeak)
    }

    @Test
    fun testVoiceAssistantViewModelConstructor() {
        val constructor = com.example.viewmodel.VoiceAssistantViewModel::class.java.getConstructor(android.app.Application::class.java)
        org.junit.Assert.assertNotNull(constructor)
    }

    @Test
    fun testAssistantUiStateRetryFields() {
        val state = com.example.viewmodel.AssistantUiState(
            lastFailedQuery = "Explain gravity",
            lastFailedWasVoice = true,
            errorMessage = "Model is currently overloaded."
        )
        assertEquals("Explain gravity", state.lastFailedQuery)
        assertTrue(state.lastFailedWasVoice)
        assertEquals("Model is currently overloaded.", state.errorMessage)
    }
}
