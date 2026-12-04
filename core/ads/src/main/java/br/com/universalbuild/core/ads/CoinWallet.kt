package br.com.universalbuild.core.ads

import android.content.Context

/** One wallet per app installation and process; private app storage, no network account. */
object CoinWallet {
    private var instance: CoinLedger? = null

    @Synchronized
    fun get(context: Context): CoinLedger {
        instance?.let { return it }
        val prefs = context.applicationContext.getSharedPreferences("universal_coins", Context.MODE_PRIVATE)
        return CoinLedger(prefs.getLong("balance", 0L)) { value ->
            prefs.edit().putLong("balance", value).commit()
        }.also { instance = it }
    }
}
