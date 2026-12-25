package com.example.ui.screens

import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlin.math.abs
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.VoiceSettings
import com.example.ui.components.GlassSecondaryButton
import com.example.ui.components.GlassSlider
import com.example.ui.components.GlassSurface
import com.example.ui.components.LiquidPrimaryButton
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LiquidTheme
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.voice.VoiceInfo
import java.util.Locale

@Composable
fun SettingsScreen(
    voiceSettings: VoiceSettings,
    availableVoices: List<VoiceInfo>,
    isSpeakingPreview: Boolean,
    onSelectVoice: (VoiceInfo) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onAutoSpeakChange: (Boolean) -> Unit,
    onPreviewVoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    var voiceQuery by remember { mutableStateOf("") }
    val groqPrefs = LocalContext.current.getSharedPreferences("groq", 0)
    var groqKey by remember { mutableStateOf(groqPrefs.getString("key", "").orEmpty()) }
    var showVoiceDialog by remember { mutableStateOf(false) }
    var localSpeed by remember(voiceSettings.speechSpeed) { mutableFloatStateOf(voiceSettings.speechSpeed) }
    var localPitch by remember(voiceSettings.speechPitch) { mutableFloatStateOf(voiceSettings.speechPitch) }

    val currentVoiceDisplayName = remember(voiceSettings.voiceName, availableVoices) {
        if (voiceSettings.voiceName.isBlank()) {
            "System Default Voice"
        } else {
            availableVoices.find { it.name == voiceSettings.voiceName }?.displayName
                ?: "Custom Voice (${voiceSettings.voiceName.takeLast(10)})"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Screen Header
        Text(
            text = "Voice Settings",
            style = TextStyle(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = LiquidTheme.glass.textPrimary
            )
        )
        Text(
            text = "Fine-tune speech synthesis, speed, and pitch.",
            style = TextStyle(
                fontFamily = InterFamily,
                fontSize = 13.sp,
                color = LiquidTheme.glass.textSecondary
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // SECTION 1: Voice Selection
        OutlinedTextField(
            value = groqKey,
            onValueChange = { groqKey = it; groqPrefs.edit().putString("key", it.trim()).apply() },
            label = { Text("Groq API Key") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        SettingsSectionCard(
            title = "Text-to-Speech Voice",
            icon = Icons.Default.RecordVoiceOver
        ) {
            Column {
                Text(
                    text = "Selected Voice",
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = LiquidTheme.glass.textPrimary
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = currentVoiceDisplayName,
                    style = TextStyle(
                        fontFamily = InterFamily,
                        fontSize = 13.sp,
                        color = ElectricCyan
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidPrimaryButton(
                        text = if (isSpeakingPreview) "Stop Preview" else "Test Voice",
                        icon = if (isSpeakingPreview) Icons.Default.Stop else Icons.Default.PlayArrow,
                        onClick = onPreviewVoice,
                        modifier = Modifier.weight(1f),
                        testTag = "preview_voice_button"
                    )

                    GlassSecondaryButton(
                        text = "Change Voice",
                        onClick = { showVoiceDialog = true },
                        modifier = Modifier.weight(1f),
                        testTag = "change_voice_button"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // SECTION 2: Speech Speed
        SettingsSectionCard(
            title = "Speech Speed",
            icon = Icons.Default.Speed
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Playback Rate",
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = LiquidTheme.glass.textPrimary
                        )
                    )
                    Text(
                        text = "%.2fx".format(localSpeed),
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = ElectricCyan
                        )
                    )
                }

                GlassSlider(
                    value = localSpeed,
                    onValueChange = { localSpeed = it },
                    onValueChangeFinished = { onSpeedChange(localSpeed) },
                    valueRange = 0.75f..1.5f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("speed_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PresetChip(label = "0.8x Slow", isSelected = abs(localSpeed - 0.8f) < 0.05f) {
                        localSpeed = 0.8f
                        onSpeedChange(0.8f)
                    }
                    PresetChip(label = "1.0x Normal", isSelected = abs(localSpeed - 1.0f) < 0.05f) {
                        localSpeed = 1.0f
                        onSpeedChange(1.0f)
                    }
                    PresetChip(label = "1.25x Fast", isSelected = abs(localSpeed - 1.25f) < 0.05f) {
                        localSpeed = 1.25f
                        onSpeedChange(1.25f)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // SECTION 3: Speech Pitch
        SettingsSectionCard(
            title = "Speech Pitch",
            icon = Icons.Default.GraphicEq
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tone Semitones",
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = LiquidTheme.glass.textPrimary
                        )
                    )
                    val sign = if (localPitch > 0) "+" else ""
                    Text(
                        text = "$sign%.1f semitones".format(localPitch),
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = ElectricCyan
                        )
                    )
                }

                GlassSlider(
                    value = localPitch,
                    onValueChange = { localPitch = it },
                    onValueChangeFinished = { onPitchChange(localPitch) },
                    valueRange = -6.0f..6.0f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pitch_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PresetChip(label = "-3.0 Lower", isSelected = abs(localPitch - (-3.0f)) < 0.2f) {
                        localPitch = -3.0f
                        onPitchChange(-3.0f)
                    }
                    PresetChip(label = "0.0 Natural", isSelected = abs(localPitch - 0.0f) < 0.2f) {
                        localPitch = 0.0f
                        onPitchChange(0.0f)
                    }
                    PresetChip(label = "+3.0 Higher", isSelected = abs(localPitch - 3.0f) < 0.2f) {
                        localPitch = 3.0f
                        onPitchChange(3.0f)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // SECTION 4: Auto-Speak Toggle
        GlassSurface(
            shape = RoundedCornerShape(20.dp),
            backgroundColor = LiquidTheme.glass.glassFillElevated,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(LiquidTheme.glass.glassFillSubtle)
                            .border(1.dp, LiquidTheme.glass.specularRimBrush, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Auto-Speak Responses",
                            style = TextStyle(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.5.sp,
                                color = LiquidTheme.glass.textPrimary
                            )
                        )
                        Text(
                            text = "Read AI answers aloud automatically",
                            style = TextStyle(
                                fontFamily = InterFamily,
                                fontSize = 12.sp,
                                color = LiquidTheme.glass.textSecondary
                            )
                        )
                    }
                }

                Switch(
                    checked = voiceSettings.autoSpeak,
                    onCheckedChange = onAutoSpeakChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = ElectricCyan,
                        uncheckedThumbColor = LiquidTheme.glass.textSecondary,
                        uncheckedTrackColor = LiquidTheme.glass.glassFillSubtle
                    ),
                    modifier = Modifier.testTag("auto_speak_switch")
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Engine Information Card
        GlassSurface(
            shape = RoundedCornerShape(20.dp),
            backgroundColor = LiquidTheme.glass.glassFillSubtle,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = AuroraViolet,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Powered by Google Groq GPT-OSS",
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = LiquidTheme.glass.textPrimary
                        )
                    )
                    Text(
                        text = "Groq AI • Room Local Cache",
                        style = TextStyle(
                            fontFamily = InterFamily,
                            fontSize = 11.sp,
                            color = LiquidTheme.glass.textSecondary
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(140.dp)) // Clearance for bottom dock
    }

    // Voice Selection Modal Dialog
    if (showVoiceDialog) {
        AlertDialog(
            onDismissRequest = { showVoiceDialog = false },
            title = {
                Text(
                    text = "Select Device Voice",
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                )
            },
            text = {
                if (availableVoices.isEmpty()) {
                    Text(
                        text = "No additional device voices found. System default voice will be used.",
                        style = TextStyle(fontFamily = InterFamily, fontSize = 13.sp)
                    )
                } else {
                    Column {
                        OutlinedTextField(value = voiceQuery, onValueChange = { voiceQuery = it }, label = { Text("Search voice") }, singleLine = true)
                        LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(availableVoices
                                .filter { "${it.displayName} ${it.locale.getDisplayName(java.util.Locale.ENGLISH)}".contains(voiceQuery.trim(), ignoreCase = true) }
                                .sortedBy { when (it.locale.language) { "hi" -> 0; "gu" -> 1; else -> if (it.locale.country == "IN") 2 else 3 } }) { voice ->
                            val isSelected = voice.name == voiceSettings.voiceName
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) ElectricCyan.copy(alpha = 0.15f) else Color.Transparent)
                                    .clickable {
                                        onSelectVoice(voice)
                                        showVoiceDialog = false
                                        onPreviewVoice()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = voice.displayName,
                                        style = TextStyle(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 13.sp,
                                            color = LiquidTheme.glass.textPrimary
                                        )
                                    )
                                    Text(
                                        text = "${voice.locale.displayLanguage} • Quality: ${voice.quality}",
                                        style = TextStyle(
                                            fontFamily = InterFamily,
                                            fontSize = 11.sp,
                                            color = LiquidTheme.glass.textSecondary
                                        )
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVoiceDialog = false }) {
                    Text("Close", color = ElectricCyan)
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    GlassSurface(
        shape = RoundedCornerShape(22.dp),
        backgroundColor = LiquidTheme.glass.glassFillElevated,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(LiquidTheme.glass.glassFillSubtle)
                        .border(1.dp, LiquidTheme.glass.specularRimBrush, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = LiquidTheme.glass.textPrimary
                    )
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (isSelected) ElectricCyan.copy(alpha = 0.2f) else LiquidTheme.glass.glassFillSubtle
            )
            .border(
                width = 1.dp,
                color = if (isSelected) ElectricCyan else Color.White.copy(alpha = 0.15f),
                shape = CircleShape
            )
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = ripple(color = ElectricCyan),
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = InterFamily,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 11.5.sp,
                color = if (isSelected) ElectricCyan else LiquidTheme.glass.textPrimary
            )
        )
    }
}
