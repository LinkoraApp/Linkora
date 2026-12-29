package com.sakethh.linkora.data.remote.dto.server

import kotlinx.serialization.Serializable

@Serializable
data class NewItemResponseDTO(
    val timeStampBasedResponse: com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse,
    val id: Long,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
)
