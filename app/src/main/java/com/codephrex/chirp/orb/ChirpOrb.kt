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
 * CHIRP's signature liquid-glass communication Orb.
 *
 * This composable is presentation-only. It consumes explicit state and optional
 * safe audio-envelope values; it never starts/stops a microphone or grants a
 * talk floor. TRANSMITTING must only be supplied after the session layer confirms
 * floor grant and active local media transmission.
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
    val transition = rememberInfiniteTransition(label = "chirp-signature-orb-motion")
    val breath by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "droplet-breath"
    )
    val flow by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "surface-flow"
    )

    val isTransmit = state == OrbState.TRANSMITTING
    val isReceive = state == OrbState.RECEIVING || state == OrbState.LISTENING
    val isRequesting = state == OrbState.REQUESTING_FLOOR
    val isConnecting = state == OrbState.CONNECTING ||
        state == OrbState.AUTHENTICATING || state == OrbState.ESTABLISHING
    val isBusy = state == OrbState.BUSY

    // Audio envelope inputs are optional and bounded. With no metadata, motion
    // remains restrained and state-driven rather than fabricating a waveform.
    val tx = if (isTransmit) transmitLevel.coerceIn(0f, 1f) else 0f
    val rx = if (isReceive) receiveLevel.coerceIn(0f, 1f) else 0f
    val txTarget = if (isTransmit) 0.30f + tx * 0.70f else if (isRequesting) 0.20f else 0f
    val rxTarget = if (isReceive) 0.22f + rx * 0.68f else if (isBusy) 0.12f else 0f
    val connectTarget = if (isConnecting) 1f else 0f
    val transmit by animateFloatAsState(
        targetValue = txTarget,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 185f),
        label = "transmit-pressure"
    )
    val receive by animateFloatAsState(
        targetValue = rxTarget,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 165f),
        label = "receive-pressure"
    )
    val connect by animateFloatAsState(
        targetValue = connectTarget,
        animationSpec = spring(dampingRatio = 0.76f, stiffness = 190f),
        label = "connection-draw"
    )

    val accent = orbColor ?: state.color
    val motion = if (reduceMotion) 0f else 1f
    val phase = if (reduceMotion) 0f else breath
    val drift = if (reduceMotion) 0f else flow
    val energy = (transmit + receive).coerceIn(0f, 1f)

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
        Canvas(Modifier.size(diameter)) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val r = minOf(size.width, size.height) * 0.425f
            val exchange = (transmit - receive).coerceIn(-1f, 1f)
            val pressure = (transmit + receive).coerceIn(0f, 1f)
            // The resting Orb is alive even before a session starts. Active voice
            // pressure adds a larger, elastic contour change without replacing the silhouette.
            val idleFlow = drift * 0.055f * motion
            val idleBreath = (phase - 0.5f) * 0.055f * motion
            val lean = (exchange * 0.22f + idleFlow + connect * 0.035f) * motion
            val pulse = 1f + idleBreath + pressure * 0.035f * motion

            // CHIRP signature droplet: larger, brighter and unmistakable at home-screen scale.\n            // The liquid body remains the primary focal point in every state.\n            // Deep atmospheric halo: luminous energy remains close to the body.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.34f + pressure * 0.13f),
                        Color(0xFF087BCB).copy(alpha = 0.14f),
                        Color(0xFF001326).copy(alpha = 0.02f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = r * 1.72f
                ),
                radius = r * 1.72f,
                center = Offset(cx, cy)
            )

            // A layered atmospheric corona makes the signature mark read clearly
            // against the dark home surface, while the moving arcs remain subordinate.
            if (!reduceMotion) {
                repeat(3) { ring ->
                    val ringRadius = r * (1.19f + ring * 0.105f + sin((phase * 6.283f + ring).toDouble()).toFloat() * 0.012f)
                    drawCircle(
                        color = Color(0xFF36D9FF).copy(alpha = 0.16f - ring * 0.035f + pressure * 0.05f),
                        radius = ringRadius,
                        center = Offset(cx, cy),
                        style = Stroke(width = (1.15f - ring * 0.18f).dp.toPx())
                    )
                }
                val sweep = Path().apply {
                    moveTo(cx - r * 1.34f, cy + r * 0.12f)
                    cubicTo(cx - r * 0.72f, cy - r * 1.38f, cx + r * 0.86f, cy - r * 1.30f, cx + r * 1.34f, cy - r * 0.10f)
                }
                drawPath(
                    sweep,
                    Brush.linearGradient(
                        listOf(Color.Transparent, Color(0xFF7DEEFF).copy(alpha = 0.72f), Color.Transparent),
                        start = Offset(cx - r * 1.3f, cy - r),
                        end = Offset(cx + r * 1.3f, cy + r)
                    ),
                    style = Stroke(width = 2.1.dp.toPx())
                )
            }

            // Category-specific silhouettes. The material and state choreography remain shared.
            val body = when (style.category) {
                OrbCategory.WATER -> Path().apply {
                    if (style == OrbStyle.WATER_WAVE) {
                        moveTo(cx - r, cy - r * 0.20f)
                        cubicTo(cx - r * 0.45f, cy - r * 0.72f, cx + r * 0.15f, cy - r * 0.72f, cx + r, cy - r * 0.12f)
                        cubicTo(cx + r * 0.82f, cy + r * 0.92f, cx - r * 0.72f, cy + r * 0.92f, cx - r, cy - r * 0.20f)
                    } else {
                        moveTo(cx + r * lean * 0.72f, cy - r * (1.16f + idleBreath * 0.35f) * pulse)
                        cubicTo(
                            cx + r * (0.40f + idleFlow * 0.35f), cy - r * 1.14f,
                            cx + r * (1.08f + pressure * 0.08f), cy - r * (0.78f - pressure * 0.05f),
                            cx + r * (0.98f + lean * 0.42f), cy + r * lean * 0.48f
                        )
                        cubicTo(
                            cx + r * (1.16f + pressure * 0.06f), cy + r * (0.48f + pressure * 0.04f),
                            cx + r * (0.72f - idleFlow * 0.25f), cy + r * 1.02f,
                            cx - r * lean * 0.20f, cy + r * (1.08f + pressure * 0.045f)
                        )
                        cubicTo(
                            cx - r * (0.78f - idleFlow * 0.25f), cy + r * 1.04f,
                            cx - r * (1.12f - pressure * 0.04f), cy + r * (0.44f + pressure * 0.05f),
                            cx - r * (0.98f - lean * 0.38f), cy - r * lean * 0.38f
                        )
                        cubicTo(
                            cx - r * (1.02f + idleFlow * 0.20f), cy - r * 0.70f,
                            cx - r * (0.44f + pressure * 0.05f), cy - r * 1.10f,
                            cx + r * lean * 0.72f, cy - r * (1.16f + idleBreath * 0.35f) * pulse
                        )
                    }
                    close()
                }
                OrbCategory.FIRE -> Path().apply {
                    moveTo(cx, cy - r * 1.18f)
                    cubicTo(cx + r * 0.18f, cy - r * 0.72f, cx + r * 0.94f, cy - r * 0.56f, cx + r * 0.86f, cy + r * 0.30f)
                    cubicTo(cx + r * 0.80f, cy + r * 1.02f, cx - r * 0.72f, cy + r * 1.08f, cx - r * 0.86f, cy + r * 0.30f)
                    cubicTo(cx - r * 1.02f, cy - r * 0.40f, cx - r * 0.22f, cy - r * 0.72f, cx, cy - r * 1.18f)
                    close()
                }
                OrbCategory.HYPERCUBE -> Path().apply {
                    moveTo(cx, cy - r * 1.02f)
                    lineTo(cx + r * 0.88f, cy - r * 0.48f)
                    lineTo(cx + r * 0.88f, cy + r * 0.48f)
                    lineTo(cx, cy + r * 1.02f)
                    lineTo(cx - r * 0.88f, cy + r * 0.48f)
                    lineTo(cx - r * 0.88f, cy - r * 0.48f)
                    close()
                }
                OrbCategory.PLASMA, OrbCategory.WIND -> Path().apply {
                    val wobble = if (style.category == OrbCategory.WIND) 0.10f * drift else 0.035f * pressure
                    moveTo(cx, cy - r * (0.98f + wobble))
                    cubicTo(cx + r * 0.70f, cy - r * 1.02f, cx + r * 1.06f, cy - r * 0.30f, cx + r * (0.96f + wobble), cy + r * 0.28f)
                    cubicTo(cx + r * 0.88f, cy + r * 0.98f, cx - r * 0.72f, cy + r * 1.02f, cx - r * (0.96f - wobble), cy + r * 0.24f)
                    cubicTo(cx - r * 1.08f, cy - r * 0.48f, cx - r * 0.58f, cy - r * 0.96f, cx, cy - r * (0.98f + wobble))
                    close()
                }
                OrbCategory.CRYSTAL -> Path().apply {
                    moveTo(cx - r * 0.48f, cy - r)
                    lineTo(cx + r * 0.42f, cy - r * 0.92f)
                    lineTo(cx + r, cy - r * 0.08f)
                    lineTo(cx + r * 0.58f, cy + r * 0.88f)
                    lineTo(cx - r * 0.42f, cy + r)
                    lineTo(cx - r, cy + r * 0.06f)
                    close()
                }
            }

            // Translucent cobalt volume with a bright refractive shoulder.
            drawPath(
                body,
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFB8F6FF).copy(alpha = 0.92f),
                        Color(0xFF42C9F4).copy(alpha = 0.96f),
                        Color(0xFF126DB5).copy(alpha = 0.98f),
                        Color(0xFF06264F),
                        Color(0xFF0A4D83)
                    ),
                    start = Offset(cx - r * 0.72f, cy - r * 1.10f),
                    end = Offset(cx + r * 0.88f, cy + r * 1.05f)
                )
            )
            drawPath(
                body,
                Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.30f),
                        Color(0xFF67DFFF).copy(alpha = 0.16f),
                        Color(0xFF00152F).copy(alpha = 0.72f)
                    ),
                    center = Offset(cx - r * 0.28f, cy - r * 0.38f),
                    radius = r * 1.55f
                )
            )

            // Signature geometry unique to each Orb family.
            when (style.category) {
                OrbCategory.WATER -> if (style == OrbStyle.WATER_WAVE) {
                    repeat(3) { n ->
                        val y = cy - r * 0.36f + n * r * 0.34f
                        val wave = Path().apply {
                            moveTo(cx - r * 0.82f, y)
                            cubicTo(cx - r * 0.35f, y - r * 0.18f, cx + r * 0.30f, y + r * 0.18f, cx + r * 0.82f, y - r * 0.02f)
                        }
                        drawPath(wave, accent.copy(alpha = 0.62f), style = Stroke(width = 2.dp.toPx()))
                    }
                }
                OrbCategory.FIRE -> repeat(2) { n ->
                    val side = if (n == 0) -1f else 1f
                    val smoke = Path().apply {
                        moveTo(cx + side * r * 0.20f, cy + r * 0.48f)
                        cubicTo(cx + side * r * 0.78f, cy + r * 0.04f, cx - side * r * 0.50f, cy - r * 0.35f, cx + side * r * 0.18f, cy - r * 0.78f)
                    }
                    drawPath(smoke, Color(0xFFB9F7FF).copy(alpha = 0.48f), style = Stroke(width = (2.2f + pressure).dp.toPx()))
                }
                OrbCategory.HYPERCUBE -> {
                    val outer = listOf(Offset(cx,cy-r*0.58f), Offset(cx+r*0.52f,cy-r*0.26f), Offset(cx+r*0.52f,cy+r*0.30f), Offset(cx,cy+r*0.60f), Offset(cx-r*0.52f,cy+r*0.30f), Offset(cx-r*0.52f,cy-r*0.26f))
                    val inner = listOf(Offset(cx,cy-r*0.28f), Offset(cx+r*0.25f,cy-r*0.14f), Offset(cx+r*0.25f,cy+r*0.14f), Offset(cx,cy+r*0.28f), Offset(cx-r*0.25f,cy+r*0.14f), Offset(cx-r*0.25f,cy-r*0.14f))
                    outer.indices.forEach { n ->
                        drawLine(Color(0xFFB9F7FF).copy(alpha = 0.78f), outer[n], outer[(n+1)%6], 1.6.dp.toPx())
                        drawLine(accent.copy(alpha = 0.82f), outer[n], inner[n], 1.5.dp.toPx())
                        drawLine(Color.White.copy(alpha = 0.55f), inner[n], inner[(n+1)%6], 1.2.dp.toPx())
                    }
                    drawCircle(accent.copy(alpha = 0.52f), r*0.12f, Offset(cx,cy))
                }
                OrbCategory.PLASMA -> repeat(3) { n ->
                    val arcR = r * (0.52f + n * 0.19f)
                    drawArc(accent.copy(alpha = 0.76f - n * 0.15f), -55f + n * 34f, 220f, false, Offset(cx-arcR,cy-arcR), Size(arcR*2f,arcR*2f), style = Stroke(width = 1.8.dp.toPx()))
                }
                OrbCategory.WIND -> {
                    val vortex = Path().apply {
                        moveTo(cx-r*0.72f,cy+r*0.40f)
                        cubicTo(cx+r*0.88f,cy+r*0.56f,cx+r*0.78f,cy-r*0.74f,cx-r*0.16f,cy-r*0.46f)
                        cubicTo(cx-r*0.78f,cy-r*0.26f,cx-r*0.22f,cy+r*0.62f,cx+r*0.48f,cy+r*0.22f)
                    }
                    drawPath(vortex, Color(0xFFB9F7FF).copy(alpha = 0.74f), style = Stroke(width = 3.dp.toPx()))
                    if (style == OrbStyle.AIR_RIBBON) drawPath(vortex, accent.copy(alpha = 0.58f), style = Stroke(width = 8.dp.toPx()))
                }
                OrbCategory.CRYSTAL -> {
                    drawLine(Color.White.copy(alpha = 0.58f), Offset(cx,cy-r), Offset(cx-r*0.12f,cy+r*0.02f), 1.5.dp.toPx())
                    drawLine(Color.White.copy(alpha = 0.42f), Offset(cx-r*0.12f,cy+r*0.02f), Offset(cx+r*0.58f,cy+r*0.88f), 1.5.dp.toPx())
                    drawLine(accent.copy(alpha = 0.68f), Offset(cx-r,cy+r*0.06f), Offset(cx+r,cy-r*0.08f), 1.3.dp.toPx())
                    if (style == OrbStyle.CRYSTAL_SHARD) {
                        drawCircle(Color(0xFFB9F7FF).copy(alpha = 0.80f), r*0.055f, Offset(cx+r*0.92f,cy-r*0.72f))
                        drawCircle(accent.copy(alpha = 0.80f), r*0.045f, Offset(cx-r*0.92f,cy+r*0.72f))
                    }
                }
            }

            // High-definition liquid caustics: several moving, translucent light
            // ribbons create depth inside the droplet rather than a flat filled icon.
            repeat(3) { band ->
                val offset = (drift * 0.16f + band * 0.23f + phase * 0.10f) * motion
                val caustic = Path().apply {
                    moveTo(cx - r * 0.76f, cy + r * (-0.48f + offset))
                    cubicTo(
                        cx - r * 0.24f, cy + r * (-0.82f + offset + pressure * 0.12f),
                        cx + r * 0.12f, cy + r * (-0.06f + offset - pressure * 0.10f),
                        cx + r * 0.72f, cy + r * (-0.30f + offset)
                    )
                }
                drawPath(
                    caustic,
                    Brush.linearGradient(
                        listOf(Color.Transparent, Color(0xFFB8F7FF).copy(alpha = 0.25f + pressure * 0.18f), Color.Transparent),
                        start = Offset(cx - r, cy),
                        end = Offset(cx + r, cy)
                    ),
                    style = Stroke(width = (2.4f + band * 1.1f).dp.toPx())
                )
            }

            // Internal refraction: a curved cyan current and a darker lens edge.
            val current = Path().apply {
                moveTo(cx - r * 0.72f + drift * r * 0.035f, cy - r * 0.08f)
                cubicTo(
                    cx - r * 0.24f, cy - r * (0.58f + pressure * 0.10f),
                    cx + r * (0.36f + lean), cy - r * 0.34f,
                    cx + r * 0.70f, cy + r * 0.02f
                )
            }
            drawPath(
                current,
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.03f), accent.copy(alpha = 0.64f), Color.White.copy(alpha = 0.12f)),
                    start = Offset(cx - r, cy - r * 0.3f),
                    end = Offset(cx + r, cy + r * 0.2f)
                ),
                style = Stroke(width = (5.5f + pressure * 3f).dp.toPx())
            )

            // Long curved specular highlight and fine secondary reflection.
            val highlight = Path().apply {
                moveTo(cx - r * 0.64f, cy - r * 0.26f)
                cubicTo(cx - r * 0.52f, cy - r * 0.88f, cx + r * 0.04f, cy - r * 0.98f, cx + r * 0.43f, cy - r * 0.73f)
            }
            drawPath(highlight, Color.White.copy(alpha = 0.94f), style = Stroke(width = 4.2.dp.toPx()))
            val reflection = Path().apply {
                moveTo(cx - r * 0.83f, cy + r * 0.10f)
                cubicTo(cx - r * 0.88f, cy - r * 0.30f, cx - r * 0.72f, cy - r * 0.55f, cx - r * 0.48f, cy - r * 0.68f)
            }
            drawPath(reflection, Color(0xFFB9F7FF).copy(alpha = 0.42f), style = Stroke(width = 1.5.dp.toPx()))

            // Thin rim catches the light; it follows the same liquid silhouette.
            drawPath(
                body,
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.82f), accent.copy(alpha = 0.68f), Color(0xFF003B72).copy(alpha = 0.16f)),
                    start = Offset(cx - r, cy - r),
                    end = Offset(cx + r, cy + r)
                ),
                style = Stroke(width = 1.8.dp.toPx())
            )

            contactPortrait?.let { portrait ->
                val portraitRadius = r * 0.30f
                val clip = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(
                        cx - portraitRadius, cy - portraitRadius,
                        cx + portraitRadius, cy + portraitRadius
                    ))
                }
                clipPath(clip) {
                    drawImage(
                        portrait,
                        dstOffset = androidx.compose.ui.unit.IntOffset(
                            (cx - portraitRadius).toInt(), (cy - portraitRadius).toInt()
                        ),
                        dstSize = androidx.compose.ui.unit.IntSize(
                            (portraitRadius * 2).toInt(), (portraitRadius * 2).toInt()
                        ),
                        alpha = 0.72f
                    )
                    drawCircle(
                        Brush.radialGradient(
                            listOf(Color.Transparent, Color(0x99001832)),
                            center = Offset(cx, cy),
                            radius = portraitRadius
                        ),
                        radius = portraitRadius,
                        center = Offset(cx, cy)
                    )
                }
                drawCircle(accent.copy(alpha = 0.88f), portraitRadius, Offset(cx, cy), style = Stroke(1.8.dp.toPx()))
            }

            // Small refractive glints travel around the surface to keep the idle
            // mark visibly animated; they never imply that audio is being sent.
            if (!reduceMotion) {
                repeat(4) { particle ->
                    val angle = phase * 6.283185f + particle * 1.570796f
                    val orbit = r * (1.04f + particle * 0.035f)
                    val point = Offset(
                        cx + cos(angle.toDouble()).toFloat() * orbit,
                        cy + sin(angle.toDouble()).toFloat() * orbit * 0.78f
                    )
                    drawCircle(
                        Color(0xFFB8F7FF).copy(alpha = 0.68f - particle * 0.09f),
                        radius = (2.2f - particle * 0.22f).dp.toPx(),
                        center = point
                    )
                }
            }

            // Directional wave fronts: outward for transmit, inward for receive.
            if (transmit > 0.01f) {
                repeat(2) { index ->
                    val wave = r * (1.08f + index * 0.17f + ((phase + drift + 1f) * 0.018f))
                    drawArc(
                        accent.copy(alpha = (0.32f + transmit * 0.38f) * (1f - index * 0.28f)),
                        startAngle = -72f + index * 18f,
                        sweepAngle = 235f,
                        useCenter = false,
                        topLeft = Offset(cx - wave, cy - wave),
                        size = Size(wave * 2f, wave * 2f),
                        style = Stroke(width = (1.8f + transmit * 1.5f).dp.toPx())
                    )
                }
            }
            if (receive > 0.01f) {
                repeat(2) { index ->
                    val wave = r * (0.94f - index * 0.14f - ((phase + 1f) * 0.012f))
                    drawArc(
                        Color(0xFFB9F7FF).copy(alpha = (0.28f + receive * 0.42f) * (1f - index * 0.25f)),
                        startAngle = 105f - index * 20f,
                        sweepAngle = 250f,
                        useCenter = false,
                        topLeft = Offset(cx - wave, cy - wave),
                        size = Size(wave * 2f, wave * 2f),
                        style = Stroke(width = (1.6f + receive * 1.3f).dp.toPx())
                    )
                }
            }

            // Connection/request indicators stay subordinate to the liquid body.
            if (connect > 0.01f || isRequesting) {
                val progress = if (isRequesting) 0.28f else connect
                drawArc(
                    accent.copy(alpha = 0.92f),
                    startAngle = -90f,
                    sweepAngle = 300f * progress,
                    useCenter = false,
                    topLeft = Offset(cx - r * 1.20f, cy - r * 1.20f),
                    size = Size(r * 2.40f, r * 2.40f),
                    style = Stroke(width = 2.2.dp.toPx())
                )
            }

            // A restrained glint slides over the surface, not outside as a satellite.
            val glintX = cx + cos((drift * 0.72f + 0.45f).toDouble()).toFloat() * r * 0.48f
            val glintY = cy - r * (0.56f + phase * 0.025f)
            drawCircle(Color.White.copy(alpha = 0.78f), r * 0.027f, Offset(glintX, glintY))
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            LiquidGlassOrbCanvas(
                modifier = Modifier.size(diameter),
                accent = accent,
                time = phase,
                flow = drift,
                transmit = transmit,
                receive = receive,
                connecting = connect,
                reducedMotion = reduceMotion,
                glow = 1f + energy,
                deformation = 1f + energy
            )
        }
        }
    }
}
