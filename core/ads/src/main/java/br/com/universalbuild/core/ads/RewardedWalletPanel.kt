package br.com.universalbuild.core.ads

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/** Optional rewarded action. Never gates the application's existing functionality. */
@Composable
fun RewardedWalletPanel(activity: Activity) {
    val wallet = remember(activity.applicationContext) { CoinWallet.get(activity.applicationContext) }
    val balance by wallet.balance.collectAsState()
    val ready by AdMobRuntime.ready.collectAsState()
    val enabled = AdMobRuntime.settings.rewardedEnabled
    if (!enabled && !AdMobRuntime.settings.rewardedInterstitialEnabled && balance == 0L) return
    var message by remember { mutableStateOf<Int?>(null) }
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(R.string.coins_balance, balance),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge
        )
        if (enabled) {
            OutlinedButton(
                onClick = {
                    message = null
                    val shown = AdMobRuntime.showRewardedAfterOptIn(activity) { _, _ ->
                        message = if (wallet.creditReward()) R.string.coins_earned else R.string.coins_save_failed
                    }
                    if (!shown) message = R.string.coins_unavailable
                },
                enabled = ready,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.coins_watch))
            }
            message?.let {
                Text(
                    text = stringResource(it),
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
