package app.miteve.presentation.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class DownloadButtonTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun muestraDescargarCuandoIdle() {
        compose.setContent {
            DownloadButton(
                state = "IDLE",
                progress = 0,
                onDownload = {},
                onRemove = {},
            )
        }
        compose.onNodeWithText("Descargar").assertIsDisplayed()
    }

    @Test
    fun muestraProgresoCuandoDownloading() {
        compose.setContent {
            DownloadButton(
                state = "DOWNLOADING",
                progress = 42,
                onDownload = {},
                onRemove = {},
                onPause = {},
                onResume = {},
            )
        }
        compose.onNodeWithText("Descargando 42% II").assertIsDisplayed()
    }
}
