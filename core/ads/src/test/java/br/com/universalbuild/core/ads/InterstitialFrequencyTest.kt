package br.com.universalbuild.core.ads

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InterstitialFrequencyTest {
    @Test
    fun requiresThreeNaturalBreaksBeforeFirstAd() {
        val frequency = InterstitialFrequency()
        repeat(2) { frequency.recordBreak() }
        assertFalse(frequency.canShow(1000L, 120))
        frequency.recordBreak()
        assertTrue(frequency.canShow(1000L, 120))
    }

    @Test
    fun enforcesCooldownAndNewBreaksAfterAttempt() {
        val frequency = InterstitialFrequency()
        repeat(3) { frequency.recordBreak() }
        frequency.recordAttempt(1000L)
        assertFalse(frequency.canShow(121000L, 120))
        repeat(3) { frequency.recordBreak() }
        assertFalse(frequency.canShow(120999L, 120))
        assertTrue(frequency.canShow(121000L, 120))
    }

    @Test
    fun missingInventoryDoesNotResetEligibility() {
        val frequency = InterstitialFrequency()
        repeat(5) { frequency.recordBreak() }
        assertTrue(frequency.canShow(1000L, 120))
        assertTrue(frequency.canShow(2000L, 120))
    }
}
