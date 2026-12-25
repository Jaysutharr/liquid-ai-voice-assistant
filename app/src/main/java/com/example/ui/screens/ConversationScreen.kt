package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassInputField
import com.example.ui.components.GlassMessageBubble
import com.example.ui.components.GlassSurface
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LavenderPrismatic
import com.example.ui.theme.LiquidTheme
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.viewmodel.AssistantUiState
import com.example.voice.SpeechState

@Composable
fun ConversationScreen(
    uiState: AssistantUiState,
    speechState: SpeechState,
    onBackClick: () -> Unit,
    onNewChatClick: () -> Unit,
    onSendMessage: (String) -> Unit,
    onMicClick: () -> Unit,
    onStopListening: () -> Unit,
    onSpeakMessage: (Long, String) -> Unit,
    onStopSpeaking: () -> Unit,
    onDismissError: () -> Unit,
    onRetryClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val isListening = speechState is SpeechState.Listening

    // Handle system back navigation
    BackHandler {
        onBackClick()
    }

    // Auto-scroll when messages or streaming text updates
    LaunchedEffect(uiState.messages.size, uiState.streamingAiResponse) {
        val totalCount = uiState.messages.size + if (uiState.isGenerating || uiState.streamingAiResponse.isNotBlank()) 1 else 0
        if (totalCount > 0) {
            listState.animateScrollToItem(totalCount - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Conversation Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                GlassIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onClick = onBackClick,
                    contentDescription = "Back",
                    size = 40.dp,
                    testTag = "conv_back_button"
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = uiState.conversationTitle.ifBlank { "Live Conversation" },
                        maxLines = 1,
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = LiquidTheme.glass.textPrimary
                        )
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ElectricCyan)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Groq GPT-OSS • Real-time",
                            style = TextStyle(
                                fontFamily = InterFamily,
                                fontSize = 11.sp,
                                color = LiquidTheme.glass.textSecondary
                            )
                        )
                    }
                }
            }

            GlassIconButton(
                icon = Icons.Default.Add,
                onClick = onNewChatClick,
                contentDescription = "New Conversation",
                size = 40.dp,
                testTag = "conv_new_chat_button"
            )
        }

        // Error message banner
        AnimatedVisibility(
            visible = uiState.errorMessage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            uiState.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(6.dp))
                GlassSurface(
                    shape = RoundedCornerShape(14.dp),
                    backgroundColor = Color(0x33FF6B6B),
                    borderBrush = Brush.linearGradient(listOf(Color(0xFFFF6B6B), AuroraViolet)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = error,
                            style = TextStyle(
                                fontFamily = InterFamily,
                                fontSize = 12.sp,
                                color = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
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
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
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
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Messages List
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (uiState.messages.isEmpty() && !uiState.isGenerating && uiState.streamingAiResponse.isBlank()) {
                // Empty conversation view
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(LiquidTheme.glass.glassFillElevated)
                            .border(1.dp, LiquidTheme.glass.specularRimBrush, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Start a Conversation",
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = LiquidTheme.glass.textPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ask any question, brainstorm ideas, debug code, or speak naturally. Liquid AI answers and reads aloud.",
                        style = TextStyle(
                            fontFamily = InterFamily,
                            fontSize = 13.sp,
                            color = LiquidTheme.glass.textSecondary
                        ),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = uiState.messages,
                        key = { it.id }
                    ) { msg ->
                        GlassMessageBubble(
                            role = msg.role,
                            content = msg.content,
                            timestamp = msg.timestamp,
                            isSpeakingThis = uiState.isSpeaking && uiState.speakingMessageId == msg.id,
                            onSpeakClick = if (msg.role == "model") {
                                { onSpeakMessage(msg.id, msg.content) }
                            } else null,
                            onCopyClick = if (msg.role == "model") {
                                {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Liquid AI", msg.content))
                                    Toast.makeText(context, "Copied response to clipboard", Toast.LENGTH_SHORT).show()
                                }
                            } else null
                        )
                    }

                    // Active Streaming or Generating Bubble
                    if (uiState.isGenerating || uiState.streamingAiResponse.isNotBlank()) {
                        item(key = "streaming_response") {
                            GlassSurface(
                                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 20.dp),
                                backgroundColor = LiquidTheme.glass.glassFillElevated,
                                borderBrush = Brush.linearGradient(
                                    listOf(ElectricCyan, LavenderPrismatic)
                                ),
                                modifier = Modifier.fillMaxWidth(0.88f)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 2.dp,
                                            color = ElectricCyan
                                        )
                                        Text(
                                            text = if (uiState.streamingAiResponse.isBlank()) "Liquid AI is thinking..." else "Generating...",
                                            style = TextStyle(
                                                fontFamily = PlusJakartaSansFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp,
                                                color = ElectricCyan
                                            )
                                        )
                                    }

                                    if (uiState.streamingAiResponse.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = uiState.streamingAiResponse,
                                            style = TextStyle(
                                                fontFamily = InterFamily,
                                                fontSize = 14.5.sp,
                                                lineHeight = 21.sp,
                                                color = LiquidTheme.glass.textPrimary
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Bottom Input Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 96.dp), // Clear bottom dock
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Microphone Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("conv_mic_button")
                    .clip(CircleShape)
                    .background(
                        if (isListening) {
                            Brush.linearGradient(listOf(Color(0xFFFF4B4B), AuroraViolet))
                        } else {
                            SolidColor(LiquidTheme.glass.glassFillElevated)
                        }
                    )
                    .border(1.dp, LiquidTheme.glass.specularRimBrush, CircleShape)
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = ripple(color = ElectricCyan),
                        onClick = {
                            if (isListening) onStopListening() else onMicClick()
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = if (isListening) "Stop listening" else "Start speech input",
                    tint = if (isListening) Color.White else ElectricCyan,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Input Text Field
            GlassInputField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = "Message Liquid AI...",
                onSend = {
                    if (inputText.isNotBlank() && !uiState.isGenerating) {
                        val text = inputText
                        inputText = ""
                        onSendMessage(text)
                    }
                },
                modifier = Modifier.weight(1f),
                trailingIcon = {
                    if (inputText.isNotBlank()) {
                        GlassIconButton(
                            icon = Icons.AutoMirrored.Filled.Send,
                            onClick = {
                                if (inputText.isNotBlank() && !uiState.isGenerating) {
                                    val text = inputText
                                    inputText = ""
                                    onSendMessage(text)
                                }
                            },
                            contentDescription = "Send message",
                            tint = ElectricCyan,
                            size = 36.dp,
                            testTag = "conv_send_button"
                        )
                    }
                },
                testTag = "conv_text_input"
            )
        }
    }
}
