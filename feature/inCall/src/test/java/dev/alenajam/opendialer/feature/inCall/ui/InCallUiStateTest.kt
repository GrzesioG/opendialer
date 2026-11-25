package dev.alenajam.opendialer.feature.inCall.ui

import dev.alenajam.opendialer.feature.inCall.service.OngoingCallState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InCallUiStateTest {

    @Test
    fun defaultOngoingCallStateIsNotIncoming() {
        val state = OngoingCallState()
        assertFalse(state.isIncomingCall)
    }

    @Test
    fun ongoingCallStatePreservesIncomingCallFlag() {
        val incomingState = OngoingCallState(isIncomingCall = true)
        assertTrue(incomingState.isIncomingCall)

        val outgoingState = OngoingCallState(isIncomingCall = false)
        assertFalse(outgoingState.isIncomingCall)
    }

    @Test
    fun inCallUiStateTracksIncomingCall() {
        val uiState = InCallUiState(isIncomingCall = true)
        assertTrue(uiState.isIncomingCall)

        val defaultUiState = InCallUiState()
        assertFalse(defaultUiState.isIncomingCall)
    }
}
