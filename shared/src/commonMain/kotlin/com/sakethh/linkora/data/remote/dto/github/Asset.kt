package com.sakethh.linkora.data.remote.dto.github

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Asset(
    @SerialName("browser_download_url") val directDownloadURL: String,
)
