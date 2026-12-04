package br.com.universalbuild.kotlinmaster

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import br.com.universalbuild.core.ads.AdMobFooter
import br.com.universalbuild.core.ads.AdMobRuntime
import br.com.universalbuild.core.ads.RewardedWalletPanel
import br.com.universalbuild.core.designsystem.theme.MasterTheme

class MainActivity : ComponentActivity() {
    override fun onResume() {
        super.onResume()
        AdMobRuntime.onHostResumed(this)
    }

    override fun onStop() {
        AdMobRuntime.onHostStopped(this)
        super.onStop()
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        AdMobRuntime.start(this)
        setContent {
            val widthClass = calculateWindowSizeClass(this).widthSizeClass
            MasterTheme(brandColorHex = BuildConfig.BRAND_COLOR) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .navigationBarsPadding()
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        MasterNavigation(
                            isExpanded = widthClass >= WindowWidthSizeClass.Medium,
                            onNaturalBreak = { AdMobRuntime.showInterstitialAtNaturalBreak(this@MainActivity) }
                        )
                    }
                    RewardedWalletPanel(this@MainActivity)
                    val privacyRequired by AdMobRuntime.privacyOptionsRequired.collectAsState()
                    if (privacyRequired) {
                        TextButton(onClick = { AdMobRuntime.showPrivacyOptions(this@MainActivity) }) {
                            Text("Privacidade dos anúncios")
                        }
                    }
                    AdMobFooter(modifier = Modifier.padding(top = 16.dp))
                }
            }
        }
    }
}
