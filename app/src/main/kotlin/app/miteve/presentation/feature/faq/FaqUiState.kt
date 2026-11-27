package app.miteve.presentation.feature.faq

data class FaqItem(
    val id: String,
    val category: String,
    val question: String,
    val answer: String,
)

val FAQ_CATEGORIES = listOf("Todas", "Cuenta", "Perfiles", "Reproduccion", "Soporte", "Contenido")

val FAQ_ITEMS = listOf(
    FaqItem(
        id = "account-plan",
        category = "Cuenta",
        question = "¿Cómo puedo cambiar mi plan de suscripción?",
        answer = "Puedes cambiar tu plan en cualquier momento desde la sección de Cuenta > Suscripción. Los cambios se aplicarán en el siguiente ciclo de facturación.",
    ),
    FaqItem(
        id = "profiles-limit",
        category = "Perfiles",
        question = "¿Cuántos perfiles puedo crear?",
        answer = "Puedes crear hasta 5 perfiles por cuenta para personalizar recomendaciones y controlar el historial por usuario.",
    ),
    FaqItem(
        id = "playback-offline",
        category = "Reproduccion",
        question = "¿Puedo descargar contenido para ver sin conexión?",
        answer = "Sí, en la app puedes descargar películas y episodios desde su detalle con Wi-Fi y verlos en Descargas.",
    ),
    FaqItem(
        id = "support-report",
        category = "Soporte",
        question = "¿Cómo reporto un problema técnico?",
        answer = "Ve a Cuenta > Reportar problema y describe lo ocurrido. Revisamos los reportes en orden de prioridad.",
    ),
    FaqItem(
        id = "content-updates",
        category = "Contenido",
        question = "¿Cada cuánto se actualiza el catálogo?",
        answer = "Incorporamos nuevos títulos de manera semanal y destacamos estrenos en inicio y próximamente.",
    ),
)

data class FaqUiState(
    val activeCategory: String = "Todas",
    val openItemId: String = FAQ_ITEMS.firstOrNull()?.id.orEmpty(),
    val items: List<FaqItem> = FAQ_ITEMS,
)

sealed interface FaqIntent {
    data class Category(val name: String) : FaqIntent

    data class Toggle(val id: String) : FaqIntent
}
