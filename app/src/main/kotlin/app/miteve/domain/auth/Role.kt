package app.miteve.domain.auth

enum class Role {
    ADMIN,
    USER,
    GUEST,
}

enum class Privilege(val value: String) {
    READ_ADMIN_PAGE("read-admin-page"),
}
