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
import androidx.compose.ui.geometry.Rect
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/**
 * CHIRP Signature Orb: spherical liquid-glass at rest, deformable during communication.
 * No full-frame RuntimeShader overlay; the shape, glass, portrait and reflections
 * all share the same clipping geometry on API 26+.
 *
 * Presentation only. No microphone, floor grant or live transport is initiated.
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
    orbColor: Color? = null,
    transmitLevel: Float = 0f,
    receiveLevel: Float = 0f,
    style: OrbStyle = OrbStyle.LIQUID_DROP
) {
    val transition = rememberInfiniteTransition(label = "signature-glass-motion")
    val clock by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glass-breath"
    )
    val sweep by transition.animateFloat(
        initialValue = -1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2500), RepeatMode.Reverse),
        label = "internal-light"
    )
    val transmitting = state == OrbState.TRANSMITTING
    val receiving = state == OrbState.RECEIVING || state == OrbState.LISTENING
    val connecting = state == OrbState.CONNECTING || state == OrbState.AUTHENTICATING ||
        state == OrbState.ESTABLISHING
    val tx by animateFloatAsState(
        targetValue = if (transmitting) 0.32f + transmitLevel.coerceIn(0f, 1f) * 0.68f else 0f,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = 160f),
        label = "glass-tx"
    )
    val rx by animateFloatAsState(
        targetValue = if (receiving) 0.24f + receiveLevel.coerceIn(0f, 1f) * 0.76f else 0f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 160f),
        label = "glass-rx"
    )
    val link by animateFloatAsState(
        targetValue = if (connecting) 1f else 0f,
        label = "glass-link"
    )
    val accent = orbColor ?: Color(0xFF42DFFF)
    val activity = (tx + rx).coerceIn(0f, 1f)
    val motion = if (reduceMotion) 0f else 1f
    val breathe = (clock - 0.5f) * motion
    val drift = sweep * motion

    Box(
        modifier = modifier.size(diameter)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics {
                contentDescription = focusedContactName?.let {
                    "CHIRP ${style.title} communication Orb focused on $it"
                } ?: "CHIRP ${style.title} communication Orb"
                stateDescription = state.description
                liveRegion = LiveRegionMode.Polite
            }
    ) {
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            style == OrbStyle.LIQUID_DROP && contactPortrait == null
        ) {
            // GPU renderer is the only droplet surface on supported devices.
            // The Compose path below is retained for legacy devices and custom styles.
            LiquidGlassOrbCanvas(
                modifier = Modifier.size(diameter),
                accent = accent,
                time = clock,
                flow = drift,
                transmit = tx,
                receive = rx,
                connecting = link,
                reducedMotion = reduceMotion,
                glow = 1f + activity,
                deformation = 1f
            )
        } else {
        Canvas(Modifier.size(diameter)) {
            val c = Offset(size.width * 0.5f, size.height * 0.51f)
            val r = minOf(size.width, size.height) * 0.365f
            val bend = (tx - rx) * motion

            // The approved identity is a spherical liquid-glass Orb at rest.
            // Both the GPU and legacy renderers share this resting silhouette.
            val body = Path().apply {
                val deform = activity * motion
                val sideShift = bend * r * 0.12f
                moveTo(c.x + sideShift, c.y - r * (1f + deform * 0.035f))
                cubicTo(c.x + r * (0.60f + deform * 0.08f), c.y - r * 1.02f,
                    c.x + r * (1.02f + deform * 0.08f), c.y - r * 0.57f,
                    c.x + r * (1f + deform * 0.035f), c.y)
                cubicTo(c.x + r * (1.03f + deform * 0.06f), c.y + r * 0.60f,
                    c.x + r * 0.56f, c.y + r * 1.03f,
                    c.x + sideShift, c.y + r * (1f + deform * 0.04f))
                cubicTo(c.x - r * 0.62f, c.y + r * 1.02f,
                    c.x - r * (1.04f + deform * 0.05f), c.y + r * 0.53f,
                    c.x - r * (1f + deform * 0.04f), c.y)
                cubicTo(c.x - r * 1.02f, c.y - r * 0.58f,
                    c.x - r * 0.55f, c.y - r * 1.02f,
                    c.x + sideShift, c.y - r * (1f + deform * 0.035f))
                close()
            }

            // Subtle atmospheric bloom stays behind the actual glass body.
            drawCircle(
                Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.23f + activity * 0.10f),
                        Color(0xFF0863B7).copy(alpha = 0.12f), Color.Transparent),
                    center = c, radius = r * 1.57f
                ), radius = r * 1.57f, center = c
            )
            drawPath(
                body,
                Brush.linearGradient(
                    listOf(Color(0xFFBDF7FF).copy(alpha = 0.88f), Color(0xFF16629E),
                        Color(0xFF041A46), Color(0xFF01091F)),
                    start = Offset(c.x - r * 0.85f, c.y - r * 1.10f),
                    end = Offset(c.x + r * 0.84f, c.y + r * 0.95f)
                )
            )

            // Every internal highlight is physically clipped to the SAME contour.
            clipPath(body) {
                drawCircle(
                    Brush.radialGradient(
                        listOf(Color(0xFFBDFBFF).copy(alpha = 0.77f),
                            Color(0xFF1D91CB).copy(alpha = 0.27f),
                            Color.Transparent),
                        center = Offset(c.x - r * 0.43f, c.y - r * 0.64f),
                        radius = r * 1.18f
                    ),
                    radius = r * 1.18f,
                    center = Offset(c.x - r * 0.43f, c.y - r * 0.64f)
                )
                drawCircle(
                    Brush.radialGradient(
                        listOf(Color(0xFF00132F).copy(alpha = 0.88f),
                            Color(0xFF063C79).copy(alpha = 0.46f), Color.Transparent),
                        center = Offset(c.x + r * 0.48f, c.y + r * 0.49f),
                        radius = r * 1.13f
                    ), radius = r * 1.13f,
                    center = Offset(c.x + r * 0.48f, c.y + r * 0.49f)
                )
                // Refractive lens volumes replace the former three illustrated bands.
                // Soft overlapping optical pockets change position with state and drift.
                repeat(3) { i ->
                    val shift = drift * r * (0.04f + i * 0.012f)
                    val x = c.x + r * (-0.38f + i * 0.31f) + shift
                    val y = c.y + r * (0.06f + i * 0.18f - activity * 0.12f)
                    val radius = r * (0.66f - i * 0.09f)
                    drawCircle(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFF78E9FF).copy(alpha = 0.10f + activity * 0.08f),
                                Color(0xFF0879C2).copy(alpha = 0.045f),
                                Color.Transparent
                            ),
                            center = Offset(x, y), radius = radius
                        ),
                        radius = radius, center = Offset(x, y)
                    )
                }
                // Narrow curved caustic, fading into the glass instead of reading
                // as a thick horizontal line painted on the surface.
                val caustic = Path().apply {
                    moveTo(c.x - r * 0.73f, c.y + r * (0.31f + drift * 0.04f))
                    cubicTo(
                        c.x - r * 0.16f, c.y + r * (0.03f - activity * 0.12f),
                        c.x + r * 0.21f, c.y + r * (0.63f + activity * 0.08f),
                        c.x + r * 0.76f, c.y + r * 0.21f
                    )
                }
                drawPath(
                    caustic,
                    Brush.linearGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xFFB9F8FF).copy(alpha = 0.17f + activity * 0.16f),
                            Color.Transparent
                        ),
                        start = Offset(c.x - r * 0.75f, c.y),
                        end = Offset(c.x + r * 0.75f, c.y + r * 0.5f)
                    ),
                    style = Stroke(width = 2.2.dp.toPx())
                )
                val reflection = Path().apply {
                    moveTo(c.x - r * 0.72f, c.y - r * 0.13f)
                    cubicTo(c.x - r * 0.76f, c.y - r * 0.79f,
                        c.x - r * 0.16f, c.y - r * 1.04f,
                        c.x + r * 0.37f, c.y - r * 0.82f)
                }
                drawPath(
                    reflection,
                    Brush.linearGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.84f),
                            Color(0xFFC7F9FF).copy(alpha = 0.29f), Color.Transparent),
                        start = Offset(c.x - r * 0.8f, c.y - r * 0.6f),
                        end = Offset(c.x + r * 0.43f, c.y - r * 0.8f)
                    ),
                    style = Stroke(width = 3.0.dp.toPx())
                )
                // Secondary soft reflected window in the glass, not a thick white arc.
                drawOval(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                        center = Offset(c.x - r * 0.46f + drift * r * 0.04f, c.y - r * 0.55f),
                        radius = r * 0.48f
                    ),
                    topLeft = Offset(c.x - r * 0.87f, c.y - r * 0.94f),
                    size = androidx.compose.ui.geometry.Size(r * 0.85f, r * 0.66f)
                )
                contactPortrait?.let { portrait ->
                    val pr = r * 0.28f
                    val oval = Path().apply {
                        addOval(Rect(c.x - pr, c.y - pr, c.x + pr, c.y + pr))
                    }
                    clipPath(oval) {
                        drawImage(
                            portrait,
                            dstOffset = IntOffset((c.x - pr).toInt(), (c.y - pr).toInt()),
                            dstSize = IntSize((pr * 2f).toInt(), (pr * 2f).toInt()),
                            alpha = 0.64f
                        )
                    }
                }
            }
            // Edge optics follow the actual animated geometry.
            drawPath(
                body,
                Brush.linearGradient(
                    listOf(Color(0xFFE8FFFF).copy(alpha = 0.92f),
                        accent.copy(alpha = 0.67f),
                        Color(0xFF064A86).copy(alpha = 0.48f)),
                    start = Offset(c.x - r, c.y - r),
                    end = Offset(c.x + r, c.y + r)
                ),
                style = Stroke(width = 2.4.dp.toPx())
            )
            if (activity > 0.01f || link > 0.01f) {
                drawCircle(
                    color = accent.copy(alpha = 0.16f + activity * 0.18f),
                    radius = r * (1.15f + activity * 0.08f),
                    center = c,
                    style = Stroke(width = (1.2f + activity).dp.toPx())
                )
            }
        }
        }
    }
}
