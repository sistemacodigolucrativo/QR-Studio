package br.com.universalbuild.core.ads

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdConsentGateTest {
    @Test
    fun requestsStartBlockedAndRecoverAfterConsent() {
        val gate = AdConsentGate()
        assertFalse(gate.allows())
        gate.resolve(true)
        assertTrue(gate.allows())
        gate.suspendRequests()
        assertFalse(gate.allows())
        gate.resolve(false)
        assertFalse(gate.allows())
        gate.resolve(true)
        assertTrue(gate.allows())
    }

    @Test
    fun oldCallbacksStayInvalidAfterPermissionReturns() {
        val gate = AdConsentGate()
        gate.resolve(true)
        val previous = gate.state.value.generation
        gate.suspendRequests()
        val current = gate.state.value.generation
        assertFalse(gate.isCurrent(previous))
        gate.resolve(true)
        assertFalse(gate.isCurrent(previous))
        assertTrue(gate.isCurrent(current))
    }
}
