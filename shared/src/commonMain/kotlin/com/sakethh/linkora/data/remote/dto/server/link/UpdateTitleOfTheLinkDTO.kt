package com.sakethh.linkora.data.remote.dto.server.link

import com.sakethh.linkora.data.remote.dto.server.Correlation
import kotlinx.serialization.Serializable

@Serializable
data class UpdateTitleOfTheLinkDTO(
    val linkId: Long,
    val newTitleOfTheLink: String,
    val eventTimestamp: Long,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
)
