package app.miteve.presentation.feature.admin

import app.miteve.domain.model.AdminBugReport
import app.miteve.domain.model.AdminContent
import app.miteve.domain.model.AdminNamed
import app.miteve.domain.model.AdminSuggested
import app.miteve.domain.model.AdminUser
import app.miteve.domain.model.Season

enum class AdminTab(val title: String) {
    CONTENT("Contenido"),
    CONTAINERS("Contenedores"),
    GENRES("Géneros"),
    EPISODES("Episodios"),
    BUGS("Bugs"),
    SUGGESTED("Sugeridos"),
    USERS("Usuarios"),
    ROLES("Roles"),
}

data class AdminUiState(
    val activeTab: AdminTab = AdminTab.CONTENT,
    val isLoading: Boolean = true,
    val message: String? = null,
    val contentItems: List<AdminContent> = emptyList(),
    val contentPage: Int = 0,
    val contentTotalPages: Int = 1,
    val contentQuery: String = "",
    val containers: List<AdminNamed> = emptyList(),
    val genres: List<AdminNamed> = emptyList(),
    val showNameDialog: Boolean = false,
    val dialogKind: String = "",
    val editingId: Long? = null,
    val editingName: String = "",
    val epQuery: String = "",
    val epResults: List<AdminContent> = emptyList(),
    val epContentId: String? = null,
    val epSeasons: List<Season> = emptyList(),
    val bugs: List<AdminBugReport> = emptyList(),
    val suggested: List<AdminSuggested> = emptyList(),
    val showStatusDialog: Boolean = false,
    val statusFor: String = "",
    val statusTargetId: Long = 0,
    val statusInput: String = "",
    val statusReason: String = "",
    val users: List<AdminUser> = emptyList(),
    val roles: List<AdminNamed> = emptyList(),
    val privileges: List<AdminNamed> = emptyList(),
    val showEpisodeDialog: Boolean = false,
    val editingEpisodeId: String? = null,
    val epNumber: String = "",
    val epTitle: String = "",
    val epDescription: String = "",
    val epBeginSummary: String = "",
    val epEndSummary: String = "",
    val epBeginIntro: String = "",
    val epEndIntro: String = "",
    val epBeginCredits: String = "",
    val savingEpisode: Boolean = false,
)

sealed interface AdminIntent {
    data class Tab(val tab: AdminTab) : AdminIntent

    data class ContentPage(val page: Int) : AdminIntent

    data class ContentSearch(val query: String) : AdminIntent

    data class EditName(val kind: String, val id: Long?, val name: String) : AdminIntent

    data class NameChange(val value: String) : AdminIntent

    data object SaveName : AdminIntent

    data object DismissDialog : AdminIntent

    data class EpisodeSearch(val query: String) : AdminIntent

    data class EpisodeSelect(val contentId: String) : AdminIntent

    data class EpisodeEdit(val episode: app.miteve.domain.model.Episode) : AdminIntent

    data class EpisodeInput(val field: String, val value: String) : AdminIntent

    data object SaveEpisode : AdminIntent

    data class OpenStatus(val kind: String, val id: Long) : AdminIntent

    data class StatusInput(val value: String) : AdminIntent

    data class StatusReason(val value: String) : AdminIntent

    data object ConfirmStatus : AdminIntent

    data object Retry : AdminIntent
}
