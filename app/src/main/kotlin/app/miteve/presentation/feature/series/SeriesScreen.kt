package app.miteve.presentation.feature.series

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.HeroSkeleton
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.RowCardsSkeleton
import app.miteve.core.ui.components.SkeletonPulse
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.core.ui.theme.MiteveMobileTypography
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.presentation.components.ContentRow
import app.miteve.presentation.components.HeroSection
import app.miteve.presentation.navigation.detailRoute
import app.miteve.presentation.navigation.playerRoute

@Composable
fun SeriesScreen(
    onNavigate: (String) -> Unit,
    viewModel: SeriesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MiteveMobileTypography,
    ) {
        SeriesContent(
            state = state,
            onIntent = viewModel::onIntent,
            onOpenDetail = { onNavigate(detailRoute(it)) },
            onPlay = { onNavigate(playerRoute(it)) },
        )
    }
}

@Composable
private fun SeriesContent(
    state: SeriesUiState,
    onIntent: (SeriesIntent) -> Unit,
    onOpenDetail: (String) -> Unit,
    onPlay: (String) -> Unit,
) {
    Crossfade(
        targetState = state.isLoading,
        animationSpec = tween(150),
        label = "skeleton-series",
    ) { loading ->
        if (loading) {
            // Skeleton mientras carga; Crossfade revela el contenido.
            SkeletonPulse {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    HeroSkeleton(
                        backdropHeight = 220.dp,
                        showActions = true,
                    )
                    Spacer(Modifier.height(16.dp))
                    RowCardsSkeleton(
                        cardWidth = MiteveDimens.CardWidthPhone,
                        cardHeight = 144.dp,
                        modifier = Modifier.padding(horizontal = MiteveDimens.ScreenPaddingPhone),
                    )
                    Spacer(Modifier.height(20.dp))
                    RowCardsSkeleton(
                        cardWidth = MiteveDimens.CardWidthPhone,
                        cardHeight = 144.dp,
                        modifier = Modifier.padding(horizontal = MiteveDimens.ScreenPaddingPhone),
                    )
                    Spacer(Modifier.height(20.dp))
                    RowCardsSkeleton(
                        cardWidth = MiteveDimens.CardWidthPhone,
                        cardHeight = 144.dp,
                        modifier = Modifier.padding(horizontal = MiteveDimens.ScreenPaddingPhone),
                    )
                }
            }
        } else {
            when {
                state.message != null && state.containers.isEmpty() -> MiteveError(
                    message = state.message,
                    onRetry = { onIntent(SeriesIntent.Retry) },
                )
                state.containers.isEmpty() -> MiteveEmpty(message = "No hay series por ahora")
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    state.hero?.let { hero ->
                        item(key = "hero") {
                            HeroSection(
                                content = hero,
                                onPlay = { onPlay(hero.id) },
                                onDetail = { onOpenDetail(hero.id) },
                            )
                        }
                    }
                    items(state.containers, key = { it.id }) { container ->
                        ContentRow(
                            title = container.name,
                            items = container.items,
                            onItemClick = onOpenDetail,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SeriesContentPreview() {
    MiteveTheme {
        SeriesContent(
            state = SeriesUiState(isLoading = false),
            onIntent = {},
            onOpenDetail = {},
            onPlay = {},
        )
    }
}
