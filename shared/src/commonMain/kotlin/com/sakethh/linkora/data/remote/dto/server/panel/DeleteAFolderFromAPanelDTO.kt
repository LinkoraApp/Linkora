package com.sakethh.linkora.data.remote.dto.server.panel

import com.sakethh.linkora.data.remote.dto.server.Correlation
import kotlinx.serialization.Serializable

@Serializable
data class DeleteAFolderFromAPanelDTO(
    val panelId: Long,
    val folderID: Long,
    val eventTimestamp: Long,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
)
