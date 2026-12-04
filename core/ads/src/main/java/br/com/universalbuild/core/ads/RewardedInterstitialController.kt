package br.com.universalbuild.core.ads

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.rewarded.OnUserEarnedRewardListener
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardItem
import com.google.android.libraries.ads.mobile.sdk.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.libraries.ads.mobile.sdk.rewardedinterstitial.RewardedInterstitialAdEventCallback
import com.google.android.ump.UserMessagingPlatform

/** Main-thread controller; introduction is cancelable and never auto-advances. */
internal class RewardedInterstitialController {
    private val handler = Handler(Looper.getMainLooper())
    private var cached: RewardedInterstitialAd? = null
    private var loadedAt = 0L
    private var generation = 0
    private var loading = false
    private var intro: AlertDialog? = null
    private var awaitingShow = false
    private var showing = false

    fun blocksFullScreen(): Boolean = intro != null || awaitingShow || showing

    fun available(): Boolean {
        if (cached != null && SystemClock.elapsedRealtime() - loadedAt >= CACHE_MS) cached = null
        return cached != null
    }

    fun cancelIntro() {
        awaitingShow = false
        val dialog = intro
        intro = null
        dialog?.dismiss()
    }

    fun invalidate() {
        cancelIntro()
        generation++
        cached = null
        loading = false
    }

    fun preload(context: Context, unitId: String) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            handler.post { preload(context, unitId) }
            return
        }
        if (loading || available() || showing || !UserMessagingPlatform.getConsentInformation(context).canRequestAds()) return
        loading = true
        val requestGeneration = generation
        Log.i("UniversalAds", "Rewarded interstitial request")
        RewardedInterstitialAd.load(
            AdRequest.Builder(unitId).build(),
            object : AdLoadCallback<RewardedInterstitialAd> {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    handler.post {
                        if (generation == requestGeneration) {
                            loading = false
                            if (UserMessagingPlatform.getConsentInformation(context).canRequestAds()) {
                                cached = ad
                                loadedAt = SystemClock.elapsedRealtime()
                                Log.i("UniversalAds", "Rewarded interstitial loaded")
                            }
                        }
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    handler.post {
                        if (generation == requestGeneration) loading = false
                        Log.w("UniversalAds", "Rewarded interstitial unavailable: ${error.code}")
                    }
                }
            }
        )
    }

    fun offer(activity: Activity, unitId: String, onEnd: () -> Unit): Boolean {
        if (blocksFullScreen() || !available() || activity.isFinishing || activity.isDestroyed) return false
        if (!UserMessagingPlatform.getConsentInformation(activity).canRequestAds()) return false
        var accepted = false
        val dialog = AlertDialog.Builder(activity)
            .setTitle(R.string.ri_title)
            .setMessage(activity.getString(R.string.ri_message, CoinLedger.REWARDED_INTERSTITIAL_COINS))
            .setNegativeButton(R.string.ri_skip) { _, _ -> }
            .setPositiveButton(R.string.ri_watch) { _, _ -> accepted = true }
            .create()
        dialog.setOnDismissListener {
            if (intro === dialog) {
                intro = null
                if (accepted) {
                    awaitingShow = true
                    handler.post { showAccepted(activity, unitId, onEnd) }
                }
            }
        }
        intro = dialog
        return runCatching {
            dialog.show()
            true
        }.getOrElse {
            cancelIntro()
            Log.w("UniversalAds", "Rewarded interstitial introduction failed", it)
            false
        }
    }

    private fun showAccepted(activity: Activity, unitId: String, onEnd: () -> Unit) {
        if (!awaitingShow) return
        awaitingShow = false
        if (activity.isFinishing || activity.isDestroyed ||
            !UserMessagingPlatform.getConsentInformation(activity).canRequestAds() || !available()
        ) {
            preload(activity.applicationContext, unitId)
            return
        }
        val ad = cached ?: return
        cached = null
        showing = true
        val earned = RewardOnce()
        val finished = RewardOnce()
        val context = activity.applicationContext
        val finish = {
            if (finished.claim()) {
                showing = false
                onEnd()
                preload(context, unitId)
            }
        }
        ad.adEventCallback = object : RewardedInterstitialAdEventCallback {
            override fun onAdDismissedFullScreenContent() {
                handler.post { finish() }
            }

            override fun onAdFailedToShowFullScreenContent(error: FullScreenContentError) {
                Log.w("UniversalAds", "Rewarded interstitial show failed: $error")
                handler.post { finish() }
            }
        }
        val listener = object : OnUserEarnedRewardListener {
            override fun onUserEarnedReward(item: RewardItem) {
                handler.post {
                    if (earned.claim()) {
                        val amount = CoinLedger.REWARDED_INTERSTITIAL_COINS
                        if (item.amount.toLong() != amount || !item.type.equals("Coin", ignoreCase = true)) {
                            Log.w("UniversalAds", "Rewarded interstitial reward configuration differs from app promise")
                        }
                        val result = CoinWallet.get(context).creditReward(amount)
                        val message = if (result) {
                            context.getString(R.string.ri_earned, amount)
                        } else {
                            context.getString(R.string.coins_save_failed)
                        }
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        runCatching {
            Log.i("UniversalAds", "Rewarded interstitial show requested")
            ad.show(activity, listener)
        }.onFailure {
            Log.w("UniversalAds", "Rewarded interstitial show failed", it)
            finish()
        }
    }

    private companion object {
        const val CACHE_MS = 55 * 60 * 1000L
    }
}
