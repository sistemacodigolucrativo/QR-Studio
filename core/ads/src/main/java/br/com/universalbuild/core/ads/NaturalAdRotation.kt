package br.com.universalbuild.core.ads

/** One natural-break slot shared by both interstitial formats. */
internal class NaturalAdRotation {
    enum class Format { REGULAR, REWARDED }

    private var preferred = Format.REWARDED

    fun choose(regularReady: Boolean, rewardedReady: Boolean): Format? = when {
        regularReady && rewardedReady -> preferred
        regularReady -> Format.REGULAR
        rewardedReady -> Format.REWARDED
        else -> null
    }

    fun record(format: Format) {
        preferred = if (format == Format.REWARDED) Format.REGULAR else Format.REWARDED
    }
}
