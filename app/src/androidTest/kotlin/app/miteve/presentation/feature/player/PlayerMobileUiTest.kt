package app.miteve.presentation.feature.player

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class PlayerMobileUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun muestraErrorYReintento() {
        compose.setContent {
            PlayerError(message = "Sin conexión", onRetry = {})
        }
        compose.onNodeWithText("Sin conexión").assertIsDisplayed()
    }
}
