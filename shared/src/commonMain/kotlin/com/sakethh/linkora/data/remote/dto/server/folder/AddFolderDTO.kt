package com.sakethh.linkora.data.remote.dto.server.folder

import com.sakethh.linkora.data.remote.dto.server.Correlation
import kotlinx.serialization.Serializable

@Serializable
data class AddFolderDTO(
    val name: String,
    val note: String,
    val parentFolderId: Long?,
    val isArchived: Boolean,
    val eventTimestamp: Long,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
    val offlineSyncItemId: Long = 0,
)
