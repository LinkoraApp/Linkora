package com.sakethh.linkora.data.remote.dto.server.tag

import com.sakethh.linkora.data.remote.dto.server.Correlation
import kotlinx.serialization.Serializable

@Serializable
data class RenameTagDTO(
    val id: Long,
    val newName: String,
    val eventTimestamp: Long,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
)
