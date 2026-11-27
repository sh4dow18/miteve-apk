package app.miteve.presentation.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import app.miteve.core.ui.theme.TvMiteveTheme
import app.miteve.testing.QA_CONTENT
import org.junit.Rule
import org.junit.Test

class ContentRowTvTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun rowTvMuestraTituloYCard() {
        compose.setContent {
            TvMiteveTheme {
                ContentRowTv(
                    title = "Novedades",
                    items = listOf(QA_CONTENT),
                    onItemClick = {},
                )
            }
        }
        compose.onNodeWithText("Novedades").assertIsDisplayed()
        compose.onNodeWithText("Dune").assertIsDisplayed()
    }
}
