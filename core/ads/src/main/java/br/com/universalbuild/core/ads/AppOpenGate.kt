package br.com.universalbuild.core.ads

/** Conservative warm-return policy, using a monotonic clock. */
internal class AppOpenGate {
    private var backgroundAt: Long? = null
    private var lastAttemptAt: Long? = null
    private var lastOtherEnd: Long? = null
    private var skipNextReturn = false

    fun background(now: Long, eligible: Boolean) {
        backgroundAt = if (eligible) now else null
    }

    fun skipAfterBannerClick() {
        skipNextReturn = true
    }

    fun consumeReturn(now: Long): Boolean {
        val since = backgroundAt ?: return false
        backgroundAt = null
        if (skipNextReturn) {
            skipNextReturn = false
            return false
        }
        return now - since >= BACKGROUND_MS &&
            (lastAttemptAt?.let { now - it >= COOLDOWN_MS } ?: true) &&
            (lastOtherEnd?.let { now - it >= SEPARATION_MS } ?: true)
    }

    fun restoreLastAttempt(attempt: Long?) {
        if (lastAttemptAt == null) lastAttemptAt = attempt
    }

    fun recordAttempt(now: Long) {
        lastAttemptAt = now
    }

    fun recordOtherEnd(now: Long) {
        lastOtherEnd = now
    }

    companion object {
        const val BACKGROUND_MS = 60_000L
        const val COOLDOWN_MS = 300_000L
        const val SEPARATION_MS = 30_000L
    }
}
