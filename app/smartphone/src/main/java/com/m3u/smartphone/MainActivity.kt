package com.m3u.smartphone

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.m3u.core.foundation.royal.debug.RoyalCrashReport
import com.m3u.core.foundation.royal.debug.RoyalDebugCrashStore
import com.m3u.core.foundation.royal.ui.EXTRA_ROYAL_SHOW_CRASH_GUARD
import com.m3u.core.foundation.royal.ui.RoyalDebugCrashGuardScreen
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
    private var permissionsReady by mutableStateOf(false)
    private var pendingCrash by mutableStateOf<RoyalCrashReport?>(null)

    override fun onResume() {
        super.onResume()
        helper.applyConfiguration()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        helper.applyConfiguration()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (BuildConfig.DEBUG && intent.getBooleanExtra(EXTRA_ROYAL_SHOW_CRASH_GUARD, false)) {
            pendingCrash = RoyalDebugCrashStore.readPendingCrash(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d(STARTUP_LOG_TAG, "onCreate ts=${System.currentTimeMillis()} activity=SmartphoneMainActivity")
        installSplashScreen()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        enforceRoyalLandscape(this)
        if (BuildConfig.DEBUG) {
            pendingCrash = RoyalDebugCrashStore.readPendingCrash(this)
        }
        super.onCreate(savedInstanceState)
        checkStartupPermissions()
        setContent {
            val crashReport = if (BuildConfig.DEBUG) pendingCrash else null
            if (crashReport != null) {
                RoyalDebugCrashGuardScreen(
                    report = crashReport,
                    onContinueToSplash = {
                        RoyalDebugCrashStore.clearPendingCrash(this@MainActivity)
                        pendingCrash = null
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
                    SmartphoneRoyalRoot(
                        appViewModel = viewModel,
                        permissionsReady = permissionsReady,
                    )
                }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_STORAGE_PERMISSION) {
            val granted = grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
            Log.d(
                STARTUP_LOG_TAG,
                "permission_result ts=${System.currentTimeMillis()} granted=$granted",
            )
            permissionsReady = true
        }
    }

    private fun checkStartupPermissions() {
        val needsLegacyStoragePermission =
            Build.VERSION.SDK_INT in Build.VERSION_CODES.M..Build.VERSION_CODES.S_V2 &&
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                ) != PackageManager.PERMISSION_GRANTED

        if (needsLegacyStoragePermission) {
            Log.d(STARTUP_LOG_TAG, "permission_request ts=${System.currentTimeMillis()}")
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                REQUEST_STORAGE_PERMISSION,
            )
        } else {
            Log.d(STARTUP_LOG_TAG, "permission_ready ts=${System.currentTimeMillis()}")
            permissionsReady = true
        }
    }

    companion object {
        private const val STARTUP_LOG_TAG = "RoyalStartup"
        private const val REQUEST_STORAGE_PERMISSION = 1001
    }
}
