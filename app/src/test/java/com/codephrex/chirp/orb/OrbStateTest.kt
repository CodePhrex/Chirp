package com.codephrex.chirp.orb

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class OrbStateTest {
    @Test
    fun everyStateHasAccessibleDescriptionAndPrompt() {
        OrbState.entries.forEach { state ->
            assertNotEquals(state.name, state.description)
            assert(state.description.isNotBlank())
            assert(state.prompt.isNotBlank())
        }
    }

    @Test
    fun demoStateCycleWrapsToIdle() {
        assertEquals(OrbState.CONNECTING, OrbState.next(OrbState.IDLE))
        assertEquals(OrbState.IDLE, OrbState.next(OrbState.PRIVATE_CONTEXT))
    }

    @Test
    fun transmittingPreviewClearlyDisclaimsLiveAudio() {
        assert(OrbState.TRANSMITTING.title.contains("Demo"))
        assert(OrbState.TRANSMITTING.description.contains("No microphone"))
    }
}
