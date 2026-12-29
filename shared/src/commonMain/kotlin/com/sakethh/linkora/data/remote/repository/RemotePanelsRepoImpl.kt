package com.sakethh.linkora.data.remote.repository

import com.sakethh.linkora.data.remote.dto.server.IDBasedDTO
import com.sakethh.linkora.data.remote.dto.server.NewItemResponseDTO
import com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse
import com.sakethh.linkora.data.remote.dto.server.panel.AddANewPanelDTO
import com.sakethh.linkora.data.remote.dto.server.panel.AddANewPanelFolderDTO
import com.sakethh.linkora.data.remote.dto.server.panel.DeleteAFolderFromAPanelDTO
import com.sakethh.linkora.data.remote.dto.server.panel.UpdatePanelNameDTO
import com.sakethh.linkora.domain.Result
import com.sakethh.linkora.domain.SyncServerRoute
import com.sakethh.linkora.domain.repository.remote.RemotePanelsRepo
import com.sakethh.linkora.utils.postFlow
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.Flow

class RemotePanelsRepoImpl(
    private val syncServerClient: () -> HttpClient,
    private val baseUrl: suspend () -> String,
    private val authToken: suspend () -> String,
) : RemotePanelsRepo {
    override suspend fun addANewPanel(
        addANewPanelDTO: com.sakethh.linkora.data.remote.dto.server.panel.AddANewPanelDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.NewItemResponseDTO>> =
        postFlow(
            syncServerClient = syncServerClient,
            baseUrl = baseUrl,
            authToken = authToken,
            endPoint = SyncServerRoute.ADD_A_NEW_PANEL.name,
            outgoingBody = addANewPanelDTO,
        )

    override suspend fun addANewFolderInAPanel(
        addANewPanelFolderDTO:
            com.sakethh.linkora.data.remote.dto.server.panel.AddANewPanelFolderDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.NewItemResponseDTO>> =
        postFlow(
            syncServerClient = syncServerClient,
            baseUrl = baseUrl,
            authToken = authToken,
            endPoint = SyncServerRoute.ADD_A_NEW_FOLDER_IN_A_PANEL.name,
            outgoingBody = addANewPanelFolderDTO,
        )

    override suspend fun deleteAPanel(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>> =
        postFlow(
            syncServerClient = syncServerClient,
            baseUrl = baseUrl,
            authToken = authToken,
            endPoint = SyncServerRoute.DELETE_A_PANEL.name,
            outgoingBody = idBasedDTO,
        )

    override suspend fun updateAPanelName(
        updatePanelNameDTO: com.sakethh.linkora.data.remote.dto.server.panel.UpdatePanelNameDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>> =
        postFlow(
            syncServerClient = syncServerClient,
            baseUrl = baseUrl,
            authToken = authToken,
            endPoint = SyncServerRoute.UPDATE_A_PANEL_NAME.name,
            outgoingBody = updatePanelNameDTO,
        )

    override suspend fun deleteAFolderFromAllPanels(
        idBasedDTO: com.sakethh.linkora.data.remote.dto.server.IDBasedDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>> =
        postFlow(
            syncServerClient = syncServerClient,
            baseUrl = baseUrl,
            authToken = authToken,
            endPoint = SyncServerRoute.DELETE_A_FOLDER_FROM_ALL_PANELS.name,
            outgoingBody = idBasedDTO,
        )

    override suspend fun deleteAFolderFromAPanel(
        deleteAFolderFromAPanelDTO:
            com.sakethh.linkora.data.remote.dto.server.panel.DeleteAFolderFromAPanelDTO,
    ): Flow<Result<com.sakethh.linkora.data.remote.dto.server.TimeStampBasedResponse>> =
        postFlow(
            syncServerClient = syncServerClient,
            baseUrl = baseUrl,
            authToken = authToken,
            endPoint = SyncServerRoute.DELETE_A_FOLDER_FROM_A_PANEL.name,
            outgoingBody = deleteAFolderFromAPanelDTO,
        )
}
