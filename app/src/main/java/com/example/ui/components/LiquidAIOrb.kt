package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LavenderPrismatic
import com.example.ui.theme.PolarBlue
import kotlin.math.cos
import kotlin.math.sin

sealed interface OrbState {
    data object Idle : OrbState
    data class Listening(val audioRms: Float = 0f) : OrbState
    data object Thinking : OrbState
    data class Speaking(val amplitude: Float = 0.5f) : OrbState
}

@Composable
fun LiquidAIOrb(
    state: OrbState,
    modifier: Modifier = Modifier,
    size: Dp = 220.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "OrbTransitions")

    // Breathing scale animation (Idle & Speaking)
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BreathingScale"
    )

    // Continuous rotation for internal caustics and thinking state
    val rotationDegrees by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (state is OrbState.Thinking) 1600 else 6000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "OrbRotation"
    )

    // Fluid pulse for thinking/speaking states
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "PulsePhase"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseRadius = (this.size.minDimension / 2.3f)

            when (state) {
                is OrbState.Idle -> {
                    val currentRadius = baseRadius * breathingScale
                    drawAmbientCausticAura(center, currentRadius * 1.35f, ElectricCyan, AuroraViolet, 0.25f)
                    drawLiquidOrbCore(center, currentRadius, rotationDegrees)
                    drawSpecularHighlights(center, currentRadius)
                }

                is OrbState.Listening -> {
                    // Audio-reactive expansion
                    val reactiveBoost = (state.audioRms.coerceIn(0f, 1f) * 0.25f)
                    val currentRadius = baseRadius * (1.0f + reactiveBoost)

                    // Draw acoustic shockwaves
                    for (i in 1..3) {
                        val waveRadius = currentRadius * (1.1f + (i * 0.16f) + reactiveBoost)
                        val alpha = (0.35f / i) * (0.6f + reactiveBoost)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(ElectricCyan.copy(alpha = alpha), Color.Transparent),
                                center = center,
                                radius = waveRadius
                            ),
                            radius = waveRadius,
                            center = center
                        )
                        drawCircle(
                            color = ElectricCyan.copy(alpha = (0.5f / i)),
                            radius = waveRadius,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    drawAmbientCausticAura(center, currentRadius * 1.4f, ElectricCyan, PolarBlue, 0.45f)
                    drawLiquidOrbCore(center, currentRadius, rotationDegrees * 1.5f)
                    drawSpecularHighlights(center, currentRadius)
                }

                is OrbState.Thinking -> {
                    val currentRadius = baseRadius * (0.97f + (sin(pulsePhase * Math.PI.toFloat()) * 0.06f))
                    drawAmbientCausticAura(center, currentRadius * 1.45f, AuroraViolet, LavenderPrismatic, 0.4f)

                    // Draw rotating gyroscopic thinking rings
                    for (ringIdx in 0..2) {
                        val angle = Math.toRadians((rotationDegrees * (ringIdx + 1) * 1.2).toDouble())
                        val offsetX = (cos(angle) * currentRadius * 0.35f).toFloat()
                        val offsetY = (sin(angle) * currentRadius * 0.35f).toFloat()
                        drawCircle(
                            color = if (ringIdx % 2 == 0) ElectricCyan.copy(alpha = 0.4f) else LavenderPrismatic.copy(alpha = 0.4f),
                            radius = currentRadius * (0.65f + ringIdx * 0.15f),
                            center = center + Offset(offsetX, offsetY),
                            style = Stroke(width = (2.5f - ringIdx * 0.5f).dp.toPx())
                        )
                    }

                    drawLiquidOrbCore(center, currentRadius, rotationDegrees * 2.2f)
                    drawSpecularHighlights(center, currentRadius)
                }

                is OrbState.Speaking -> {
                    // Pulsating resonance aura while speaking
                    val speakRhythm = (sin(pulsePhase * 2 * Math.PI.toFloat()) * 0.08f)
                    val currentRadius = baseRadius * (1.02f + speakRhythm)

                    drawAmbientCausticAura(center, currentRadius * 1.5f, PolarBlue, AuroraViolet, 0.5f)

                    // Speaking resonant halo
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                ElectricCyan.copy(alpha = 0.45f),
                                AuroraViolet.copy(alpha = 0.2f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = currentRadius * 1.4f
                        ),
                        radius = currentRadius * 1.4f,
                        center = center
                    )

                    drawLiquidOrbCore(center, currentRadius, rotationDegrees * 1.2f)
                    drawSpecularHighlights(center, currentRadius)
                }
            }
        }
    }
}

