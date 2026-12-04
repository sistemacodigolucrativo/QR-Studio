package br.com.universalbuild.core.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAd
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** App Open never waits for inventory and only shows at an eligible warm resume. */
internal class AppOpenController {
    private val handler = Handler(Looper.getMainLooper())
    private val gate = AppOpenGate()
    private val mutableSuppressed = MutableStateFlow(false)
    val bannerSuppressed = mutableSuppressed.asStateFlow()
    private var cached: AppOpenAd? = null
    private var loadedAt = 0L
    private var loading = false
    private var generation = 0
    private var showing = false
    private var inBackground = false
    private var restoreAfter = 0L

    fun blocksFullScreen(): Boolean = showing || SystemClock.elapsedRealtime() < restoreAfter

    fun restoreFrequency(context: Context, now: Long) {
        gate.restoreLastAttempt(AdFrequencyStore.restore(context, AdFrequencyStore.APP_OPEN, now))
    }

    fun recordOtherFullScreenEnd() {
        gate.recordOtherEnd(SystemClock.elapsedRealtime())
    }

    fun recordBannerClick() {
        gate.skipAfterBannerClick()
    }

    fun invalidate() {
        generation++
        cached = null
        loading = false
    }

    fun onBackground(eligible: Boolean) {
        val canReturn = eligible && !showing
        inBackground = canReturn
        gate.background(SystemClock.elapsedRealtime(), canReturn)
        if (canReturn) mutableSuppressed.value = true
    }

    fun onForeground(activity: Activity, allowed: Boolean, unitId: String) {
        inBackground = false
        val now = SystemClock.elapsedRealtime()
        val eligible = gate.consumeReturn(now)
        if (cached != null && now - loadedAt >= CACHE_MS) cached = null
        val ad = cached
        if (eligible && allowed && !blocksFullScreen() && ad != null) {
            display(activity, ad, now, unitId)
        } else {
            restoreBanner()
        }
    }

    private fun display(activity: Activity, ad: AppOpenAd, now: Long, unitId: String) {
        cached = null
        showing = true
        mutableSuppressed.value = true
        gate.recordAttempt(now)
        AdFrequencyStore.record(activity.applicationContext, AdFrequencyStore.APP_OPEN, now)
        val once = RewardOnce()
        val finish = {
            if (once.claim()) {
                showing = false
                restoreAfter = SystemClock.elapsedRealtime() + AppOpenGate.SEPARATION_MS
                handler.postDelayed({ restoreBanner() }, AppOpenGate.SEPARATION_MS)
                preload(activity.applicationContext, unitId)
            }
        }
        ad.adEventCallback = object : AppOpenAdEventCallback {
            override fun onAdDismissedFullScreenContent() {
                handler.post { finish() }
            }

            override fun onAdFailedToShowFullScreenContent(error: FullScreenContentError) {
                Log.w("UniversalAds", "App Open show failed: $error")
                handler.post { finish() }
            }
        }
        runCatching {
            Log.i("UniversalAds", "App Open show requested")
            ad.show(activity)
        }.onFailure {
            Log.w("UniversalAds", "App Open show failed", it)
            finish()
        }
    }

    private fun restoreBanner() {
        if (!inBackground && !blocksFullScreen()) mutableSuppressed.value = false
    }

    fun preload(context: Context, unitId: String) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            handler.post { preload(context, unitId) }
            return
        }
        if (cached != null && SystemClock.elapsedRealtime() - loadedAt >= CACHE_MS) cached = null
        if (loading || cached != null || showing ||
            !AdMobRuntime.canRequestAds(context)
        ) {
            return
        }
        loading = true
        val requestGeneration = generation
        AppOpenAd.load(
            AdRequest.Builder(unitId).build(),
            object : AdLoadCallback<AppOpenAd> {
                override fun onAdLoaded(ad: AppOpenAd) {
                    handler.post {
                        if (requestGeneration == generation) {
                            loading = false
                            if (AdMobRuntime.canRequestAds(context)) {
                                cached = ad
                                loadedAt = SystemClock.elapsedRealtime()
                                Log.i("UniversalAds", "App Open loaded")
                            }
                        }
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    handler.post {
                        if (requestGeneration == generation) loading = false
                        Log.w("UniversalAds", "App Open unavailable: ${error.code}")
                    }
                }
            }
        )
    }

    private companion object {
        const val CACHE_MS = 55 * 60 * 1000L
    }
}
