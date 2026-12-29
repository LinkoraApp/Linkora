package com.sakethh.linkora.domain.repository.remote

import com.sakethh.linkora.data.remote.dto.server.IDBasedDTO
import com.sakethh.linkora.data.remote.dto.server.NewItemResponseDTO
import com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse
import com.sakethh.linkora.data.remote.dto.server.link.AddLinkDTO
import com.sakethh.linkora.data.remote.dto.server.link.DeleteDuplicateLinksDTO
import com.sakethh.linkora.data.remote.dto.server.link.LinkDTO
import com.sakethh.linkora.data.remote.dto.server.link.UpdateNoteOfALinkDTO
import com.sakethh.linkora.data.remote.dto.server.link.UpdateTitleOfTheLinkDTO
import com.sakethh.linkora.domain.Result
import kotlinx.coroutines.flow.Flow

interface RemoteLinksRepo {
    suspend fun addANewLink(
        addLinkDTO: com.sakethh.linkora.data.remote.dto.server.link.AddLinkDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.NewItemResponseDTO>>

    suspend fun deleteALink(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun updateLinkTitle(
        updateTitleOfTheLinkDTO:
            com.sakethh.linkora.data.remote.dto.server.link.UpdateTitleOfTheLinkDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun updateALinkNote(
        updateNoteOfALinkDTO: com.sakethh.linkora.data.remote.dto.server.link.UpdateNoteOfALinkDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun archiveALink(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun unArchiveALink(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun markALinkAsImp(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun markALinkAsNonImp(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun updateLink(
        linkDTO: com.sakethh.linkora.data.remote.dto.server.link.LinkDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun deleteDuplicateLinks(
        deleteDuplicateLinksDTO:
            com.sakethh.linkora.data.remote.dto.server.link.DeleteDuplicateLinksDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun forceSetDefaultFolderToInternalIds():
        Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>
}
