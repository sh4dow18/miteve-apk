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
        // En TV, la entrada por LAUNCHER (p. ej. el "Abrir" del instalador tras
        // un update) resolvería MobileActivity y su ventana quedaría en formato
        // teléfono: redirigir siempre a TvActivity en dispositivos TV.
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
        // La app siempre se mantiene despierta (sin sleep ni salvapantallas)
        // mientras esté en primer plano, en phone y en TV.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        requestNotificationPermission()
        // Solo pasar deep link real: el intent de arranque normal (MAIN, sin data)
        // haría que handleDeepLink devuelva false y la app caiga en not-found.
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
        // Solo phone: entrar a PiP si hay reproducción en curso. TV no usa PiP.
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
