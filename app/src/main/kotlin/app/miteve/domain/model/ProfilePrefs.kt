package app.miteve.domain.model

/**
 * Ajustes por perfil espejo de la web (autoSkip, lowQuality, disableSubtitles,
 * adultProfile, allowPersonalizedRecommendations). Persisten en DataStore
 * (ver [TokenStore][app.miteve.data.store.TokenStore]).
 *
 * Cableado real en la app:
 * - [LOW_QUALITY_SD]: calidad SD inicial del player (variante de menor altura
 *   del manifiesto vía override explícito, nunca un cap fijo).
 * - [SUBTITLES_OFF]: player arranca sin subtítulos.
 * - [PERSONALIZED_RECS]: muestra/oculta la fila "Recomendado para ti" en Home TV.
 * - [AUTO_SKIP]: el player TV salta intros solo usando EpisodeMetadata
 *   (begin/end); sin metadatos no hay nada que saltar.
 * - [ADULT_PROFILE]: PENDIENTE, solo persiste. El backend no expone marca de
 *   adulto en el catálogo, así que no hay nada que filtrar todavía.
 */
data class ProfilePrefs(
    val autoSkip: Boolean = false,
    val lowQualitySd: Boolean = false,
    val subtitlesOff: Boolean = false,
    val adultProfile: Boolean = false,
    val personalizedRecs: Boolean = true,
)

/** Campo individual de [ProfilePrefs] para toggles. */
enum class PrefField {
    AUTO_SKIP,
    LOW_QUALITY_SD,
    SUBTITLES_OFF,
    ADULT_PROFILE,
    PERSONALIZED_RECS,
}

/** Devuelve una copia con el campo indicado invertido. */
fun ProfilePrefs.toggled(field: PrefField): ProfilePrefs = when (field) {
    PrefField.AUTO_SKIP -> copy(autoSkip = !autoSkip)
    PrefField.LOW_QUALITY_SD -> copy(lowQualitySd = !lowQualitySd)
    PrefField.SUBTITLES_OFF -> copy(subtitlesOff = !subtitlesOff)
    PrefField.ADULT_PROFILE -> copy(adultProfile = !adultProfile)
    PrefField.PERSONALIZED_RECS -> copy(personalizedRecs = !personalizedRecs)
}
