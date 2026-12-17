package app.miteve.presentation.feature.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.core.result.ApiResult
import app.miteve.domain.usecase.GetAdminContainersUseCase
import app.miteve.domain.usecase.GetAdminContentsUseCase
import app.miteve.domain.usecase.GetAdminGenresUseCase
import app.miteve.domain.usecase.GetAdminUsersUseCase
import app.miteve.domain.usecase.GetBugReportsUseCase
import app.miteve.domain.usecase.GetEpisodeMetadataUseCase
import app.miteve.domain.usecase.GetPrivilegesUseCase
import app.miteve.domain.usecase.GetRolesUseCase
import app.miteve.domain.usecase.GetSeasonsUseCase
import app.miteve.domain.usecase.GetSuggestedReportsUseCase
import app.miteve.domain.usecase.SaveContainerUseCase
import app.miteve.domain.usecase.SaveGenreUseCase
import app.miteve.domain.usecase.SearchContentsUseCase
import app.miteve.domain.usecase.UpdateBugStatusUseCase
import app.miteve.domain.usecase.UpdateEpisodeUseCase
import app.miteve.domain.usecase.UpdateSuggestedStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val getContents: GetAdminContentsUseCase,
    private val getContainers: GetAdminContainersUseCase,
    private val saveContainer: SaveContainerUseCase,
    private val getGenres: GetAdminGenresUseCase,
    private val saveGenre: SaveGenreUseCase,
    private val getBugs: GetBugReportsUseCase,
    private val updateBug: UpdateBugStatusUseCase,
    private val getSuggested: GetSuggestedReportsUseCase,
    private val updateSuggested: UpdateSuggestedStatusUseCase,
    private val getUsers: GetAdminUsersUseCase,
    private val getRoles: GetRolesUseCase,
    private val getPrivileges: GetPrivilegesUseCase,
    private val searchContents: SearchContentsUseCase,
    private val getSeasons: GetSeasonsUseCase,
    private val updateEpisode: UpdateEpisodeUseCase,
    private val getEpisodeMetadata: GetEpisodeMetadataUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()
    private var searchJob: Job? = null

    init {
        refreshAll()
    }

    fun onIntent(intent: AdminIntent) {
        when (intent) {
            is AdminIntent.Tab -> _uiState.update { it.copy(activeTab = intent.tab, message = null) }
            is AdminIntent.ContentPage -> loadContents(intent.page)
            is AdminIntent.ContentSearch -> {
                _uiState.update { it.copy(contentQuery = intent.query) }
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(400)
                    loadContents(0)
                }
            }
            is AdminIntent.EditName -> _uiState.update {
                it.copy(showNameDialog = true, dialogKind = intent.kind, editingId = intent.id, editingName = intent.name)
            }
            is AdminIntent.NameChange -> _uiState.update { it.copy(editingName = intent.value) }
            is AdminIntent.SaveName -> saveName()
            is AdminIntent.DismissDialog -> _uiState.update {
                it.copy(showNameDialog = false, showStatusDialog = false, showEpisodeDialog = false, savingEpisode = false)
            }
            is AdminIntent.EpisodeSearch -> {
                _uiState.update { it.copy(epQuery = intent.query, epContentId = null, epSeasons = emptyList()) }
                searchJob?.cancel()
                if (intent.query.trim().length >= 3) {
                    searchJob = viewModelScope.launch {
                        delay(400)
                        when (val r = searchContents(intent.query.trim())) {
                            is ApiResult.Success -> _uiState.update {
                                it.copy(
                                    epResults = r.data.map { c ->
                                        app.miteve.domain.model.AdminContent(c.id, c.title, c.year, c.type)
                                    },
                                )
                            }
                            else -> Unit
                        }
                    }
                } else {
                    _uiState.update { it.copy(epResults = emptyList()) }
                }
            }
            is AdminIntent.EpisodeSelect -> loadSeasons(intent.contentId)
            is AdminIntent.EpisodeEdit -> openEpisodeEditor(intent.episode)
            is AdminIntent.EpisodeInput -> updateEpisodeField(intent.field, intent.value)
            is AdminIntent.SaveEpisode -> saveEpisode()
            is AdminIntent.OpenStatus -> _uiState.update {
                it.copy(showStatusDialog = true, statusFor = intent.kind, statusTargetId = intent.id, statusInput = "", statusReason = "")
            }
            is AdminIntent.StatusInput -> _uiState.update { it.copy(statusInput = intent.value.filter(Char::isDigit).take(4)) }
            is AdminIntent.StatusReason -> _uiState.update { it.copy(statusReason = intent.value) }
            is AdminIntent.ConfirmStatus -> confirmStatus()
            is AdminIntent.Retry -> refreshAll()
        }
    }

    private fun refreshAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = null) }
            loadContents(0)
            coroutineScope {
                awaitAll(
                    async { loadContainers() },
                    async { loadGenres() },
                    async { loadBugs() },
                    async { loadSuggested() },
                    async { loadUsers() },
                    async { loadRoles() },
                    async { loadPrivileges() },
                )
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun loadContainers() {
        when (val r = getContainers()) {
            is ApiResult.Success -> _uiState.update { it.copy(containers = r.data) }
            is ApiResult.Error -> _uiState.update { it.copy(message = r.message) }
            else -> Unit
        }
    }

    private suspend fun loadGenres() {
        when (val r = getGenres()) {
            is ApiResult.Success -> _uiState.update { it.copy(genres = r.data) }
            is ApiResult.Error -> _uiState.update { it.copy(message = r.message) }
            else -> Unit
        }
    }

    private suspend fun loadBugs() {
        when (val r = getBugs()) {
            is ApiResult.Success -> _uiState.update { it.copy(bugs = r.data) }
            is ApiResult.Error -> _uiState.update { it.copy(message = r.message) }
            else -> Unit
        }
    }

    private suspend fun loadSuggested() {
        when (val r = getSuggested()) {
            is ApiResult.Success -> _uiState.update { it.copy(suggested = r.data) }
            is ApiResult.Error -> _uiState.update { it.copy(message = r.message) }
            else -> Unit
        }
    }

    private suspend fun loadUsers() {
        when (val r = getUsers()) {
            is ApiResult.Success -> _uiState.update { it.copy(users = r.data) }
            is ApiResult.Error -> _uiState.update { it.copy(message = r.message) }
            else -> Unit
        }
    }

    private suspend fun loadRoles() {
        when (val r = getRoles()) {
            is ApiResult.Success -> _uiState.update { it.copy(roles = r.data) }
            is ApiResult.Error -> _uiState.update { it.copy(message = r.message) }
            else -> Unit
        }
    }

    private suspend fun loadPrivileges() {
        when (val r = getPrivileges()) {
            is ApiResult.Success -> _uiState.update { it.copy(privileges = r.data) }
            is ApiResult.Error -> _uiState.update { it.copy(message = r.message) }
            else -> Unit
        }
    }

    private fun loadContents(page: Int) {
        viewModelScope.launch {
            val query = _uiState.value.contentQuery.trim()
            if (query.length >= 3) {
                when (val r = searchContents(query)) {
                    is ApiResult.Success -> _uiState.update {
                        it.copy(
                            contentItems = r.data.map { c ->
                                app.miteve.domain.model.AdminContent(c.id, c.title, c.year, c.type)
                            },
                            contentPage = 0,
                            contentTotalPages = 1,
                        )
                    }
                    is ApiResult.Error -> _uiState.update { it.copy(message = r.message) }
                    else -> Unit
                }
                return@launch
            }
            when (val r = getContents(page)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(contentItems = r.data.items, contentPage = r.data.page, contentTotalPages = r.data.totalPages)
                }
                is ApiResult.Error -> _uiState.update { it.copy(message = r.message) }
                else -> Unit
            }
        }
    }

    private fun saveName() {
        val s = _uiState.value
        val name = s.editingName.trim()
        if (name.length < 2) {
            _uiState.update { it.copy(message = "Mínimo 2 caracteres") }
            return
        }
        viewModelScope.launch {
            val result = if (s.dialogKind == "genre") {
                saveGenre(s.editingId, name)
            } else {
                saveContainer(s.editingId, name)
            }
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(showNameDialog = false, editingName = "", editingId = null) }
                    if (s.dialogKind == "genre") {
                        (getGenres() as? ApiResult.Success)?.let { _uiState.update { u -> u.copy(genres = it.data) } }
                    } else {
                        (getContainers() as? ApiResult.Success)?.let { _uiState.update { u -> u.copy(containers = it.data) } }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(message = result.message) }
                else -> Unit
            }
        }
    }

    private fun loadSeasons(contentId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(epContentId = contentId, epSeasons = emptyList()) }
            when (val r = getSeasons(contentId)) {
                is ApiResult.Success -> _uiState.update { it.copy(epSeasons = r.data) }
                is ApiResult.Error -> _uiState.update { it.copy(message = r.message) }
                else -> Unit
            }
        }
    }

    private fun openEpisodeEditor(episode: app.miteve.domain.model.Episode) {
        _uiState.update {
            it.copy(
                showEpisodeDialog = true,
                editingEpisodeId = episode.id,
                epNumber = episode.episodeNumber.toString(),
                epTitle = episode.title,
                epDescription = episode.description,
                epBeginSummary = "",
                epEndSummary = "",
                epBeginIntro = "",
                epEndIntro = "",
                epBeginCredits = "",
                message = null,
            )
        }
        // Prefill of existing bookmarks (best-effort, does not block the dialog).
        viewModelScope.launch {
            when (val r = getEpisodeMetadata(episode.id)) {
                is ApiResult.Success -> _uiState.update {
                    if (it.editingEpisodeId != episode.id) return@update it
                    it.copy(
                        epBeginIntro = r.data.beginIntro?.toString() ?: "",
                        epEndIntro = r.data.endIntro?.toString() ?: "",
                        epBeginCredits = r.data.beginCredits?.toString() ?: "",
                    )
                }
                else -> Unit
            }
        }
    }

    private fun updateEpisodeField(field: String, value: String) {
        _uiState.update {
            when (field) {
                "number" -> it.copy(epNumber = value.filter(Char::isDigit).take(4))
                "title" -> it.copy(epTitle = value)
                "description" -> it.copy(epDescription = value)
                "beginSummary" -> it.copy(epBeginSummary = value.filter(Char::isDigit).take(7))
                "endSummary" -> it.copy(epEndSummary = value.filter(Char::isDigit).take(7))
                "beginIntro" -> it.copy(epBeginIntro = value.filter(Char::isDigit).take(7))
                "endIntro" -> it.copy(epEndIntro = value.filter(Char::isDigit).take(7))
                "beginCredits" -> it.copy(epBeginCredits = value.filter(Char::isDigit).take(7))
                else -> it
            }
        }
    }

    private fun parseMarker(raw: String, label: String): Long? {
        if (raw.isBlank()) return null
        return raw.toLongOrNull() ?: throw IllegalArgumentException("$label debe ser un número entero")
    }

    private fun saveEpisode() {
        val s = _uiState.value
        val id = s.editingEpisodeId ?: return
        val number = s.epNumber.toIntOrNull()
        if (number == null || number < 0) {
            _uiState.update { it.copy(message = "Número de episodio inválido") }
            return
        }
        if (s.epTitle.isBlank()) {
            _uiState.update { it.copy(message = "El título no puede estar vacío") }
            return
        }
        val update = try {
            app.miteve.domain.model.EpisodeUpdate(
                episodeNumber = number,
                title = s.epTitle.trim(),
                description = s.epDescription.trim(),
                beginSummary = parseMarker(s.epBeginSummary, "Inicio de resumen"),
                endSummary = parseMarker(s.epEndSummary, "Fin de resumen"),
                beginIntro = parseMarker(s.epBeginIntro, "Inicio de intro"),
                endIntro = parseMarker(s.epEndIntro, "Fin de intro"),
                beginCredits = parseMarker(s.epBeginCredits, "Inicio de créditos"),
            )
        } catch (e: IllegalArgumentException) {
            _uiState.update { it.copy(message = e.message) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(savingEpisode = true) }
            when (val r = updateEpisode(id, update)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(showEpisodeDialog = false, savingEpisode = false, editingEpisodeId = null) }
                    s.epContentId?.let { loadSeasons(it) }
                }
                is ApiResult.Error -> _uiState.update { it.copy(savingEpisode = false, message = r.message) }
                is ApiResult.Loading -> _uiState.update { it.copy(savingEpisode = true) }
            }
        }
    }

    private fun confirmStatus() {
        val s = _uiState.value
        val statusId = s.statusInput.toLongOrNull()
        if (statusId == null) {
            _uiState.update { it.copy(message = "ID de estado inválido") }
            return
        }
        viewModelScope.launch {
            val result = if (s.statusFor == "bug") {
                updateBug(s.statusTargetId, statusId)
            } else {
                updateSuggested(s.statusTargetId, statusId, s.statusReason.ifBlank { null })
            }
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(showStatusDialog = false) }
                    if (s.statusFor == "bug") {
                        (getBugs() as? ApiResult.Success)?.let { _uiState.update { u -> u.copy(bugs = it.data) } }
                    } else {
                        (getSuggested() as? ApiResult.Success)?.let { _uiState.update { u -> u.copy(suggested = it.data) } }
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(message = result.message) }
                else -> Unit
            }
        }
    }
}
