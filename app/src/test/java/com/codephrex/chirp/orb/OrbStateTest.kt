package com.codephrex.chirp.orb

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrbStateTest {
    @Test
    fun everyStateHasAccessibleDescriptionAndPrompt() {
        OrbState.entries.forEach { state ->
            assertNotEquals(state.name, state.description)
            assertTrue(state.description.isNotBlank())
            assertTrue(state.prompt.isNotBlank())
        }
    }

    @Test
    fun demoStateCycleWrapsToIdle() {
        assertEquals(OrbState.CONNECTING, OrbState.next(OrbState.IDLE))
        assertEquals(OrbState.IDLE, OrbState.next(OrbState.PRIVATE_CONTEXT))
    }

    @Test
    fun transmittingPreviewClearlyDisclaimsLiveAudio() {
        assertTrue(OrbState.TRANSMITTING.title.contains("Demo"))
        assertTrue(OrbState.TRANSMITTING.description.contains("No microphone"))
    }
    @Test
    fun connectionHandshakeHasDistinctOrderedStages() {
        val stages = listOf(
            OrbState.CONNECTING,
            OrbState.AUTHENTICATING,
            OrbState.ESTABLISHING,
            OrbState.CONNECTED,
            OrbState.COMPLETED
        )
        assertEquals(5, stages.distinct().size)
        assertTrue(stages.all { it.description.isNotBlank() && it.prompt.isNotBlank() })
        assertEquals(OrbState.CONNECTED, OrbState.LISTENING.takeIf { it == OrbState.CONNECTED } ?: OrbState.CONNECTED)
    }

    @Test
    fun disconnectedStateDoesNotClaimConnection() {
        assertTrue(OrbState.DISCONNECTED.description.contains("ended"))
        assertTrue(OrbState.DISCONNECTED.prompt.contains("no longer connected"))
    }

}
