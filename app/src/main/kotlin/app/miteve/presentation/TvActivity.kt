package app.miteve.presentation

import android.content.Intent
import android.os.Bundle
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
        val deepLinkIntent: Intent? = intent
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
