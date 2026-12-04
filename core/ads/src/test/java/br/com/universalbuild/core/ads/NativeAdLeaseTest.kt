package br.com.universalbuild.core.ads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NativeAdLeaseTest {
    @Test
    fun closeReleasesOnceAndClearsSlot() {
        var visible: String? = null
        val destroyed = mutableListOf<String>()
        val lease = NativeAdLease<String>({ visible = it }, { destroyed.add(it) })
        lease.accept("first")
        assertEquals("first", visible)
        lease.close()
        lease.close()
        assertNull(visible)
        assertEquals(listOf("first"), destroyed)
    }

    @Test
    fun lateAndExtraAdsAreDestroyedWithoutReplacingVisibleAd() {
        var visible: String? = null
        val destroyed = mutableListOf<String>()
        val lease = NativeAdLease<String>({ visible = it }, { destroyed.add(it) })
        lease.accept("first")
        lease.accept("extra")
        assertEquals("first", visible)
        lease.close()
        lease.accept("late")
        assertNull(visible)
        assertEquals(listOf("extra", "first", "late"), destroyed)
    }
}
