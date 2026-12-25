package com.example.ui.screens

import androidx.compose.ui.unit.Density
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassInputField
import com.example.ui.components.GlassSurface
import com.example.ui.components.LiquidAIOrb
import com.example.ui.components.OrbState
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LavenderPrismatic
import com.example.ui.theme.LiquidTheme
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.PolarBlue
import com.example.viewmodel.AssistantUiState
import com.example.voice.SpeechState

private val QUICK_PROMPTS = listOf(
    "What is artificial intelligence?",
    "Explain quantum computing simply",
    "Give me 3 productivity habits",
    "Write a quick Python hello world",
    "Tell me an interesting science fact"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: AssistantUiState,
    speechState: SpeechState,
    onMicClick: () -> Unit,
    onStopListening: () -> Unit,
    onSendMessage: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onNavigateToLive: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onDismissError: () -> Unit,
    onRetryClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var textInput by remember { mutableStateOf("") }
    val isListening = speechState is SpeechState.Listening

    Column(
        verticalArrangement = ControlsAtBottom,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(ElectricCyan, AuroraViolet))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Liquid AI logo",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Liquid AI",
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = LiquidTheme.glass.textPrimary
                        )
                    )
                    Text(
                        text = "Voice Assistant",
                        style = TextStyle(
                            fontFamily = InterFamily,
                            fontSize = 11.sp,
                            color = LiquidTheme.glass.textSecondary
                        )
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassIconButton(
                    icon = Icons.Default.History,
                    onClick = onNavigateToHistory,
                    contentDescription = "History",
                    size = 40.dp,
                    testTag = "home_history_button"
                )
                GlassIconButton(
                    icon = Icons.Default.Settings,
                    onClick = onNavigateToSettings,
                    contentDescription = "Settings",
                    size = 40.dp,
                    testTag = "home_settings_button"
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Heading & Subtitle
        Text(
            text = "How can I help you?",
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                textAlign = TextAlign.Center,
                color = LiquidTheme.glass.textPrimary
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Your personal AI companion.",
            style = TextStyle(
                fontFamily = InterFamily,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                color = LiquidTheme.glass.textSecondary
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Dynamic Liquid AI Orb
        Box(
            modifier = Modifier
                .size(220.dp)
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        if (isListening) onStopListening() else onMicClick()
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            LiquidAIOrb(
                state = uiState.orbState,
                size = 220.dp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Status Indicator Pill
        val statusText = when {
            isListening -> "Listening to your voice..."
            uiState.isGenerating -> "Liquid AI is thinking..."
            uiState.isSpeaking -> "Speaking response..."
            else -> "Tap microphone or type to ask"
        }

        GlassSurface(
            shape = CircleShape,
            backgroundColor = LiquidTheme.glass.glassFillSubtle,
            borderWidth = 1.dp,
            elevation = 0.dp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isListening -> ElectricCyan
                                uiState.isGenerating -> LavenderPrismatic
                                uiState.isSpeaking -> PolarBlue
                                else -> ElectricCyan.copy(alpha = 0.6f)
                            }
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = statusText,
                    style = TextStyle(
                        fontFamily = InterFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = LiquidTheme.glass.textPrimary
                    )
                )

                if (uiState.isSpeaking) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Stop",
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan
                        ),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onStopSpeaking)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Error message banner if present
        AnimatedVisibility(
            visible = uiState.errorMessage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            uiState.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(12.dp))
                GlassSurface(
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = Color(0x33FF6B6B),
                    borderBrush = Brush.linearGradient(listOf(Color(0xFFFF6B6B), AuroraViolet)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            text = error,
                            style = TextStyle(
                                fontFamily = InterFamily,
                                fontSize = 12.5.sp,
                                color = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (uiState.lastFailedQuery != null) {
                                Text(
                                    text = "Retry",
                                    style = TextStyle(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ElectricCyan
                                    ),
                                    modifier = Modifier
                                        .clickable(onClick = onRetryClick)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = "Dismiss",
                                style = TextStyle(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.8f)
                                ),
                                modifier = Modifier
                                    .clickable(onClick = onDismissError)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Live AI Response Snippet (if conversation active)
        if (uiState.messages.isNotEmpty() || uiState.streamingAiResponse.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            GlassSurface(
                shape = RoundedCornerShape(20.dp),
                backgroundColor = LiquidTheme.glass.glassFillElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateToLive)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Latest Answer",
                            style = TextStyle(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = ElectricCyan
                            )
                        )
                        Text(
                            text = "Open Chat →",
                            style = TextStyle(
                                fontFamily = PlusJakartaSansFamily,
                                fontSize = 11.sp,
                                color = LiquidTheme.glass.textSecondary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    val displayText = if (uiState.streamingAiResponse.isNotBlank()) {
                        uiState.streamingAiResponse
                    } else {
                        uiState.messages.lastOrNull { it.role == "model" }?.content
                            ?: uiState.messages.lastOrNull()?.content
                            ?: "Tap to continue discussion"
                    }
                    Text(
                        text = displayText,
                        maxLines = 3,
                        style = TextStyle(
                            fontFamily = InterFamily,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                            color = LiquidTheme.glass.textPrimary
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Spacer(modifier = Modifier.height(4.dp))

        // Bottom Controls Row: Mic FAB + Text Input + Send
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Main Microphone Glass FAB
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .testTag("home_mic_button")
                    .shadow(
                        elevation = if (isListening) 16.dp else 8.dp,
                        shape = CircleShape,
                        spotColor = if (isListening) ElectricCyan else AuroraViolet
                    )
                    .clip(CircleShape)
                    .background(
                        if (isListening) {
                            Brush.linearGradient(listOf(Color(0xFFFF4B4B), AuroraViolet))
                        } else {
                            Brush.linearGradient(listOf(ElectricCyan, AuroraViolet))
                        }
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.6f), Color.Transparent)
                        ),
                        shape = CircleShape
                    )
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = ripple(color = Color.White),
                        onClick = {
                            if (isListening) onStopListening() else onMicClick()
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = if (isListening) "Stop listening" else "Start voice input",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Text Input Field
            GlassInputField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = "Type your question...",
                onSend = {
                    if (textInput.isNotBlank()) {
                        val q = textInput
                        textInput = ""
                        onSendMessage(q)
                        onNavigateToLive()
                    }
                },
                modifier = Modifier.weight(1f),
                trailingIcon = {
                    if (textInput.isNotBlank()) {
                        GlassIconButton(
                            icon = Icons.AutoMirrored.Filled.Send,
                            onClick = {
                                val q = textInput
                                textInput = ""
                                onSendMessage(q)
                                onNavigateToLive()
                            },
                            contentDescription = "Send message",
                            tint = ElectricCyan,
                            size = 36.dp,
                            testTag = "home_send_button"
                        )
                    }
                },
                testTag = "home_text_input"
            )
        }

        Spacer(modifier = Modifier.height(140.dp)) // Generous clearance for floating bottom dock
    }
}

/** Puts spare height above the question bar, so it sits just over the bottom dock. */
private object ControlsAtBottom : Arrangement.Vertical {
    override fun Density.arrange(totalSize: Int, sizes: IntArray, outPositions: IntArray) {
        val extra = (totalSize - sizes.sum()).coerceAtLeast(0)
        var y = 0
        for (i in sizes.indices) {
            if (i == sizes.size - 2) y += extra
            outPositions[i] = y
            y += sizes[i]
        }
    }
}
