package com.sakethh.linkora.domain.repository.remote

import com.sakethh.linkora.data.remote.dto.server.ArchiveMultipleItemsDTO
import com.sakethh.linkora.data.remote.dto.server.CopyItemsDTO
import com.sakethh.linkora.data.remote.dto.server.CopyItemsHTTPResponseDTO
import com.sakethh.linkora.data.remote.dto.server.MarkItemsRegularDTO
import com.sakethh.linkora.data.remote.dto.server.MoveItemsDTO
import com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse
import com.sakethh.linkora.domain.DeleteMultipleItemsDTO
import com.sakethh.linkora.domain.Result
import kotlinx.coroutines.flow.Flow

interface RemoteMultiActionRepo {
    suspend fun archiveMultipleItems(
        archiveMultipleItemsDTO: com.sakethh.linkora.data.remote.dto.server.ArchiveMultipleItemsDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun markItemsAsRegular(
        markItemsRegularDTO: com.sakethh.linkora.data.remote.dto.server.MarkItemsRegularDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun deleteMultipleItems(
        deleteMultipleItemsDTO: DeleteMultipleItemsDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun moveMultipleItems(
        moveItemsDTO: com.sakethh.linkora.data.remote.dto.server.MoveItemsDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun copyMultipleItems(
        copyItemsDTO: com.sakethh.linkora.data.remote.dto.server.CopyItemsDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.CopyItemsHTTPResponseDTO>>
}
