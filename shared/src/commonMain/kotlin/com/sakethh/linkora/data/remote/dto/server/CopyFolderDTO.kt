package com.sakethh.linkora.data.remote.dto.server

import kotlinx.serialization.Serializable

@Serializable
data class CopyFolderDTO(
    val currentFolder: com.sakethh.linkora.data.remote.dto.server.CurrentFolder,
    val links: List<com.sakethh.linkora.data.remote.dto.server.FolderLink>,
)

@Serializable
data class CurrentFolder(
    val newlyCopiedLocalId: Long,
    val parentOfNewlyCopiedLocalId: Long,
    val sourceRemoteId: Long,
    val sourceRemoteParentId: Long?,
    val isRootFolderForTheDestination: Boolean,
)

typealias FolderLink = com.sakethh.linkora.data.remote.dto.server.CurrentFolder
