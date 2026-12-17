# Code Style

> Kotlin + Compose conventions for MiTeVe-APK (single APK, phone + TV).

---

## Base rules

- **ktfmt** as formatter (see skill `kotlin-format-android`): import order, naming, no wildcards except Compose.
- Explicit types in public APIs; `val` by default; small single-responsibility functions.
- Code and comments in **English**; docs and issues in **Spanish**.
- No `!!` unless justified; prefer `Result<T>` + `ErrorHandler` with Snackbar (see `error-handling-android`).

---

## Compose structure (see `compose-structure`)

Every Screen follows **route → state → ViewModel → content**:

```kotlin
// UiState + Intent in feature/downloads/
data class DownloadsUiState(
  val items: List<DownloadItem> = emptyList(),
  val isLoading: Boolean = false,
  val error: String? = null
)

sealed interface DownloadsIntent {
  data object Retry : DownloadsIntent
  data class Pause(val id: String) : DownloadsIntent
}
```

```kotlin
@Composable
fun DownloadsScreen(
  onNavigate: (String) -> Unit,
  viewModel: DownloadsViewModel = hiltViewModel()
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  DownloadsContent(state = state, onIntent = viewModel::onIntent, ...)
}

@Composable
private fun DownloadsContent(
  state: DownloadsUiState,
  onIntent: (DownloadsIntent) -> Unit,
  ...
) { /* content */ }
```

- The **Screen** only renders `UiState`; the **ViewModel** owns the state and the `Intent`s.
- The same `ViewModel` + `UiState` is shared between `DownloadsScreen` (Mobile, touch)
  and `DownloadsTvScreen` (TV, D-pad). Only the presentation layer changes.

---

## Theming (see `compose-theming`)

- Material3 dark theme parity with miteve-web (`#141414`), centralized tokens in `core/ui/theme/`.
- No hardcoded colors in features; use `MaterialTheme.colorScheme` + tokens.

---

## TV (see `compose-tv-pattern`)

- `androidx.tv` foundation/material; focus always visible (`onFocusChanged` + border/scale).
- 100% D-pad navigation: verify up/down/left/right + OK + Back on every screen.
- Respect **overscan** (safe margins ~5% / 27dp) and the `android:banner` on `TvActivity`.
- Example: `PlayerTvScreen` uses the same controls as `PlayerMobileScreen` but with
  focusable `TvButton`s and initial `focusRequester` on Play/Pause.

---

## Architecture (see `player-offline`, `room-sync`)

```text
presentation (Mobile + TV) ──▶ domain ◀── data
```

- `presentation/`: Activities (`MobileActivity`, `TvActivity`), the shared nav graph (`MiteveNavGraph`), Screens, ViewModels.
- `domain/`: use cases + models (no Android dependencies).
- `data/`: Retrofit (`BuildConfig.API_HOST`), Room, DataStore, Media3, WorkManager.

Offline example (`player-offline` + `room-sync` + `download-manager-ux`):

```kotlin
// domain: EnqueueMovieDownloadUseCase / EnqueueEpisodeDownloadUseCase → data: DownloadRepository (Room + WorkManager + Media3)
class EnqueueMovieDownloadUseCase @Inject constructor(
  private val repository: DownloadRepository
) {
  suspend operator fun invoke(
    contentId: String,
    title: String,
    cover: String,
    remoteUrl: String = "",
    quality: String = DOWNLOAD_QUALITY_SD,
    description: String = ""
  ): ApiResult<Unit> =
    repository.enqueueMovie(contentId, title, cover, remoteUrl, quality, description)
}

class EnqueueEpisodeDownloadUseCase @Inject constructor(
  private val repository: DownloadRepository
) {
  suspend operator fun invoke(
    contentId: String,
    title: String,
    cover: String,
    remoteUrl: String,
    season: Int,
    episode: Int,
    episodeTitle: String,
    quality: String = DOWNLOAD_QUALITY_SD,
    description: String = ""
  ): ApiResult<Unit> =
    repository.enqueueEpisode(contentId, title, cover, remoteUrl, season, episode, episodeTitle, quality, description)
}
```

---

## Checklist before committing

- [ ] ktfmt applied, no new warnings
- [ ] Phone/TV parity verified (or justification per `parity-phone-tv`)
- [ ] D-pad focus + overscan OK on TV
- [ ] `./gradlew app:assembleDevDebug` green
