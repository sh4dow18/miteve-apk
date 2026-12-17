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
        // Symmetric to MobileActivity: on phone, TvActivity must not stay
        // as a TV window; redirect to MobileActivity.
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
        // The app always stays awake (no sleep or screensaver)
        // while in the foreground, on both phone and TV.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // Only pass a real deep link (see MobileActivity): without data there is no deep link.
        val deepLinkIntent: Intent? = intent.takeIf { it.data != null }
        val tv = isTvDevice(this)
        setContent {
            if (tv) {
                // MiteveTheme first: Scaffold/Snackbar are Material3 and need its dark scheme.
                // TvMiteveTheme on top for the androidx.tv.material3 components.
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
