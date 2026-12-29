package com.sakethh.linkora.domain.repository.remote

import com.sakethh.linkora.data.remote.dto.server.Correlation
import com.sakethh.linkora.domain.Result
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.flow.Flow

interface RemoteSyncRepo {
    suspend fun readSocketEvents(
        currentCorrelation: com.sakethh.linkora.data.remote.dto.server.Correlation,
    )

    suspend fun applyUpdatesBasedOnRemoteTombstones(timeStampAfter: Long): Flow<Result<Unit>>

    suspend fun <T> SendChannel<Result<T>>.pushPendingSyncQueueToServer(): Flow<Result<Unit>>

    suspend fun applyUpdatesFromRemote(timeStampAfter: Long): Flow<Result<Unit>>

    suspend fun <T> SendChannel<Result<T>>.pushNonSyncedDataToServer()

    suspend fun deleteEverything(deleteOnRemote: Boolean): Flow<Result<Unit>>
}
