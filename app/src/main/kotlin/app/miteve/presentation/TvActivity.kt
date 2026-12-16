package app.miteve.presentation

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.miteve.core.device.isTvDevice
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.core.ui.theme.TvMiteveTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TvActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Simétrico a MobileActivity: en teléfono, TvActivity no debe quedar
        // como ventana de TV; redirigir a MobileActivity.
        if (!isTvDevice(this)) {
            startActivity(
                Intent(this, MobileActivity::class.java).apply {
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
        // Solo pasar deep link real (ver MobileActivity): sin data no hay deep link.
        val deepLinkIntent: Intent? = intent.takeIf { it.data != null }
        val tv = isTvDevice(this)
        setContent {
            if (tv) {
                // MiteveTheme primero: Scaffold/Snackbar son Material3 y necesitan su scheme oscuro.
                // TvMiteveTheme encima para los componentes androidx.tv.material3.
                MiteveTheme {
                    TvMiteveTheme {
                        MiteveApp(
                            isTv = true,
                            deepLinkIntent = deepLinkIntent,
                        )
                    }
                }
            } else {
                MiteveTheme {
                    MiteveApp(
                        isTv = false,
                        deepLinkIntent = deepLinkIntent,
                    )
                }
            }
        }
    }
}
