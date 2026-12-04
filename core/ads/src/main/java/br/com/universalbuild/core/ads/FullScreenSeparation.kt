package br.com.universalbuild.core.ads

/** Preserve voluntary Rewarded repeats; separate other fullscreen transitions by 30 seconds. */
internal class FullScreenSeparation {
    private var lastEnd: Long? = null
    private var lastWasVoluntaryRewarded = false

    fun recordEnd(now: Long, voluntaryRewarded: Boolean) {
        lastEnd = now
        lastWasVoluntaryRewarded = voluntaryRewarded
    }

    fun allowsNatural(now: Long): Boolean = lastEnd?.let { now - it >= AppOpenGate.SEPARATION_MS } ?: true

    fun allowsVoluntaryRewarded(now: Long): Boolean = lastWasVoluntaryRewarded || allowsNatural(now)
}
