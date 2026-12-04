package br.com.universalbuild.core.ads

/** Process-local frequency guard for explicit, natural content transitions. */
internal class InterstitialFrequency {
    private var breaks = 0
    private var lastAttemptAt: Long? = null

    fun recordBreak() {
        if (breaks < MIN_BREAKS) breaks++
    }

    fun canShow(now: Long, cooldownSeconds: Int): Boolean {
        val last = lastAttemptAt
        return breaks >= MIN_BREAKS &&
            (last == null || now - last >= cooldownSeconds * 1000L)
    }

    fun restoreLastAttempt(attempt: Long?) {
        if (lastAttemptAt == null) lastAttemptAt = attempt
    }

    fun recordAttempt(now: Long) {
        breaks = 0
        lastAttemptAt = now
    }

    private companion object {
        const val MIN_BREAKS = 3
    }
}
