package com.sakethh.linkora.data.remote.dto.server

import com.sakethh.linkora.domain.LinkType
import kotlinx.serialization.Serializable

@Serializable
data class MoveItemsDTO(
    val folderIds: List<Long>,
    val linkIds: List<Long>,
    val linkType: LinkType,
    val newParentFolderId: Long,
    val eventTimestamp: Long,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
)
