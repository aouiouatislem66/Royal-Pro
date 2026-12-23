package com.m3u.smartphone

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.m3u.core.foundation.royal.debug.RoyalCrashReport
import com.m3u.core.foundation.royal.debug.RoyalDebugCrashStore
import com.m3u.core.foundation.royal.ui.EXTRA_ROYAL_SHOW_CRASH_GUARD
import com.m3u.core.foundation.royal.ui.EXTRA_ROYAL_SKIP_SPLASH
import com.m3u.core.foundation.royal.ui.ProvideRoyalDeviceUiProfile
import com.m3u.core.foundation.royal.ui.RoyalDebugCrashGuardScreen
import com.m3u.core.foundation.royal.ui.RoyalDeviceUiClassifier
import com.m3u.core.foundation.royal.ui.enforceRoyalLandscape
import com.m3u.core.foundation.royal.ui.exitApplicationCleanly
import com.m3u.smartphone.ui.AppViewModel
import com.m3u.smartphone.ui.common.helper.Helper
import com.m3u.smartphone.ui.common.internal.Toolkit
import com.m3u.smartphone.ui.royal.SmartphoneRoyalRoot
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val viewModel: AppViewModel by viewModels()

    private val helper: Helper = Helper(this)
    private var skipSplash by mutableStateOf(false)
    private var pendingCrash by mutableStateOf<RoyalCrashReport?>(null)

    private fun applyRoyalFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onResume() {
        super.onResume()
        helper.applyConfiguration()
        applyRoyalFullscreen()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyRoyalFullscreen()
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        helper.applyConfiguration()
        applyRoyalFullscreen()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action != Intent.ACTION_MAIN && intent.getBooleanExtra(EXTRA_ROYAL_SKIP_SPLASH, false)) {
            intent.removeExtra(EXTRA_ROYAL_SKIP_SPLASH)
            skipSplash = true
        }
        if (BuildConfig.DEBUG && intent.getBooleanExtra(EXTRA_ROYAL_SHOW_CRASH_GUARD, false)) {
            pendingCrash = RoyalDebugCrashStore.readPendingCrash(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        enforceRoyalLandscape(this)
        val isExplicitChangePlaylistHandoff = intent?.action != Intent.ACTION_MAIN &&
                savedInstanceState == null &&
                intent?.getBooleanExtra(EXTRA_ROYAL_SKIP_SPLASH, false) == true
        if (isExplicitChangePlaylistHandoff) {
            intent?.removeExtra(EXTRA_ROYAL_SKIP_SPLASH)
        }
        skipSplash = isExplicitChangePlaylistHandoff
        val startupUiProfile = RoyalDeviceUiClassifier.classify(this)
        Log.d(
            "RoyalStartup",
            "onCreate variant=unified isTv=${startupUiProfile.isTv} " +
                    "density=${startupUiProfile.densityBucket.label} " +
                    "swdp=${startupUiProfile.smallestScreenWidthDp} " +
                    "action=${intent?.action} skipSplash=$skipSplash ts=${System.currentTimeMillis()}",
        )
        if (BuildConfig.DEBUG) {
            pendingCrash = RoyalDebugCrashStore.readPendingCrash(this)
        }
        super.onCreate(savedInstanceState)
        applyRoyalFullscreen()
        setContent {
            val crashReport = if (BuildConfig.DEBUG) pendingCrash else null
            if (crashReport != null) {
                RoyalDebugCrashGuardScreen(
                    report = crashReport,
                    onContinueToSplash = {
                        RoyalDebugCrashStore.clearPendingCrash(this@MainActivity)
                        pendingCrash = null
                        skipSplash = false
                    },
                    onContinueToChangePlaylist = {
                        RoyalDebugCrashStore.clearPendingCrash(this@MainActivity)
                        pendingCrash = null
                        startActivity(Intent(this@MainActivity, ChangePlaylistActivity::class.java))
                        finish()
                    },
                    onExitApp = {
                        RoyalDebugCrashStore.clearPendingCrash(this@MainActivity)
                        pendingCrash = null
                        exitApplicationCleanly(this@MainActivity)
                    },
                )
            } else {
                Toolkit(helper = helper, alwaysUseDarkTheme = true) {
                    ProvideRoyalDeviceUiProfile {
                        SmartphoneRoyalRoot(
                            appViewModel = viewModel,
                            skipSplash = skipSplash,
                        )
                    }
                }
            }
        }
    }
}