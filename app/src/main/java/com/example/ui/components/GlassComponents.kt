package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LavenderPrismatic
import com.example.ui.theme.LiquidTheme
import com.example.ui.theme.PlusJakartaSansFamily

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    backgroundColor: Color = LiquidTheme.glass.glassFill,
    borderBrush: Brush = LiquidTheme.glass.specularRimBrush,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 4.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.35f),
                spotColor = ElectricCyan.copy(alpha = 0.12f)
            )
            .clip(shape)
            .background(backgroundColor)
            .border(width = borderWidth, brush = borderBrush, shape = shape)
    ) {
        // Internal liquid gloss top-wash
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.07f),
                            Color.Transparent
                        )
                    )
                )
        )
        content()
    }
}

@Composable
fun LiquidPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String = "primary_button"
) {
    val alpha = if (enabled) 1f else 0.5f

    Box(
        modifier = modifier
            .testTag(testTag)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        ElectricCyan.copy(alpha = alpha),
                        AuroraViolet.copy(alpha = alpha)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent)
                ),
                shape = CircleShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White),
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            )
        }
    }
}

@Composable
fun GlassSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String = "secondary_button"
) {
    Box(
        modifier = modifier
            .testTag(testTag)
            .clip(CircleShape)
            .background(LiquidTheme.glass.glassFillElevated)
            .border(
                width = 1.dp,
                brush = LiquidTheme.glass.specularRimBrush,
                shape = CircleShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = ElectricCyan),
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = LiquidTheme.glass.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = LiquidTheme.glass.textPrimary
                )
            )
        }
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = LiquidTheme.glass.textPrimary,
    backgroundColor: Color = LiquidTheme.glass.glassFill,
    borderBrush: Brush = LiquidTheme.glass.specularRimBrush,
    size: Dp = 48.dp,
    testTag: String = "icon_button"
) {
    Box(
        modifier = modifier
            .size(size)
            .testTag(testTag)
            .clip(CircleShape)
            .background(backgroundColor)
            .border(width = 1.dp, brush = borderBrush, shape = CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = ElectricCyan),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun GlassInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSend: (() -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    testTag: String = "glass_input_field"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val borderBrush = if (isFocused) {
        Brush.linearGradient(listOf(ElectricCyan, AuroraViolet))
    } else {
        LiquidTheme.glass.specularRimBrush
    }

    val borderWidth = if (isFocused) 1.5.dp else 1.dp

    Box(
        modifier = modifier
            .testTag(testTag)
            .clip(CircleShape)
            .background(LiquidTheme.glass.glassFillSubtle)
            .border(width = borderWidth, brush = borderBrush, shape = CircleShape)
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = TextStyle(
                            fontFamily = InterFamily,
                            fontSize = 14.sp,
                            color = LiquidTheme.glass.textSecondary.copy(alpha = 0.6f)
                        )
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        fontFamily = InterFamily,
                        fontSize = 14.sp,
                        color = LiquidTheme.glass.textPrimary
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(ElectricCyan),
                    interactionSource = interactionSource,
                    keyboardOptions = KeyboardOptions.Default,
                    keyboardActions = KeyboardActions(onSend = { onSend?.invoke() })
                )
            }

            if (value.isNotEmpty()) {
                IconButton(
                    onClick = { onValueChange("") },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear text",
                        tint = LiquidTheme.glass.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            trailingIcon?.invoke()
        }
    }
}

data class NavigationDockItem(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun GlassNavigationDock(
    items: List<NavigationDockItem>,
    selectedRoute: String,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassSurface(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth(),
            shape = CircleShape,
            backgroundColor = LiquidTheme.glass.glassFillElevated,
            borderWidth = 1.dp,
            elevation = 16.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = selectedRoute == item.route
                    val animatedAlpha by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0.65f,
                        animationSpec = tween(250),
                        label = "DockAlpha"
                    )
                    val animatedColor by animateColorAsState(
                        targetValue = if (isSelected) ElectricCyan else LiquidTheme.glass.textPrimary,
                        label = "DockColor"
                    )

                    Box(
                        modifier = Modifier
                            .testTag(item.testTag)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) Color.White.copy(alpha = 0.12f) else Color.Transparent
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = ElectricCyan, bounded = true),
                                onClick = { onItemSelected(item.route) }
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = animatedColor.copy(alpha = animatedAlpha),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.title,
                                style = TextStyle(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.5.sp,
                                    color = animatedColor.copy(alpha = animatedAlpha)
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlassMessageBubble(
    role: String,
    content: String,
    timestamp: Long,
    isSpeakingThis: Boolean = false,
    onSpeakClick: (() -> Unit)? = null,
    onCopyClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isUser = role == "user"
    val timeFormatted = remember(timestamp) {
        val date = java.util.Date(timestamp)
        val format = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
        format.format(date)
    }

    val alignment = if (isUser) Alignment.End else Alignment.Start
    val shape = if (isUser) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 20.dp)
    }

    val bubbleBackground = if (isUser) {
        AuroraViolet.copy(alpha = 0.22f)
    } else {
        LiquidTheme.glass.glassFillElevated
    }

    val borderBrush = if (isUser) {
        Brush.linearGradient(
            listOf(
                LavenderPrismatic.copy(alpha = 0.6f),
                AuroraViolet.copy(alpha = 0.25f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.5f),
                ElectricCyan.copy(alpha = 0.35f),
                Color.Transparent
            )
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .clip(shape)
                .background(bubbleBackground)
                .border(width = 1.dp, brush = borderBrush, shape = shape)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column {
                Text(
                    text = content,
                    style = TextStyle(
                        fontFamily = InterFamily,
                        fontSize = 14.5.sp,
                        lineHeight = 21.sp,
                        color = LiquidTheme.glass.textPrimary
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = timeFormatted,
                        style = TextStyle(
                            fontFamily = InterFamily,
                            fontSize = 10.sp,
                            color = LiquidTheme.glass.textSecondary.copy(alpha = 0.6f)
                        )
                    )

                    if (!isUser) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (onCopyClick != null) {
                                IconButton(
                                    onClick = onCopyClick,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy message",
                                        tint = LiquidTheme.glass.textSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            if (onSpeakClick != null) {
                                IconButton(
                                    onClick = onSpeakClick,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSpeakingThis) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = if (isSpeakingThis) "Stop speaking" else "Read aloud",
                                        tint = if (isSpeakingThis) ElectricCyan else LiquidTheme.glass.textSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    modifier: Modifier = Modifier,
    onValueChangeFinished: (() -> Unit)? = null
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier,
        colors = SliderDefaults.colors(
            thumbColor = ElectricCyan,
            activeTrackColor = ElectricCyan,
            inactiveTrackColor = LiquidTheme.glass.glassFillSubtle
        )
    )
}
