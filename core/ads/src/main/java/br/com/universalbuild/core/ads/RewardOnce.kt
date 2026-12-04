package br.com.universalbuild.core.ads

import java.util.concurrent.atomic.AtomicBoolean

/** One reward event per shown ad, even if the SDK callback is repeated. */
internal class RewardOnce {
    private val delivered = AtomicBoolean(false)

    fun claim(): Boolean = delivered.compareAndSet(false, true)
}
