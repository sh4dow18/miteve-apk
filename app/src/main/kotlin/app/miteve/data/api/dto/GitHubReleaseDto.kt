package app.miteve.data.api.dto

import com.google.gson.annotations.SerializedName

data class GitHubReleaseDto(
    @SerializedName("tag_name") val tagName: String? = null,
    @SerializedName("body") val notes: String? = null,
    @SerializedName("assets") val assets: List<GitHubAssetDto>? = null,
)

data class GitHubAssetDto(
    @SerializedName("name") val name: String? = null,
    @SerializedName("browser_download_url") val downloadUrl: String? = null,
)
