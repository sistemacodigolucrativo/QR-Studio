package br.com.universalbuild.core.ads

import android.content.Context

/** Separate from the wallet. Uses monotonic time, including across process recreation. */
internal object AdFrequencyStore {
    const val NATURAL = "natural_attempt"
    const val APP_OPEN = "app_open_attempt"
    private const val PREFS = "universal_ad_frequency"

    fun restore(context: Context, key: String, now: Long): Long? {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val saved = prefs.getLong(key, -1L)
        val restored = rebase(saved, now)
        if (restored != null && saved != restored) prefs.edit().putLong(key, restored).apply()
        return restored
    }

    fun record(context: Context, key: String, now: Long) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putLong(key, now).apply()
    }

    // Reboot resets elapsedRealtime. If the saved time is in the future, start a conservative cooldown now.
    internal fun rebase(saved: Long, now: Long): Long? = if (saved < 0L) null else saved.coerceAtMost(now)
}
