package com.m3u.tv

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import com.m3u.core.foundation.royal.debug.RoyalCrashReport
import com.m3u.core.foundation.royal.debug.RoyalDebugCrashStore
import com.m3u.core.foundation.royal.ui.EXTRA_ROYAL_SHOW_CRASH_GUARD
import com.m3u.core.foundation.royal.ui.RoyalDebugCrashGuardScreen
import com.m3u.core.foundation.royal.ui.enforceRoyalLandscape
import com.m3u.core.foundation.royal.ui.exitApplicationCleanly
import com.m3u.tv.royal.TvRoyalRoot
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var permissionsReady by mutableStateOf(false)
    private var pendingCrash by mutableStateOf<RoyalCrashReport?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (BuildConfig.DEBUG && intent.getBooleanExtra(EXTRA_ROYAL_SHOW_CRASH_GUARD, false)) {
            pendingCrash = RoyalDebugCrashStore.readPendingCrash(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d(STARTUP_LOG_TAG, "onCreate ts=${System.currentTimeMillis()} activity=TvMainActivity")
        enforceRoyalLandscape(this)
        if (BuildConfig.DEBUG) {
            pendingCrash = RoyalDebugCrashStore.readPendingCrash(this)
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        checkStartupPermissions()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = TvColors.Focus,
                    onPrimary = TvColors.OnFocus,
                    secondary = TvColors.Accent,
                    background = TvColors.Background,
                    onBackground = TvColors.TextPrimary,
                    surface = TvColors.Surface,
                    onSurface = TvColors.TextPrimary,
                    surfaceVariant = TvColors.SurfaceRaised,
                    onSurfaceVariant = TvColors.TextSecondary,
                ),
            ) {
                Box(Modifier.background(MaterialTheme.colorScheme.background)) {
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
                        TvRoyalRoot(permissionsReady = permissionsReady)
                    }
                }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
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
