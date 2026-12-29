package com.sakethh.linkora.domain.repository.remote

import com.sakethh.linkora.data.remote.dto.github.GitHubReleaseDTOItem
import com.sakethh.linkora.domain.Result
import kotlinx.coroutines.flow.Flow

interface GitHubReleasesRepo {
    suspend fun getLatestVersionData():
        Flow<Result<com.sakethh.linkora.data.remote.dto.github.GitHubReleaseDTOItem>>
}
