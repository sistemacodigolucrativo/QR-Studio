package br.com.universalbuild.core.ads

import android.util.Log
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError

/** A bottom-anchored adaptive banner, never drawn above functional content. */
@Composable
fun AdMobFooter(modifier: Modifier = Modifier) {
    val ready by AdMobRuntime.ready.collectAsState()
    val consent by AdMobRuntime.consentState.collectAsState()
    val suppressed by AdMobRuntime.bannerSuppressed.collectAsState()
    val config = AdMobRuntime.settings
    if (!ready || !consent.allowed || !config.bannerEnabled) return
    val context = LocalContext.current
    val preview = LocalInspectionMode.current
    val width = (LocalConfiguration.current.screenWidthDp - 24).coerceAtLeast(1)
    val adView = remember(context, consent.generation) { AdView(context) }
    DisposableEffect(adView) { onDispose { adView.destroy() } }
    LaunchedEffect(adView, config.bannerId, width, preview) {
        if (!preview && AdMobRuntime.canRequestAds(context)) {
            val size = AdSize.getLargeAnchoredAdaptiveBannerAdSize(context, width)
            val request = BannerAdRequest.Builder(config.bannerId, size).build()
            val callback = object : AdLoadCallback<BannerAd> {
                override fun onAdLoaded(ad: BannerAd) {
                    val current = AdMobRuntime.consentState.value
                    if (current.generation != consent.generation || !current.allowed) return
                    ad.adEventCallback = object : BannerAdEventCallback {
                        override fun onAdClicked() {
                            AdMobRuntime.recordInlineAdClick()
                        }
                    }
                    Log.i("UniversalAds", "Banner loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w("UniversalAds", "Banner unavailable: ${error.code}: ${error.message}")
                }
            }
            Log.i("UniversalAds", "Banner request; mode=${config.mode}")
            adView.loadAd(request, callback)
        }
    }
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        key(adView) {
            AndroidView(
                modifier = Modifier.wrapContentHeight(),
                factory = { adView },
                update = { it.visibility = if (suppressed) View.INVISIBLE else View.VISIBLE }
            )
        }
    }
}
