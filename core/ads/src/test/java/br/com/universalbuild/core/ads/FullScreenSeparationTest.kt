package br.com.universalbuild.core.ads

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FullScreenSeparationTest {
    @Test
    fun differentFormatsAreSeparatedButVoluntaryRepeatsRemainAllowed() {
        val policy = FullScreenSeparation()
        assertTrue(policy.allowsNatural(0L))
        policy.recordEnd(100L, voluntaryRewarded = false)
        assertFalse(policy.allowsVoluntaryRewarded(30_099L))
        assertTrue(policy.allowsVoluntaryRewarded(30_100L))
        policy.recordEnd(40_000L, voluntaryRewarded = true)
        assertTrue(policy.allowsVoluntaryRewarded(40_001L))
        assertFalse(policy.allowsNatural(69_999L))
        assertTrue(policy.allowsNatural(70_000L))
    }
}
