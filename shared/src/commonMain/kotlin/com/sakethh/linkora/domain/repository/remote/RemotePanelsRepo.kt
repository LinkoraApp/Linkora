package com.sakethh.linkora.domain.repository.remote

import com.sakethh.linkora.data.remote.dto.server.IDBasedDTO
import com.sakethh.linkora.data.remote.dto.server.NewItemResponseDTO
import com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse
import com.sakethh.linkora.data.remote.dto.server.panel.AddANewPanelDTO
import com.sakethh.linkora.data.remote.dto.server.panel.AddANewPanelFolderDTO
import com.sakethh.linkora.data.remote.dto.server.panel.DeleteAFolderFromAPanelDTO
import com.sakethh.linkora.data.remote.dto.server.panel.UpdatePanelNameDTO
import com.sakethh.linkora.domain.Result
import kotlinx.coroutines.flow.Flow

interface RemotePanelsRepo {
    suspend fun addANewPanel(
        addANewPanelDTO: com.sakethh.linkora.data.remote.dto.server.panel.AddANewPanelDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.NewItemResponseDTO>>

    suspend fun addANewFolderInAPanel(
        addANewPanelFolderDTO:
            com.sakethh.linkora.data.remote.dto.server.panel.AddANewPanelFolderDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.NewItemResponseDTO>>

    suspend fun deleteAPanel(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun updateAPanelName(
        updatePanelNameDTO: com.sakethh.linkora.data.remote.dto.server.panel.UpdatePanelNameDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun deleteAFolderFromAllPanels(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>

    suspend fun deleteAFolderFromAPanel(
        deleteAFolderFromAPanelDTO:
            com.sakethh.linkora.data.remote.dto.server.panel.DeleteAFolderFromAPanelDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>>
}
