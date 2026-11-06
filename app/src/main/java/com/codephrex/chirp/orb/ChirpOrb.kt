package com.codephrex.chirp.orb

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

@Composable
fun ChirpOrb(
    state: OrbState,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false,
    diameter: Dp = 236.dp,
    onClick: (() -> Unit)? = null
) {
    val pulse: Float
    val ring: Float

    if (reduceMotion) {
        pulse = 1f
        ring = 0.2f
    } else {
        val transition = rememberInfiniteTransition(label = "chirp-orb")
        val animatedPulse by transition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "orb-pulse"
        )
        val animatedRing by transition.animateFloat(
            initialValue = 0.12f,
            targetValue = 0.42f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "orb-ring"
        )
        pulse = animatedPulse
        ring = animatedRing
    }

    Box(
        modifier = modifier
            .size(diameter)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics {
                contentDescription = "CHIRP communication orb. Tap to expand the current status prompt."
                stateDescription = state.description
                liveRegion = LiveRegionMode.Polite
            }
    ) {
        Canvas(Modifier.matchParentSize()) {
            val radius = min(size.width, size.height) / 2f
            val center = this.center

            drawCircle(
                color = state.color.copy(alpha = ring * 0.28f),
                radius = radius * (0.84f + ring * 0.16f),
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = state.color.copy(alpha = 0.10f),
                radius = radius * 0.76f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f),
                        state.color.copy(alpha = 0.95f),
                        Color(0xFF1765B8).copy(alpha = 0.92f),
                        Color(0xFF0A1930)
                    ),
                    center = center.copy(
                        x = center.x - radius * 0.25f,
                        y = center.y - radius * 0.30f
                    ),
                    radius = radius * 1.18f
                ),
                radius = radius * 0.62f * pulse,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                radius = radius * 0.49f * pulse,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
                    center = center.copy(
                        x = center.x - radius * 0.22f,
                        y = center.y - radius * 0.30f
                    ),
                    radius = radius * 0.58f
                ),
                radius = radius * 0.60f,
                center = center
            )
        }
    }
}
