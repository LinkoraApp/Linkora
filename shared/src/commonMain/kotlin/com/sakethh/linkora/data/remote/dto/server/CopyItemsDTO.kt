package com.sakethh.linkora.data.remote.dto.server

import com.sakethh.linkora.domain.LinkType
import kotlinx.serialization.Serializable

@Serializable
data class CopyItemsDTO(
    val folders: List<com.sakethh.linkora.data.remote.dto.server.CopyFolderDTO>,
    val linkIds: Map<Long, Long>, // `key` belongs to this client, `value` belongs to server's db
    val linkType: LinkType,
    val newParentFolderId: Long,
    val eventTimestamp: Long,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
)
