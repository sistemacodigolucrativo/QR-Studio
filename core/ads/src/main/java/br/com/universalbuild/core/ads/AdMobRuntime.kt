package br.com.universalbuild.core.ads

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewarded.OnUserEarnedRewardListener
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardItem
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Safe-by-default AdMob controller. Initialize only when UMP consent is current.
 * Ads are never requested while mode is off.
 */
object AdMobRuntime {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutableReady = MutableStateFlow(false)
    val ready = mutableReady.asStateFlow()
    private val mutablePrivacy = MutableStateFlow(false)
    val privacyOptionsRequired = mutablePrivacy.asStateFlow()

    private var config = AdMobConfig.off()
    private var initialized = false
    private var loadingInterstitial = false
    private var loadingRewarded = false
    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private val interstitialFrequency = InterstitialFrequency()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var interstitialLoadedAt = 0L
    private var interstitialShowing = false
    private const val INTERSTITIAL_CACHE_MS = 55 * 60 * 1000L

    val settings: AdMobConfig get() = config

    fun configure(value: AdMobConfig) {
        check(!initialized) { "Configure before SDK initialization" }
        config = value
    }

    fun start(activity: Activity) {
        if (!config.enabled || initialized) return
        val consent = UserMessagingPlatform.getConsentInformation(activity)
        Log.i("UniversalAds", "UMP consent update started; mode=${config.mode}")
        consent.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                mutablePrivacy.value =
                    consent.privacyOptionsRequirementStatus ==
                    ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { error ->
                    if (error != null) {
                        Log.w("UniversalAds", "UMP form error: ${error.errorCode}")
                    }
                    mutablePrivacy.value =
                        consent.privacyOptionsRequirementStatus ==
                        ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                    Log.i("UniversalAds", "UMP form finished; canRequestAds=${consent.canRequestAds()}")
                    if (consent.canRequestAds()) initializeSdk(activity)
                }
            },
            { error ->
                mutablePrivacy.value =
                    consent.privacyOptionsRequirementStatus ==
                    ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                Log.w(
                    "UniversalAds",
                    "UMP update error: ${error.errorCode}; canRequestAds=${consent.canRequestAds()}"
                )
                if (consent.canRequestAds()) initializeSdk(activity)
            }
        )
        // UMP may already have valid consent from a previous session.
        // initializeSdk is synchronized and prevents duplicate initialization.
        if (consent.canRequestAds()) initializeSdk(activity)
    }

    fun showPrivacyOptions(activity: Activity) {
        if (mutablePrivacy.value) {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { }
        }
    }

    @Synchronized
    private fun initializeSdk(activity: Activity) {
        if (initialized) return
        initialized = true
        Log.i("UniversalAds", "Mobile Ads initialization started")
        scope.launch {
            MobileAds.initialize(
                activity.applicationContext,
                InitializationConfig.Builder(config.appId).build()
            ) {
                Log.i("UniversalAds", "Mobile Ads initialization completed")
                mutableReady.value = true
                activity.runOnUiThread {
                    preloadInterstitial()
                    preloadRewarded()
                }
            }
        }
    }

    /**
     * Call at an explicit natural navigation break, never during active tasks.
     * Enforces the minimum interval configured in Universal Build.
     */
    fun showInterstitialAtNaturalBreak(activity: Activity): Boolean {
        if (!mutableReady.value || !config.interstitialEnabled ||
            interstitialShowing || Looper.myLooper() != Looper.getMainLooper() ||
            activity.isFinishing || activity.isDestroyed || !activity.hasWindowFocus()
        ) {
            return false
        }
        if (!UserMessagingPlatform.getConsentInformation(activity).canRequestAds()) return false
        val now = SystemClock.elapsedRealtime()
        interstitialFrequency.recordBreak()
        if (interstitial != null && now - interstitialLoadedAt >= INTERSTITIAL_CACHE_MS) {
            interstitial = null
        }
        val ad = interstitial
        if (ad == null) {
            preloadInterstitial()
            return false
        }
        if (!interstitialFrequency.canShow(now, config.interstitialCooldownSeconds)) return false
        return displayInterstitial(activity, ad, now)
    }

    private fun displayInterstitial(activity: Activity, ad: InterstitialAd, now: Long): Boolean {
        interstitial = null
        interstitialShowing = true
        interstitialFrequency.recordAttempt(now)
        ad.adEventCallback = object : InterstitialAdEventCallback {
            override fun onAdDismissedFullScreenContent() {
                activity.runOnUiThread { finishInterstitial() }
            }

            override fun onAdFailedToShowFullScreenContent(error: FullScreenContentError) {
                Log.w("UniversalAds", "Interstitial show failed: $error")
                activity.runOnUiThread { finishInterstitial() }
            }
        }
        return runCatching {
            Log.i("UniversalAds", "Interstitial show requested")
            ad.show(activity)
            true
        }.getOrElse {
            Log.w("UniversalAds", "Interstitial show failed", it)
            finishInterstitial()
            false
        }
    }

    private fun finishInterstitial() {
        interstitialShowing = false
        preloadInterstitial()
    }

    /**
     * Invoke only on explicit opt-in. Callback is NOT a verified coin credit.
     * A real rewards wallet must use server-side verification and idempotency.
     */
    fun showRewardedAfterOptIn(activity: Activity, onEarned: (Int, String) -> Unit): Boolean {
        if (!mutableReady.value || !config.rewardedEnabled) return false
        val ad = rewarded ?: return false
        rewarded = null
        ad.adEventCallback = object : RewardedAdEventCallback {
            override fun onAdDismissedFullScreenContent() {
                activity.runOnUiThread { preloadRewarded() }
            }

            override fun onAdFailedToShowFullScreenContent(error: FullScreenContentError) {
                activity.runOnUiThread { preloadRewarded() }
            }
        }
        val listener = object : OnUserEarnedRewardListener {
            override fun onUserEarnedReward(item: RewardItem) {
                activity.runOnUiThread { onEarned(item.amount, item.type) }
            }
        }
        ad.show(activity, listener)
        return true
    }

    fun preloadInterstitial() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post { preloadInterstitial() }
            return
        }
        if (!mutableReady.value || !config.interstitialEnabled ||
            loadingInterstitial || interstitial != null || interstitialShowing
        ) {
            return
        }
        loadingInterstitial = true
        Log.i("UniversalAds", "Interstitial request; mode=${config.mode}")
        InterstitialAd.load(
            AdRequest.Builder(config.interstitialId).build(),
            object : AdLoadCallback<InterstitialAd> {
                override fun onAdLoaded(ad: InterstitialAd) {
                    mainHandler.post {
                        interstitial = ad
                        interstitialLoadedAt = SystemClock.elapsedRealtime()
                        loadingInterstitial = false
                        Log.i("UniversalAds", "Interstitial loaded")
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    mainHandler.post {
                        interstitial = null
                        loadingInterstitial = false
                        Log.w("UniversalAds", "Interstitial unavailable: ${error.code}")
                    }
                }
            }
        )
    }

    fun preloadRewarded() {
        if (!mutableReady.value || !config.rewardedEnabled ||
            loadingRewarded || rewarded != null
        ) {
            return
        }
        loadingRewarded = true
        RewardedAd.load(
            AdRequest.Builder(config.rewardedId).build(),
            object : AdLoadCallback<RewardedAd> {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewarded = ad
                    loadingRewarded = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewarded = null
                    loadingRewarded = false
                }
            }
        )
    }
}
