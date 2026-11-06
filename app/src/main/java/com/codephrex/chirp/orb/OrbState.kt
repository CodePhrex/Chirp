package com.codephrex.chirp.orb

import androidx.compose.ui.graphics.Color

enum class OrbState(
    val title: String,
    val description: String,
    val prompt: String,
    val color: Color
) {
    IDLE(
        "Ready",
        "CHIRP is ready",
        "Your conversations are one tap away.",
        Color(0xFF45D8F2)
    ),
    CONNECTING(
        "Connecting",
        "Connecting to CHIRP",
        "Establishing a connection…",
        Color(0xFF258CFF)
    ),
    LISTENING(
        "Listening",
        "Listening to the active session",
        "You're connected and listening.",
        Color(0xFF45D8F2)
    ),
    RECEIVING(
        "Receiving",
        "Someone is speaking",
        "Incoming voice activity.",
        Color(0FF79E8FF)
    ),
    REQUESTING_FLOOR(
        "Requesting",
        "Requesting permission to speak",
        "Waiting for the talk floor…",
        Color(0xFFFFC76A)
    ),
    TRANSMITTING(
        "Transmitting · Demo",
        "Demo state only. No microphone is active.",
        "This is a visual preview, not a live transmission.",
        Color(0xFF55E6B2)
    ),
    BUSY(
        "Busy",
        "The talk channel is busy",
        "Someone else is speaking.",
        Color(0FFFFC76A)
    ),
    NOTIFICATION(
        "New activity",
        "You have a new CHIRP notification",
        "You have a new invitation or channel update.",
        Color(0xFFB69CFF)
    ),
    ERROR(
        "Connection issue",
        "CHIRP needs your attention",
        "Check your connection and try again.",
        Color(0FFFF7A85)
    ),
    PRIVATE_CONTEXT(
        "Private party",
        "You are viewing a private communication context",
        "Invitation-only space.",
        Color(0xFF9CAEFF)
    );

    companion object {
        val demoStates = entries

        fun next(current: OrbState): OrbState {
            val index = demoStates.indexOf(current)
            return demoStates[(index + 1) % demoStates.size]
        }
    }
}
