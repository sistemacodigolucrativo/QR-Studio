package br.com.universalbuild.core.ads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoinLedgerTest {
    @Test
    fun rewardCreditsExactlyOneAndPersists() {
        var saved = 9L
        val ledger = CoinLedger(saved) {
            saved = it
            true
        }
        assertTrue(ledger.creditReward())
        assertEquals(10L, ledger.balance.value)
        assertEquals(10L, CoinLedger(saved) { true }.balance.value)
    }

    @Test
    fun spendingIsAtomicAndNeverNegative() {
        val ledger = CoinLedger(10L) { true }
        assertFalse(ledger.trySpend(11L))
        assertEquals(10L, ledger.balance.value)
        assertTrue(ledger.trySpend(10L))
        assertEquals(0L, ledger.balance.value)
        assertFalse(ledger.trySpend(1L))
    }

    @Test
    fun failedPersistenceDoesNotChangeBalance() {
        val ledger = CoinLedger(10L) { false }
        assertFalse(ledger.creditReward())
        assertFalse(ledger.trySpend(1L))
        assertEquals(10L, ledger.balance.value)
    }

    @Test
    fun repeatedRewardCallbackCanOnlyBeClaimedOnce() {
        val once = RewardOnce()
        val ledger = CoinLedger(0L) { true }
        repeat(3) { if (once.claim()) ledger.creditReward() }
        assertEquals(1L, ledger.balance.value)
    }

    @Test
    fun balanceDoesNotOverflow() {
        val ledger = CoinLedger(Long.MAX_VALUE) { true }
        assertFalse(ledger.creditReward())
        assertEquals(Long.MAX_VALUE, ledger.balance.value)
    }
}
