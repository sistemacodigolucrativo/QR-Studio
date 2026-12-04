package br.com.universalbuild.core.ads

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Local non-transferable credits. No monetary value. Persistence precedes publication. */
class CoinLedger internal constructor(initialBalance: Long, private val persist: (Long) -> Boolean) {
    private val mutableBalance = MutableStateFlow(initialBalance.coerceAtLeast(0L))
    val balance = mutableBalance.asStateFlow()

    @Synchronized
    internal fun creditReward(): Boolean {
        val current = mutableBalance.value
        if (current == Long.MAX_VALUE) return false
        return update(current + 1L)
    }

    /** Reserved for future in-app feature redemption; no paid gates are enabled yet. */
    @Synchronized
    fun trySpend(cost: Long): Boolean {
        require(cost > 0L)
        val current = mutableBalance.value
        return current >= cost && update(current - cost)
    }

    private fun update(value: Long): Boolean {
        if (!persist(value)) return false
        mutableBalance.value = value
        return true
    }
}
