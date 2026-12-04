package br.com.universalbuild.core.ads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NaturalAdRotationTest {
    @Test
    fun alternatesWhenBothFormatsAreReady() {
        val rotation = NaturalAdRotation()
        assertEquals(NaturalAdRotation.Format.REWARDED, rotation.choose(true, true))
        rotation.record(NaturalAdRotation.Format.REWARDED)
        assertEquals(NaturalAdRotation.Format.REGULAR, rotation.choose(true, true))
        rotation.record(NaturalAdRotation.Format.REGULAR)
        assertEquals(NaturalAdRotation.Format.REWARDED, rotation.choose(true, true))
    }

    @Test
    fun onlyReadyFormatCanBeSelected() {
        val rotation = NaturalAdRotation()
        assertNull(rotation.choose(false, false))
        assertEquals(NaturalAdRotation.Format.REGULAR, rotation.choose(true, false))
        assertEquals(NaturalAdRotation.Format.REWARDED, rotation.choose(false, true))
    }
}
