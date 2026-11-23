package app.miteve.presentation

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.miteve.core.device.isTvDevice
import app.miteve.core.ui.theme.MiteveTheme

class MobileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val deepLinkIntent: Intent? = intent
        setContent {
            MiteveTheme {
                MiteveApp(
                    isTv = isTvDevice(this),
                    deepLinkIntent = deepLinkIntent,
                )
            }
        }
    }
}
