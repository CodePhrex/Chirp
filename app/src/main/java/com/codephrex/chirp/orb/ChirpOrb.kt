package com.codephrex.chirp.orb

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ChirpOrb(
    state: OrbState,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false,
    diameter: Dp = 236.dp,
    contactPortrait: ImageBitmap? = null,
    focusedContactName: String? = null,
    onClick: (() -> Unit)? = null
) {
    val pulse: Float
    val rotation: Float
    val orbit: Float
    val connectionProgress by animateFloatAsState(
        targetValue = when (state) {
            OrbState.CONNECTING -> 0.22f
            OrbState.AUTHENTICATING -> 0.46f
            OrbState.ESTABLISHING -> 0.76f
            OrbState.CONNECTED, OrbState.COMPLETED, OrbState.LISTENING,
            OrbState.RECEIVING, OrbState.REQUESTING_FLOOR, OrbState.TRANSMITTING -> 1f
            else -> 0f
        },
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 720, easing = FastOutSlowInEasing),
        label = "connection-progress"
    )
    val completionProgress by animateFloatAsState(
        targetValue = if (state == OrbState.COMPLETED && !reduceMotion) 1f else 0f,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 1050, easing = FastOutSlowInEasing),
        label = "connection-completion"
    )

    if (reduceMotion) {
        pulse = 1f
        rotation = 0f
        orbit = 0f
    } else {
        val transition = rememberInfiniteTransition(label = "chirp-orb")
        val animatedPulse by transition.animateFloat(
            initialValue = 0.97f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(
                animation = tween(2400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "core-breathe"
        )
        val animatedRotation by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(18000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orbital-rotation"
        )
        val animatedOrbit by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(7200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "satellite-orbit"
        )
        pulse = animatedPulse
        rotation = animatedRotation
        orbit = animatedOrbit
    }

    Box(
        modifier = modifier
            .size(diameter)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics {
                contentDescription = focusedContactName?.let { "CHIRP communication orb focused on $it. Contact portrait is shown inside the Orb." } ?: "CHIRP communication orb. Tap to expand the current status prompt."
                stateDescription = state.description
                liveRegion = LiveRegionMode.Polite
            }
    ) {
        Canvas(Modifier.matchParentSize()) {
            val radius = min(size.width, size.height) / 2f
            val center = this.center
            val accent = state.color
            val faint = accent.copy(alpha = 0.16f)

            // Diffuse atmospheric glow behind the instrument.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.22f), accent.copy(alpha = 0.055f), Color.Transparent),
                    center = center,
                    radius = radius * 0.98f
                ),
                radius = radius * 0.98f,
                center = center
            )

            // Fine outer guide rings.
            drawCircle(color = Color.White.copy(alpha = 0.13f), radius = radius * 0.91f, center = center, style = Stroke(1.dp.toPx()))
            drawCircle(color = faint, radius = radius * 0.83f, center = center, style = Stroke(1.dp.toPx()))
            drawCircle(color = Color.White.copy(alpha = 0.07f), radius = radius * 0.72f, center = center, style = Stroke(0.7.dp.toPx()))

            // State-driven connection progress: each handshake stage advances the luminous arc.
            if (connectionProgress > 0f) {
                drawArc(
                    color = accent.copy(alpha = 0.95f),
                    startAngle = -90f,
                    sweepAngle = 360f * connectionProgress,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.94f, center.y - radius * 0.94f),
                    size = androidx.compose.ui.geometry.Size(radius * 1.88f, radius * 1.88f),
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // A one-shot expanding completion halo confirms a successful connection.
            if (completionProgress > 0f) {
                val haloRadius = radius * (0.43f + 0.53f * completionProgress)
                drawCircle(
                    color = Color(0xFF71F0BE).copy(alpha = 0.72f * (1f - completionProgress)),
                    radius = haloRadius,
                    center = center,
                    style = Stroke(width = (2.5f * (1f - completionProgress) + 0.5f).dp.toPx())
                )
                drawCircle(
                    color = Color(0xFF71F0BE).copy(alpha = 0.10f * (1f - completionProgress)),
                    radius = haloRadius,
                    center = center
                )
            }

            // Rotating segmented telemetry ring.
            rotate(rotation, pivot = center) {
                drawArc(
                    color = accent.copy(alpha = 0.9f),
                    startAngle = 205f,
                    sweepAngle = 92f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.88f, center.y - radius * 0.88f),
                    size = androidx.compose.ui.geometry.Size(radius * 1.76f, radius * 1.76f),
                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = Color.White.copy(alpha = 0.62f),
                    startAngle = 24f,
                    sweepAngle = 42f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.88f, center.y - radius * 0.88f),
                    size = androidx.compose.ui.geometry.Size(radius * 1.76f, radius * 1.76f),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = accent.copy(alpha = 0.38f),
                    startAngle = 92f,
                    sweepAngle = 34f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.88f, center.y - radius * 0.88f),
                    size = androidx.compose.ui.geometry.Size(radius * 1.76f, radius * 1.76f),
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )

                // Instrument calibration marks around the perimeter.
                for (index in 0 until 48) {
                    val angle = Math.toRadians(index * 7.5)
                    val major = index % 4 == 0
                    val inner = radius * if (major) 0.76f else 0.785f
                    val outer = radius * 0.82f
                    val start = Offset(center.x + cos(angle).toFloat() * inner, center.y + sin(angle).toFloat() * inner)
                    val end = Offset(center.x + cos(angle).toFloat() * outer, center.y + sin(angle).toFloat() * outer)
                    drawLine(
                        color = if (major) accent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.22f),
                        start = start,
                        end = end,
                        strokeWidth = if (major) 1.5.dp.toPx() else 0.7.dp.toPx()
                    )
                }
            }

            // Inner energy chamber: dark glass shell and luminous volume.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF294C70), Color(0xFF102943), Color(0xFF071321)),
                    center = center.copy(x = center.x - radius * 0.18f, y = center.y - radius * 0.24f),
                    radius = radius * 0.74f
                ),
                radius = radius * 0.65f * pulse,
                center = center
            )
            drawCircle(
                color = accent.copy(alpha = 0.5f),
                radius = radius * 0.65f * pulse,
                center = center,
                style = Stroke(width = 1.7.dp.toPx())
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.78f), accent.copy(alpha = 0.62f), Color.Transparent),
                    center = center.copy(x = center.x - radius * 0.22f, y = center.y - radius * 0.28f),
                    radius = radius * 0.58f
                ),
                radius = radius * 0.56f * pulse,
                center = center
            )

            // Floating orbital satellites.
            val satelliteRadius = radius * 0.79f
            for (index in 0 until 3) {
                val angle = Math.toRadians((orbit + index * 120f).toDouble())
                val point = Offset(
                    center.x + cos(angle).toFloat() * satelliteRadius,
                    center.y + sin(angle).toFloat() * satelliteRadius
                )
                drawCircle(color = accent.copy(alpha = 0.18f), radius = 7.dp.toPx(), center = point)
                drawCircle(color = Color.White.copy(alpha = 0.92f), radius = 2.2.dp.toPx(), center = point)
            }

            // Optional contact portrait is fused into the energy chamber.
            // It is clipped to the Orb's inner glass and receives the same living signal treatment.
            contactPortrait?.let { portrait ->
                val portraitRadius = radius * 0.405f * pulse
                val portraitPath = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            center.x - portraitRadius,
                            center.y - portraitRadius,
                            center.x + portraitRadius,
                            center.y + portraitRadius
                        )
                    )
                }
                clipPath(portraitPath) {
                    drawImage(
                        image = portrait,
                        dstOffset = IntOffset(
                            (center.x - portraitRadius).toInt(),
                            (center.y - portraitRadius).toInt()
                        ),
                        dstSize = IntSize(
                            (portraitRadius * 2f).toInt(),
                            (portraitRadius * 2f).toInt()
                        ),
                        alpha = 0.82f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Transparent, Color(0xAA071321)),
                            center = center,
                            radius = portraitRadius * 1.2f
                        ),
                        radius = portraitRadius,
                        center = center
                    )
                }
                drawCircle(
                    color = accent.copy(alpha = 0.82f),
                    radius = portraitRadius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.36f),
                    radius = portraitRadius * 0.93f,
                    center = center,
                    style = Stroke(width = 0.8.dp.toPx())
                )
            }

            // Bright central signal nucleus and concentric signal waves.
            drawCircle(
                color = accent.copy(alpha = 0.22f),
                radius = radius * 0.28f * pulse,
                center = center
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, accent, Color(0xFF168DCC), Color.Transparent),
                    center = center,
                    radius = radius * 0.25f
                ),
                radius = radius * 0.22f * pulse,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.8f),
                radius = radius * 0.12f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawArc(
                color = Color.White.copy(alpha = 0.62f),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.43f, center.y - radius * 0.43f),
                size = androidx.compose.ui.geometry.Size(radius * 0.86f, radius * 0.86f),
                style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
