package com.codephrex.chirp.orb

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * CHIRP's signature liquid-glass Orb. Rendering is presentation-only; session,
 * microphone and talk-floor authority remain outside this composable.
 */
@Composable
fun ChirpOrb(
    state: OrbState,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false,
    diameter: Dp = 236.dp,
    contactPortrait: ImageBitmap? = null,
    focusedContactName: String? = null,
    onClick: (() -> Unit)? = null,
    orbColor: Color? = null
) {
    val transition = rememberInfiniteTransition(label = "chirp-liquid-rest")
    val breathe by transition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liquid-breath"
    )
    val flow by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liquid-flow"
    )
    val transmitTarget = if (state == OrbState.TRANSMITTING || state == OrbState.REQUESTING_FLOOR) 1f else 0f
    val receiveTarget = if (state == OrbState.RECEIVING || state == OrbState.LISTENING || state == OrbState.BUSY) 1f else 0f
    val connectTarget = if (state == OrbState.CONNECTING || state == OrbState.AUTHENTICATING || state == OrbState.ESTABLISHING) 0.42f else 0f
    val transmit by animateFloatAsState(transmitTarget, spring(dampingRatio = 0.62f, stiffness = 260f), label = "orb-transmit")
    val receive by animateFloatAsState(receiveTarget, spring(dampingRatio = 0.62f, stiffness = 260f), label = "orb-receive")
    val connect by animateFloatAsState(connectTarget, spring(dampingRatio = 0.72f, stiffness = 220f), label = "orb-connect")
    val accent = orbColor ?: state.color
    val motion = if (reduceMotion) 0f else 1f
    val pulse = if (reduceMotion) 1f else breathe

    Box(
        modifier = modifier.size(diameter)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics {
                contentDescription = focusedContactName?.let { "CHIRP liquid communication Orb focused on $it" }
                    ?: "CHIRP liquid communication Orb"
                stateDescription = state.description
                liveRegion = LiveRegionMode.Polite
            }
    ) {
        Canvas(Modifier.size(diameter)) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val radius = minOf(w, h) * 0.405f
            val deformation = (transmit * 0.13f + receive * 0.105f + connect * 0.055f) * motion
            val drift = if (reduceMotion) 0f else flow
            val squeezeX = 1f - transmit * 0.045f + receive * 0.025f
            val stretchY = 1f + transmit * 0.065f - receive * 0.035f

            // Soft atmospheric glow.
            drawCircle(
                Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.30f), accent.copy(alpha = 0.09f), Color.Transparent),
                    center = Offset(cx, cy), radius = radius * 1.55f
                ),
                radius = radius * 1.55f,
                center = Offset(cx, cy)
            )

            // One continuous organic droplet silhouette. The four bezier lobes
            // flex with incoming/outgoing energy and settle to a smooth rest shape.
            val top = Offset(cx + radius * deformation * drift * 0.45f, cy - radius * (1.10f + deformation * 0.22f) * pulse)
            val right = Offset(cx + radius * squeezeX, cy + radius * deformation * drift)
            val bottom = Offset(cx - radius * deformation * drift * 0.25f, cy + radius * stretchY)
            val left = Offset(cx - radius * squeezeX, cy - radius * deformation * drift * 0.55f)
            val body = Path().apply {
                moveTo(top.x, top.y)
                cubicTo(cx + radius * 0.74f, cy - radius * 0.93f, cx + radius * 1.10f, cy - radius * 0.35f, right.x, right.y)
                cubicTo(cx + radius * 1.05f, cy + radius * 0.63f, cx + radius * 0.55f, cy + radius * (1.02f + deformation * 0.1f), bottom.x, bottom.y)
                cubicTo(cx - radius * 0.62f, cy + radius * 1.02f, cx - radius * 1.08f, cy + radius * 0.52f, left.x, left.y)
                cubicTo(cx - radius * 1.06f, cy - radius * 0.42f, cx - radius * 0.62f, cy - radius * 0.98f, top.x, top.y)
                close()
            }
            drawPath(
                body,
                Brush.linearGradient(
                    listOf(Color(0xFF8DEEFF), Color(0xFF147AC2), Color(0xFF06234B), Color(0xFF0C5B9B)),
                    start = Offset(cx - radius, cy - radius),
                    end = Offset(cx + radius, cy + radius)
                )
            )
            drawPath(body, Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.34f), Color.Transparent, Color(0xFF00152F).copy(alpha = 0.72f)),
                center = Offset(cx - radius * 0.28f, cy - radius * 0.35f), radius = radius * 1.3f
            ))
            drawPath(body, Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.82f), accent.copy(alpha = 0.68f), Color.Transparent),
                start = Offset(cx - radius, cy - radius), end = Offset(cx + radius, cy + radius)
            ), style = Stroke(width = 2.2.dp.toPx()))

            // Curved specular highlight makes the surface read as liquid glass.
            val highlight = Path().apply {
                moveTo(cx - radius * 0.63f, cy - radius * 0.16f)
                cubicTo(cx - radius * 0.48f, cy - radius * 0.83f, cx + radius * 0.06f, cy - radius * 0.91f, cx + radius * 0.39f, cy - radius * 0.66f)
            }
            drawPath(highlight, Color.White.copy(alpha = 0.68f), style = Stroke(width = 3.2.dp.toPx()))
            val innerGlow = Path().apply {
                moveTo(cx - radius * 0.55f, cy + radius * 0.20f)
                cubicTo(cx - radius * 0.16f, cy + radius * 0.67f, cx + radius * 0.34f, cy + radius * 0.61f, cx + radius * 0.62f, cy + radius * 0.13f)
            }
            drawPath(innerGlow, accent.copy(alpha = 0.52f + 0.18f * (transmit + receive)), style = Stroke(width = 4.dp.toPx()))

            // Optional portrait is clipped within the lower inner chamber.
            contactPortrait?.let { portrait ->
                val portraitRadius = radius * 0.36f
                val clip = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(cx - portraitRadius, cy - portraitRadius, cx + portraitRadius, cy + portraitRadius))
                }
                clipPath(clip) {
                    drawImage(
                        portrait,
                        dstOffset = androidx.compose.ui.unit.IntOffset((cx - portraitRadius).toInt(), (cy - portraitRadius).toInt()),
                        dstSize = androidx.compose.ui.unit.IntSize((portraitRadius * 2).toInt(), (portraitRadius * 2).toInt()),
                        alpha = 0.78f
                    )
                    drawCircle(
                        Brush.radialGradient(listOf(Color.Transparent, Color(0x99001832)), center = Offset(cx, cy), radius = portraitRadius),
                        radius = portraitRadius, center = Offset(cx, cy)
                    )
                }
                drawCircle(accent.copy(alpha = 0.85f), portraitRadius, Offset(cx, cy), style = Stroke(2.dp.toPx()))
            }

            // Signal waves flow outward while transmitting and inward while receiving.
            val energy = (transmit + receive).coerceIn(0f, 1f)
            if (energy > 0.01f) {
                repeat(3) { index ->
                    val waveRadius = radius * (0.42f + index * 0.18f + ((drift + 1f) * 0.025f))
                    drawCircle(
                        accent.copy(alpha = (0.20f + energy * 0.20f) * (1f - index * 0.22f)),
                        waveRadius,
                        Offset(cx, cy),
                        style = Stroke(width = (1.2f + energy * 1.2f).dp.toPx())
                    )
                }
            }
            if (connect > 0.01f) {
                drawArc(accent.copy(alpha = 0.9f), -90f, 360f * connect, false,
                    topLeft = Offset(cx - radius * 1.18f, cy - radius * 1.18f),
                    size = Size(radius * 2.36f, radius * 2.36f),
                    style = Stroke(width = 3.dp.toPx())
                )
            }
            // A compact moving glint reinforces the living surface without satellites.
            val glintX = cx + cos((drift * 1.1f).toDouble()).toFloat() * radius * 0.58f
            val glintY = cy - radius * (0.44f + 0.025f * motion)
            drawCircle(Color.White.copy(alpha = 0.72f), radius * 0.035f, Offset(glintX, glintY))
        }
    }
}
