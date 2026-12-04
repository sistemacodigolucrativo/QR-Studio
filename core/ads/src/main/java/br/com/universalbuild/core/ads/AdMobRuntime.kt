package br.com.universalbuild.core.ads

import android.app.Activity
import android.content.Context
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
    private val mutableNativePermission = MutableStateFlow(false)
    val nativePermission = mutableNativePermission.asStateFlow()
    private val consentGate = AdConsentGate()
    internal val consentState = consentGate.state
    private var consentRefreshInProgress = false
    private var consentResolved = false
    private var frequencyRestored = false
    private val mutableHostForeground = MutableStateFlow(false)
    internal val hostForeground = mutableHostForeground.asStateFlow()

    private var config = AdMobConfig.off()
    private var initialized = false
    private var loadingInterstitial = false
    private var loadingRewarded = false
    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private val interstitialFrequency = InterstitialFrequency()
    private val naturalAdRotation = NaturalAdRotation()
    private val rewardedInterstitial = RewardedInterstitialController()
    private val fullScreenSeparation = FullScreenSeparation()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var interstitialLoadedAt = 0L
    private var interstitialShowing = false
    private var rewardedShowing = false
    private var rewardedLoadedAt = 0L
    private var consentContext: Context? = null
    private val appOpen = AppOpenController()
    val bannerSuppressed = appOpen.bannerSuppressed
    private var privacyShowing = false
    private const val INTERSTITIAL_CACHE_MS = 55 * 60 * 1000L

    val settings: AdMobConfig get() = config

    fun configure(value: AdMobConfig) {
        check(!initialized) { "Configure before SDK initialization" }
        config = value
    }

    /** SDK initialization is independent of the consent refresh for this app process. */
    fun start(activity: Activity) {
        if (!config.enabled || consentRefreshInProgress || consentResolved ||
            activity.isFinishing || activity.isDestroyed
        ) {
            return
        }
        consentContext = activity.applicationContext
        if (!frequencyRestored) {
            frequencyRestored = true
            val now = SystemClock.elapsedRealtime()
            interstitialFrequency.restoreLastAttempt(AdFrequencyStore.restore(activity, AdFrequencyStore.NATURAL, now))
            appOpen.restoreFrequency(activity, now)
        }
        consentRefreshInProgress = true
        suspendAdRequests()
        val consent = UserMessagingPlatform.getConsentInformation(activity)
        Log.i("UniversalAds", "UMP consent update started; mode=${config.mode}")
        consent.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                updatePrivacyRequirement(consent)
                if (activity.isFinishing || activity.isDestroyed) {
                    consentRefreshInProgress = false
                } else {
                    privacyShowing = true
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { error ->
                        if (error != null) Log.w("UniversalAds", "UMP form error: ${error.errorCode}")
                        completeConsentRefresh(activity)
                    }
                }
            },
            { error ->
                Log.w("UniversalAds", "UMP update error: ${error.errorCode}")
                completeConsentRefresh(activity)
            }
        )
    }

    private fun updatePrivacyRequirement(consent: ConsentInformation) {
        mutablePrivacy.value =
            consent.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
    }

    private fun completeConsentRefresh(activity: Activity) {
        consentRefreshInProgress = false
        consentResolved = true
        finishPrivacyFlow(activity)
    }

    internal fun canRequestAds(context: Context): Boolean {
        return consentGate.allows() && UserMessagingPlatform.getConsentInformation(context).canRequestAds()
    }

    private fun suspendAdRequests() {
        consentGate.suspendRequests()
        mutableNativePermission.value = false
        interstitial = null
        rewarded = null
        loadingInterstitial = false
        loadingRewarded = false
        appOpen.invalidate()
        rewardedInterstitial.invalidate()
    }

    private fun finishPrivacyFlow(activity: Activity) {
        privacyShowing = false
        val consent = UserMessagingPlatform.getConsentInformation(activity)
        updatePrivacyRequirement(consent)
        val allowed = consent.canRequestAds()
        consentGate.resolve(allowed)
        mutableNativePermission.value = allowed
        Log.i("UniversalAds", "UMP flow finished; canRequestAds=$allowed")
        if (allowed) {
            initializeSdk(activity.applicationContext)
            preloadEligibleAds()
        }
    }

    fun showPrivacyOptions(activity: Activity) {
        if (!mutablePrivacy.value || privacyShowing || consentRefreshInProgress ||
            interstitialShowing || rewardedShowing || appOpen.blocksFullScreen() ||
            rewardedInterstitial.blocksFullScreen() || activity.isFinishing || activity.isDestroyed
        ) {
            return
        }
        privacyShowing = true
        suspendAdRequests()
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { error ->
            if (error != null) Log.w("UniversalAds", "UMP privacy options error: ${error.errorCode}")
            finishPrivacyFlow(activity)
        }
    }

    @Synchronized
    private fun initializeSdk(context: Context) {
        if (initialized) return
        initialized = true
        Log.i("UniversalAds", "Mobile Ads initialization started")
        scope.launch {
            MobileAds.initialize(
                context.applicationContext,
                InitializationConfig.Builder(config.appId).build()
            ) {
                mainHandler.post {
                    Log.i("UniversalAds", "Mobile Ads initialization completed")
                    mutableReady.value = true
                    preloadEligibleAds()
                }
            }
        }
    }

    private fun preloadEligibleAds() {
        preloadInterstitial()
        preloadRewarded()
        preloadAppOpen()
        preloadRewardedInterstitial()
    }

    /**
     * Call at an explicit natural navigation break, never during active tasks.
     * Enforces the minimum interval configured in Universal Build.
     */
    fun showInterstitialAtNaturalBreak(activity: Activity): Boolean {
        if ((!config.interstitialEnabled && !config.rewardedInterstitialEnabled) ||
            !canPresentFullScreen(activity)
        ) {
            return false
        }
        val now = SystemClock.elapsedRealtime()
        interstitialFrequency.recordBreak()
        if (interstitial != null && now - interstitialLoadedAt >= INTERSTITIAL_CACHE_MS) interstitial = null
        preloadInterstitial()
        preloadRewardedInterstitial()
        if (!interstitialFrequency.canShow(now, config.interstitialCooldownSeconds) ||
            !fullScreenSeparation.allowsNatural(now)
        ) {
            return false
        }
        val regular = interstitial.takeIf { config.interstitialEnabled }
        val selection = naturalAdRotation.choose(regular != null, config.rewardedInterstitialEnabled && rewardedInterstitial.available())
        return when (selection) {
            NaturalAdRotation.Format.REWARDED -> offerRewardedInterstitial(activity, now)
            NaturalAdRotation.Format.REGULAR -> regular?.let { displayInterstitial(activity, it, now) } ?: false
            null -> false
        }
    }

    private fun offerRewardedInterstitial(activity: Activity, now: Long): Boolean {
        val offered = rewardedInterstitial.offer(activity, config.rewardedInterstitialId) {
            recordFullScreenEnd()
        }
        if (offered) {
            recordNaturalAttempt(now)
            naturalAdRotation.record(NaturalAdRotation.Format.REWARDED)
        }
        return offered
    }

    private fun recordNaturalAttempt(now: Long) {
        interstitialFrequency.recordAttempt(now)
        consentContext?.let { AdFrequencyStore.record(it, AdFrequencyStore.NATURAL, now) }
    }

    private fun recordFullScreenEnd(voluntaryRewarded: Boolean = false) {
        fullScreenSeparation.recordEnd(SystemClock.elapsedRealtime(), voluntaryRewarded)
        appOpen.recordOtherFullScreenEnd()
    }

    private fun canPresentFullScreen(activity: Activity, requireFocus: Boolean = true): Boolean {
        return Looper.myLooper() == Looper.getMainLooper() &&
            mutableReady.value && !privacyShowing && !interstitialShowing && !rewardedShowing &&
            !rewardedInterstitial.blocksFullScreen() && !appOpen.blocksFullScreen() &&
            !activity.isFinishing && !activity.isDestroyed &&
            (!requireFocus || activity.hasWindowFocus()) && canRequestAds(activity)
    }

    private fun preloadRewardedInterstitial() {
        val context = consentContext ?: return
        if (mutableReady.value && config.rewardedInterstitialEnabled && !privacyShowing) {
            rewardedInterstitial.preload(context, config.rewardedInterstitialId)
        }
    }

    private fun displayInterstitial(activity: Activity, ad: InterstitialAd, now: Long): Boolean {
        interstitial = null
        interstitialShowing = true
        recordNaturalAttempt(now)
        naturalAdRotation.record(NaturalAdRotation.Format.REGULAR)
        val once = RewardOnce()
        val finish = { if (once.claim()) finishInterstitial() }
        ad.adEventCallback = object : InterstitialAdEventCallback {
            override fun onAdDismissedFullScreenContent() {
                activity.runOnUiThread { finish() }
            }

            override fun onAdFailedToShowFullScreenContent(error: FullScreenContentError) {
                Log.w("UniversalAds", "Interstitial show failed: $error")
                activity.runOnUiThread { finish() }
            }
        }
        return runCatching {
            Log.i("UniversalAds", "Interstitial show requested")
            ad.show(activity)
            true
        }.getOrElse {
            Log.w("UniversalAds", "Interstitial show failed", it)
            finish()
            false
        }
    }

    private fun finishInterstitial() {
        interstitialShowing = false
        recordFullScreenEnd()
        preloadInterstitial()
    }

    /** Show only after the user knowingly accepts the disclosed in-app reward. */
    fun showRewardedAfterOptIn(activity: Activity, onEarned: (Int, String) -> Unit): Boolean {
        if (!config.rewardedEnabled || !canPresentFullScreen(activity) ||
            !fullScreenSeparation.allowsVoluntaryRewarded(SystemClock.elapsedRealtime())
        ) {
            return false
        }
        if (rewarded != null && SystemClock.elapsedRealtime() - rewardedLoadedAt >= INTERSTITIAL_CACHE_MS) {
            rewarded = null
        }
        val ad = rewarded
        if (ad == null) {
            preloadRewarded()
            return false
        }
        return displayRewarded(activity, ad, onEarned)
    }

    private fun displayRewarded(activity: Activity, ad: RewardedAd, onEarned: (Int, String) -> Unit): Boolean {
        rewarded = null
        rewardedShowing = true
        val rewardOnce = RewardOnce()
        val finishOnce = RewardOnce()
        val finish = {
            if (finishOnce.claim()) {
                rewardedShowing = false
                recordFullScreenEnd(voluntaryRewarded = true)
                preloadRewarded()
            }
        }
        ad.adEventCallback = object : RewardedAdEventCallback {
            override fun onAdDismissedFullScreenContent() {
                activity.runOnUiThread { finish() }
            }

            override fun onAdFailedToShowFullScreenContent(error: FullScreenContentError) {
                Log.w("UniversalAds", "Rewarded show failed: $error")
                activity.runOnUiThread { finish() }
            }
        }
        val listener = object : OnUserEarnedRewardListener {
            override fun onUserEarnedReward(item: RewardItem) {
                activity.runOnUiThread {
                    if (rewardOnce.claim()) onEarned(item.amount, item.type)
                }
            }
        }
        return runCatching {
            ad.show(activity, listener)
            true
        }.getOrElse {
            Log.w("UniversalAds", "Rewarded show failed", it)
            finish()
            false
        }
    }

    fun onHostStopped(activity: Activity) {
        mutableHostForeground.value = false
        rewardedInterstitial.cancelIntro()
        if (!config.appOpenEnabled || activity.isChangingConfigurations || activity.isFinishing) return
        appOpen.onBackground(
            mutableReady.value && !privacyShowing && !interstitialShowing && !rewardedShowing &&
                !rewardedInterstitial.blocksFullScreen()
        )
    }

    fun onHostResumed(activity: Activity) {
        mutableHostForeground.value = true
        start(activity)
        preloadRewardedInterstitial()
        if (!config.appOpenEnabled) return
        val allowed = canPresentFullScreen(activity, requireFocus = false)
        appOpen.onForeground(activity, allowed, config.appOpenId)
        preloadAppOpen()
    }

    internal fun recordInlineAdClick() {
        mainHandler.post { appOpen.recordBannerClick() }
    }

    private fun preloadAppOpen() {
        val context = consentContext ?: return
        if (mutableReady.value && config.appOpenEnabled) appOpen.preload(context, config.appOpenId)
    }

    fun preloadInterstitial() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post { preloadInterstitial() }
            return
        }
        val context = consentContext ?: return
        if (!mutableReady.value || !config.interstitialEnabled || privacyShowing ||
            !canRequestAds(context) || loadingInterstitial || interstitial != null || interstitialShowing
        ) {
            return
        }
        loadingInterstitial = true
        val requestGeneration = consentState.value.generation
        Log.i("UniversalAds", "Interstitial request; mode=${config.mode}")
        InterstitialAd.load(
            AdRequest.Builder(config.interstitialId).build(),
            object : AdLoadCallback<InterstitialAd> {
                override fun onAdLoaded(ad: InterstitialAd) {
                    mainHandler.post {
                        if (consentGate.isCurrent(requestGeneration)) {
                            loadingInterstitial = false
                            if (canRequestAds(context)) {
                                interstitial = ad
                                interstitialLoadedAt = SystemClock.elapsedRealtime()
                                Log.i("UniversalAds", "Interstitial loaded")
                            }
                        }
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    mainHandler.post {
                        if (consentGate.isCurrent(requestGeneration)) {
                            interstitial = null
                            loadingInterstitial = false
                            Log.w("UniversalAds", "Interstitial unavailable: ${error.code}")
                        }
                    }
                }
            }
        )
    }

    fun preloadRewarded() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post { preloadRewarded() }
            return
        }
        val context = consentContext ?: return
        if (!mutableReady.value || !config.rewardedEnabled || loadingRewarded ||
            rewarded != null || rewardedShowing ||
            !canRequestAds(context)
        ) {
            return
        }
        loadingRewarded = true
        val requestGeneration = consentState.value.generation
        Log.i("UniversalAds", "Rewarded request; mode=${config.mode}")
        RewardedAd.load(
            AdRequest.Builder(config.rewardedId).build(),
            object : AdLoadCallback<RewardedAd> {
                override fun onAdLoaded(ad: RewardedAd) {
                    mainHandler.post {
                        if (consentGate.isCurrent(requestGeneration)) {
                            loadingRewarded = false
                            if (canRequestAds(context)) {
                                rewarded = ad
                                rewardedLoadedAt = SystemClock.elapsedRealtime()
                                Log.i("UniversalAds", "Rewarded loaded")
                            }
                        }
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    mainHandler.post {
                        if (consentGate.isCurrent(requestGeneration)) {
                            rewarded = null
                            loadingRewarded = false
                            Log.w("UniversalAds", "Rewarded unavailable: ${error.code}")
                        }
                    }
                }
            }
        )
    }
}
