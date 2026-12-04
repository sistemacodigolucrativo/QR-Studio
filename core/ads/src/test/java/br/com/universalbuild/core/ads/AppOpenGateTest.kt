package br.com.universalbuild.core.ads

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppOpenGateTest {
    @Test
    fun coldStartAndShortReturnDoNotShow() {
        val gate = AppOpenGate()
        assertFalse(gate.consumeReturn(0L))
        gate.background(0L, true)
        assertFalse(gate.consumeReturn(59_999L))
        assertFalse(gate.consumeReturn(60_000L))
    }

    @Test
    fun eligibleReturnAndCooldown() {
        val gate = AppOpenGate()
        gate.background(0L, true)
        assertTrue(gate.consumeReturn(60_000L))
        gate.recordAttempt(60_000L)
        gate.background(61_000L, true)
        assertFalse(gate.consumeReturn(121_000L))
        gate.background(300_000L, true)
        assertTrue(gate.consumeReturn(360_000L))
    }

    @Test
    fun excludedReturnAndOtherFullScreenSeparation() {
        val gate = AppOpenGate()
        gate.background(0L, false)
        assertFalse(gate.consumeReturn(60_000L))
        gate.background(60_000L, true)
        gate.recordOtherEnd(110_000L)
        assertFalse(gate.consumeReturn(120_000L))
        gate.skipAfterBannerClick()
        gate.background(120_000L, true)
        assertFalse(gate.consumeReturn(180_000L))
        gate.background(180_000L, true)
        assertTrue(gate.consumeReturn(240_000L))
    }
}
