package app.miteve.domain.model

data class ReleaseInfo(
    val tagName: String,
    val notes: String?,
    val apkUrl: String?,
)

sealed interface UpdateCheckResult {
    data object UpToDate : UpdateCheckResult
    data class UpdateAvailable(
        val version: String,
        val notes: String,
        val apkUrl: String,
    ) : UpdateCheckResult
    data object Unknown : UpdateCheckResult
}

sealed interface UpdateDownloadStatus {
    data class Running(val percent: Int) : UpdateDownloadStatus
    data object Success : UpdateDownloadStatus
    data object Failed : UpdateDownloadStatus
}

/** SemVer comparison on major.minor.patch, with optional leading "v". */
object SemVer {
    private val PATTERN = Regex("^v?(\\d+)\\.(\\d+)\\.(\\d+)$")

    fun versionOrNull(raw: String): String? {
        val parsed = parse(raw) ?: return null
        return "${parsed.first}.${parsed.second}.${parsed.third}"
    }

    fun isNewer(candidate: String, current: String): Boolean {
        val remote = parse(candidate) ?: return false
        val local = parse(current) ?: return false
        return compare(remote, local) > 0
    }

    private fun parse(raw: String): Triple<Int, Int, Int>? {
        val match = PATTERN.matchEntire(raw.trim()) ?: return null
        val major = match.groupValues[1].toIntOrNull() ?: return null
        val minor = match.groupValues[2].toIntOrNull() ?: return null
        val patch = match.groupValues[3].toIntOrNull() ?: return null
        return Triple(major, minor, patch)
    }

    private fun compare(a: Triple<Int, Int, Int>, b: Triple<Int, Int, Int>): Int {
        if (a.first != b.first) return a.first.compareTo(b.first)
        if (a.second != b.second) return a.second.compareTo(b.second)
        return a.third.compareTo(b.third)
    }
}
