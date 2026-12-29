package com.sakethh.linkora.data.remote.dto.server.link

import com.sakethh.linkora.data.remote.dto.server.Correlation
import kotlinx.serialization.Serializable

@Serializable
data class DeleteDuplicateLinksDTO(
    val linkIds: List<Long>,
    val eventTimestamp: Long,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
)
