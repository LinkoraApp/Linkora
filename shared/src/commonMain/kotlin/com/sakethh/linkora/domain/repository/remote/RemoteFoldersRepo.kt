package com.sakethh.linkora.domain.repository.remote

import com.sakethh.linkora.data.remote.dto.server.IDBasedDTO
import com.sakethh.linkora.data.remote.dto.server.NewItemResponseDTO
import com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse
import com.sakethh.linkora.data.remote.dto.server.folder.AddFolderDTO
import com.sakethh.linkora.data.remote.dto.server.folder.ChangeParentFolderDTO
import com.sakethh.linkora.data.remote.dto.server.folder.FolderDTO
import com.sakethh.linkora.data.remote.dto.server.folder.MarkSelectedFoldersAsRootDTO
import com.sakethh.linkora.data.remote.dto.server.folder.UpdateFolderNameDTO
import com.sakethh.linkora.data.remote.dto.server.folder.UpdateFolderNoteDTO
import com.sakethh.linkora.domain.Result
import kotlinx.coroutines.flow.Flow

interface RemoteFoldersRepo {
    // these function names are the same as the ones on the server-side, just to make lookup easier

    suspend fun createFolder(
        addFolderDTO: com.sakethh.linkora.data.remote.dto.server.folder.AddFolderDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.NewItemResponseDTO>>

    suspend fun updateFolder(
        folderDTO: com.sakethh.linkora.data.remote.dto.server.folder.FolderDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun deleteFolder(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun markAsArchive(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun markAsRegularFolder(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun changeParentFolder(
        changeParentFolderDTO:
            com.sakethh.linkora.data.remote.dto.server.folder.ChangeParentFolderDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun updateFolderName(
        updateFolderNameDTO: com.sakethh.linkora.data.remote.dto.server.folder.UpdateFolderNameDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun updateFolderNote(
        updateFolderNoteDTO: com.sakethh.linkora.data.remote.dto.server.folder.UpdateFolderNoteDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun deleteFolderNote(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun markSelectedFoldersAsRoot(
        markSelectedFoldersAsRootDTO:
            com.sakethh.linkora.data.remote.dto.server.folder.MarkSelectedFoldersAsRootDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>
}
