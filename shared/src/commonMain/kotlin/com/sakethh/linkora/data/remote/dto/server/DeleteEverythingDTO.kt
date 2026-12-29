package com.sakethh.linkora.data.remote.dto.server

import com.sakethh.linkora.utils.getSystemEpochSeconds
import kotlinx.serialization.Serializable

@Serializable
data class DeleteEverythingDTO(
    val eventTimestamp: Long = getSystemEpochSeconds(),
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
)
