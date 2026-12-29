package com.sakethh.linkora.data.remote.dto.server

import kotlinx.serialization.Serializable

@Serializable
data class IDBasedDTO(
    val id: Long,
    val eventTimestamp: Long,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
)
