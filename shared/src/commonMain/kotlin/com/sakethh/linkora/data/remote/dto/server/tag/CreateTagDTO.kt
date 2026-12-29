package com.sakethh.linkora.data.remote.dto.server.tag

import com.sakethh.linkora.data.remote.dto.server.Correlation
import kotlinx.serialization.Serializable

@Serializable
data class CreateTagDTO(
    val name: String,
    val eventTimestamp: Long,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
    val offlineSyncItemId: Long = 0,
)
