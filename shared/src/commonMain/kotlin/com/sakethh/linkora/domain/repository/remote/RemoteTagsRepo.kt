package com.sakethh.linkora.domain.repository.remote

import com.sakethh.linkora.data.remote.dto.server.IDBasedDTO
import com.sakethh.linkora.data.remote.dto.server.NewItemResponseDTO
import com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse
import com.sakethh.linkora.data.remote.dto.server.tag.CreateTagDTO
import com.sakethh.linkora.data.remote.dto.server.tag.RenameTagDTO
import com.sakethh.linkora.domain.Result
import kotlinx.coroutines.flow.Flow

interface RemoteTagsRepo {
    suspend fun createATag(
        createTagDTO: com.sakethh.linkora.data.remote.dto.server.tag.CreateTagDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.NewItemResponseDTO>>

    suspend fun renameATag(
        renameTagDTO: com.sakethh.linkora.data.remote.dto.server.tag.RenameTagDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun deleteATag(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>
}
