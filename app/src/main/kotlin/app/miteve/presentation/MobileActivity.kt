package app.miteve.presentation

import android.Manifest
import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.view.WindowManager
import androidx.core.content.ContextCompat
import app.miteve.core.device.isTvDevice
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.presentation.feature.player.PlayerPipState
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MobileActivity : ComponentActivity() {
    @Inject lateinit var pipState: PlayerPipState

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // On TV, entry via LAUNCHER (e.g. the "Abrir" button from the installer after
        // an update) would resolve to MobileActivity and its window would stay in phone
        // format: always redirect to TvActivity on TV devices.
        if (isTvDevice(this)) {
            startActivity(
                Intent(this, TvActivity::class.java).apply {
                    action = intent.action
                    data = intent.data
                    putExtras(intent)
                },
            )
            finish()
            return
        }
        // The app always stays awake (no sleep or screensaver)
        // while in the foreground, on both phone and TV.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        requestNotificationPermission()
        // Only pass a real deep link: the normal startup intent (MAIN, no data)
        // would make handleDeepLink return false and the app fall into not-found.
        val deepLinkIntent: Intent? = intent.takeIf { it.data != null }
        setContent {
            MiteveTheme {
                MiteveApp(
                    isTv = isTvDevice(this),
                    deepLinkIntent = deepLinkIntent,
                )
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // Phone only: enter PiP if playback is in progress. TV does not use PiP.
        if (!isTvDevice(this) && pipState.inPlayer && pipState.isPlaying) {
            try {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 9))
                    .build()
                enterPictureInPictureMode(params)
            } catch (_: Exception) {
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }
    }
}
