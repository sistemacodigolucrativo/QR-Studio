package br.com.universalbuild.core.ads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdFrequencyStoreTest {
    @Test
    fun restoreAcrossProcessAndConservativeReboot() {
        assertNull(AdFrequencyStore.rebase(-1L, 100L))
        assertEquals(80L, AdFrequencyStore.rebase(80L, 100L))
        assertEquals(100L, AdFrequencyStore.rebase(500L, 100L))
    }

    @Test
    fun restoredNaturalAttemptStillRequiresCooldownAndThreeBreaks() {
        val frequency = InterstitialFrequency()
        frequency.restoreLastAttempt(1_000L)
        repeat(3) { frequency.recordBreak() }
        assertFalse(frequency.canShow(120_999L, 120))
        assertTrue(frequency.canShow(121_000L, 120))
    }

    @Test
    fun restoredAppOpenAttemptKeepsCooldown() {
        val gate = AppOpenGate()
        gate.restoreLastAttempt(1_000L)
        gate.background(200_000L, true)
        assertFalse(gate.consumeReturn(260_000L))
        gate.background(241_000L, true)
        assertTrue(gate.consumeReturn(301_000L))
    }
}
