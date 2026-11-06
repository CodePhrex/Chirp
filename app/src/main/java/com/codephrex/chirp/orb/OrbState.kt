package com.codephrex.chirp.orb

import androidx.compose.ui.graphics.Color

enum class OrbState(
    val title: String,
    val description: String,
    val prompt: String,
    val color: Color
) {
    IDLE("Ready", "CHIRP is ready", "Your conversations are one tap away.", Color(0xFF45D8F2)),
    CONNECTING("Connecting", "Connecting to CHIRP", "Establishing a secure connection…", Color(0xFF258CFF)),
    AUTHENTICATING("Authenticating", "Verifying your CHIRP session", "Confirming your identity and access…", Color(0xFF8B9DFF)),
    ESTABLISHING("Establishing", "Preparing the communication session", "Negotiating the session and media path…", Color(0xFF43B8F5)),
    CONNECTED("Connected", "Connection established", "You're securely connected.", Color(0xFF55E6B2)),
    COMPLETED("Complete", "Connection sequence completed", "You're all set. CHIRP is connected.", Color(0xFF71F0BE)),
    DISCONNECTED("Disconnected", "The communication session has ended", "You're no longer connected.", Color(0xFF8994A7)),
    LISTENING("Listening", "Listening to the active session", "You're connected and listening.", Color(0xFF45D8F2)),
    RECEIVING("Receiving", "Someone is speaking", "Incoming voice activity.", Color(0xFF79E8FF)),
    REQUESTING_FLOOR("Requesting", "Requesting permission to speak", "Waiting for the talk floor…", Color(0xFFFFC76A)),
    TRANSMITTING(
        "Transmitting · Demo",
        "Demo state only. No microphone is active.",
        "This is a visual preview, not a live transmission.",
        Color(0xFF55E6B2)
    ),
    BUSY("Busy", "The talk channel is busy", "Someone else is speaking.", Color(0xFFFFC76A)),
    NOTIFICATION(
        "New activity",
        "You have a new CHIRP notification",
        "You have a new invitation or channel update.",
        Color(0xFFB69CFF)
    ),
    ERROR("Connection issue", "CHIRP needs your attention", "Check your connection and try again.", Color(0xFFFF7A85)),
    PRIVATE_CONTEXT(
        "Private party",
        "You are viewing a private communication context",
        "Invitation-only space.",
        Color(0xFF9CAEFF)
    );

    companion object {
        val demoStates = entries
        val connectionSequence = listOf(CONNECTING, AUTHENTICATING, ESTABLISHING, CONNECTED, COMPLETED)

        fun next(current: OrbState): OrbState {
            val index = demoStates.indexOf(current)
            return demoStates[(index + 1) % demoStates.size]
        }
    }
}