private fun DrawScope.drawAmbientCausticAura(
    center: Offset,
    auraRadius: Float,
    color1: Color,
    color2: Color,
    maxAlpha: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                color1.copy(alpha = maxAlpha),
                color2.copy(alpha = maxAlpha * 0.5f),
                Color.Transparent
            ),
            center = center,
            radius = auraRadius
        ),
        radius = auraRadius,
        center = center,
        blendMode = BlendMode.Screen
    )
}

private fun DrawScope.drawLiquidOrbCore(
    center: Offset,
    radius: Float,
    rotation: Float
) {
    // 1. Deep midnight fluid ground
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF131835),
                Color(0xFF090D20),
                Color(0xFF04060E)
            ),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )

    // 2. Rotating multi-spectral iridescent gradient
    val rad = Math.toRadians(rotation.toDouble())
    val gradStart = center + Offset((cos(rad) * radius * 0.8f).toFloat(), (sin(rad) * radius * 0.8f).toFloat())
    val gradEnd = center - Offset((cos(rad) * radius * 0.8f).toFloat(), (sin(rad) * radius * 0.8f).toFloat())

    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(
                ElectricCyan.copy(alpha = 0.85f),
                AuroraViolet.copy(alpha = 0.80f),
                LavenderPrismatic.copy(alpha = 0.75f),
                PolarBlue.copy(alpha = 0.80f)
            ),
            start = gradStart,
            end = gradEnd
        ),
        radius = radius * 0.94f,
        center = center,
        blendMode = BlendMode.Plus
    )

    // 3. Central luminous plasma focal spot
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.95f),
                ElectricCyan.copy(alpha = 0.7f),
                AuroraViolet.copy(alpha = 0.3f),
                Color.Transparent
            ),
            center = center + Offset(-radius * 0.15f, -radius * 0.18f),
            radius = radius * 0.6f
        ),
        radius = radius * 0.65f,
        center = center + Offset(-radius * 0.15f, -radius * 0.18f),
        blendMode = BlendMode.Screen
    )
}

private fun DrawScope.drawSpecularHighlights(
    center: Offset,
    radius: Float
) {
    // Outer crystalline glass refractive rim
    drawCircle(
        brush = Brush.sweepGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.85f),
                ElectricCyan.copy(alpha = 0.75f),
                AuroraViolet.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.15f),
                PolarBlue.copy(alpha = 0.65f),
                Color.White.copy(alpha = 0.85f)
            ),
            center = center
        ),
        radius = radius,
        center = center,
        style = Stroke(width = 1.8.dp.toPx())
    )

    // Primary specular crescent reflection (top-left)
    val highlightCenter = center + Offset(-radius * 0.38f, -radius * 0.38f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.92f),
                Color.White.copy(alpha = 0.35f),
                Color.Transparent
            ),
            center = highlightCenter,
            radius = radius * 0.38f
        ),
        radius = radius * 0.38f,
        center = highlightCenter
    )

    // Secondary subtle rim bounce reflection (bottom-right)
    val bounceCenter = center + Offset(radius * 0.35f, radius * 0.35f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                AuroraViolet.copy(alpha = 0.45f),
                LavenderPrismatic.copy(alpha = 0.15f),
                Color.Transparent
            ),
            center = bounceCenter,
            radius = radius * 0.45f
        ),
        radius = radius * 0.45f,
        center = bounceCenter,
        blendMode = BlendMode.Screen
    )
}
