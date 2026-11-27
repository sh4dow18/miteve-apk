package app.miteve.presentation.feature.appinfo

import androidx.lifecycle.ViewModel
import app.vercel.miteve.twa.BuildConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class AppInfoUiState(
    val name: String = "Miteve",
    val version: String = BuildConfig.VERSION_NAME,
    val lastUpdate: String = "Mayo 2026",
    val githubUrl: String = "https://github.com/sh4dow18/miteve-web",
    val description: String = "Miteve es una plataforma de streaming para ver películas y series en un solo lugar a través de internet, con experiencia moderna e intuitiva.",
    val audience: String = "Usuarios que buscan streaming centralizado sin múltiples suscripciones.",
    val problem: String = "Elimina la necesidad de navegar entre múltiples plataformas para encontrar contenido, ofreciendo un catálogo unificado con reproducción directa.",
    val benefit: String = "Acceso inmediato al catálogo con alta calidad y navegación optimizada.",
    val frontend: List<String> = listOf("Next.js 16", "React 19", "TypeScript", "Tailwind CSS v4", "Framer Motion", "Lucide Icons", "Vitest"),
    val backend: List<String> = listOf("Next.js API Routes", "TMDB API"),
    val deployment: List<String> = listOf("Vercel", "Android TWA"),
    val license: String = "MIT",
)

@HiltViewModel
class AppInfoViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(AppInfoUiState())
    val uiState: StateFlow<AppInfoUiState> = _uiState.asStateFlow()
}
