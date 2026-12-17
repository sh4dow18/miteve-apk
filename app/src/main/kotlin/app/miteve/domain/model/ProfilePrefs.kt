package app.miteve.domain.model

/**
 * Per-profile settings mirror of the web (autoSkip, lowQuality, disableSubtitles,
 * adultProfile, allowPersonalizedRecommendations). Persisted in DataStore
 * (see [TokenStore][app.miteve.data.store.TokenStore]).
 *
 * Actual wiring in the app:
 * - [LOW_QUALITY_SD]: initial SD quality of the player (lowest-height variant
 *   of the manifest via explicit override, never a fixed cap).
 * - [SUBTITLES_OFF]: player starts without subtitles.
 * - [PERSONALIZED_RECS]: shows/hides the "Recommended for you" row on TV Home.
 * - [AUTO_SKIP]: the TV player skips intros only using EpisodeMetadata
 *   (begin/end); without metadata there is nothing to skip.
 * - [ADULT_PROFILE]: PENDING, only persisted. The backend does not expose an
 *   adult flag in the catalog, so there is nothing to filter yet.
 */
data class ProfilePrefs(
    val autoSkip: Boolean = false,
    val lowQualitySd: Boolean = false,
    val subtitlesOff: Boolean = false,
    val adultProfile: Boolean = false,
    val personalizedRecs: Boolean = true,
)

/** Individual [ProfilePrefs] field for toggles. */
enum class PrefField {
    AUTO_SKIP,
    LOW_QUALITY_SD,
    SUBTITLES_OFF,
    ADULT_PROFILE,
    PERSONALIZED_RECS,
}

/** Returns a copy with the given field inverted. */
fun ProfilePrefs.toggled(field: PrefField): ProfilePrefs = when (field) {
    PrefField.AUTO_SKIP -> copy(autoSkip = !autoSkip)
    PrefField.LOW_QUALITY_SD -> copy(lowQualitySd = !lowQualitySd)
    PrefField.SUBTITLES_OFF -> copy(subtitlesOff = !subtitlesOff)
    PrefField.ADULT_PROFILE -> copy(adultProfile = !adultProfile)
    PrefField.PERSONALIZED_RECS -> copy(personalizedRecs = !personalizedRecs)
}
