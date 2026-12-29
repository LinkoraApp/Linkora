package com.sakethh.linkora.data.remote.dto.server.folder

import com.sakethh.linkora.data.remote.dto.server.Correlation
import kotlinx.serialization.Serializable

@Serializable
data class UpdateFolderNameDTO(
    val folderId: Long,
    val newFolderName: String,
    val eventTimestamp: Long,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
)
