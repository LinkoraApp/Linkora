package com.sakethh.linkora.data.remote.dto.server.link

import com.sakethh.linkora.data.remote.dto.server.Correlation
import com.sakethh.linkora.domain.LinkType
import com.sakethh.linkora.domain.MediaType
import kotlinx.serialization.Serializable

@Serializable
data class AddLinkDTO(
    val linkType: LinkType,
    val title: String,
    val url: String,
    val baseURL: String,
    val imgURL: String,
    val note: String,
    val idOfLinkedFolder: Long?,
    val userAgent: String?,
    val markedAsImportant: Boolean,
    val mediaType: MediaType,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
    val eventTimestamp: Long,
    val tags: List<Long>,
    val offlineSyncItemId: Long = 0,
)
