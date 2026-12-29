package com.sakethh.linkora.data.remote.dto.server

import kotlinx.serialization.Serializable

@Serializable
data class CopyItemsHTTPResponseDTO(
    val folders: List<com.sakethh.linkora.data.remote.dto.server.CopiedFolderResponse>,
    val linkIds: Map<Long, Long>,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
    val eventTimestamp: Long,
)

@Serializable
data class CopiedFolderResponse(
    val currentFolder: com.sakethh.linkora.data.remote.dto.server.CurrentFolder,
    val links: List<com.sakethh.linkora.data.remote.dto.server.FolderLink>,
)

@Serializable
data class CopyItemsSocketResponseDTO(
    val eventTimestamp: Long,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
)
