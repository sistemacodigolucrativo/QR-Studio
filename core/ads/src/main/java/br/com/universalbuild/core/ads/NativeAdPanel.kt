package br.com.universalbuild.core.ads

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest
import kotlinx.coroutines.delay

private const val NATIVE_CACHE_MS = 55 * 60 * 1000L

/** Optional content slot. No custom clicks, reward, or placeholder on no fill. */
@Composable
fun NativeAdPanel(modifier: Modifier = Modifier) {
    val ready by AdMobRuntime.ready.collectAsState()
    val consent by AdMobRuntime.consentState.collectAsState()
    val suppressed by AdMobRuntime.bannerSuppressed.collectAsState()
    val foreground by AdMobRuntime.hostForeground.collectAsState()
    val config = AdMobRuntime.settings
    if (!ready || !consent.allowed || !config.nativeEnabled || LocalInspectionMode.current) return
    val context = LocalContext.current
    var revision by remember(context, config.nativeId, consent.generation) { mutableStateOf(0) }
    var loaded by remember(context, config.nativeId, consent.generation, revision) { mutableStateOf<NativeAd?>(null) }
    val lease = remember(context, config.nativeId, consent.generation, revision) {
        NativeAdLease<NativeAd>({ loaded = it }, { it.destroy() })
    }
    var requested by remember(lease) { mutableStateOf(false) }
    DisposableEffect(lease) { onDispose { lease.close() } }
    LaunchedEffect(lease, foreground, suppressed) {
        if (!requested && foreground && !suppressed && AdMobRuntime.canRequestAds(context)) {
            requested = true
            requestNativeAd(context, config.nativeId, consent.generation, lease)
        }
    }
    LaunchedEffect(loaded) {
        if (loaded != null) {
            delay(NATIVE_CACHE_MS)
            lease.close()
            revision++
        }
    }
    loaded?.let { ad ->
        key(ad) {
            val scheme = MaterialTheme.colorScheme
            AndroidView(
                modifier = modifier.fillMaxWidth().padding(vertical = 24.dp),
                factory = { createNativeCard(it, ad) },
                onRelease = { it.destroy() },
                update = {
                    it.visibility = if (suppressed) View.INVISIBLE else View.VISIBLE
                    styleNativeCard(
                        it,
                        NativeAdCard(
                            scheme.surface.toArgb(),
                            scheme.onSurface.toArgb(),
                            scheme.outline.toArgb(),
                            scheme.primary.toArgb(),
                            scheme.onPrimary.toArgb()
                        )
                    )
                }
            )
        }
    }
}

private fun requestNativeAd(context: Context, unitId: String, generation: Long, lease: NativeAdLease<NativeAd>) {
    if (!AdMobRuntime.canRequestAds(context)) return
    val handler = Handler(Looper.getMainLooper())
    val request = NativeAdRequest.Builder(unitId, listOf(NativeAd.NativeAdType.NATIVE)).build()
    Log.i("UniversalAds", "Native request; mode=${AdMobRuntime.settings.mode}")
    NativeAdLoader.load(
        request,
        object : NativeAdLoaderCallback {
            override fun onNativeAdLoaded(nativeAd: NativeAd) {
                handler.post {
                    if (AdMobRuntime.consentState.value.generation == generation &&
                        AdMobRuntime.canRequestAds(context)
                    ) {
                        nativeAd.adEventCallback = object : NativeAdEventCallback {
                            override fun onAdClicked() {
                                AdMobRuntime.recordInlineAdClick()
                            }
                        }
                        lease.accept(nativeAd)
                        Log.i("UniversalAds", "Native loaded")
                    } else {
                        nativeAd.destroy()
                    }
                }
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                Log.w("UniversalAds", "Native unavailable: ${adError.code}")
            }
        }
    )
}
