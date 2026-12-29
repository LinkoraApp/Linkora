package com.sakethh.linkora.data.remote.dto.server.panel

import com.sakethh.linkora.data.remote.dto.server.Correlation
import kotlinx.serialization.Serializable

@Serializable
data class AddANewPanelDTO(
    val panelName: String,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
    val eventTimestamp: Long,
    val offlineSyncItemId: Long = 0,
)
