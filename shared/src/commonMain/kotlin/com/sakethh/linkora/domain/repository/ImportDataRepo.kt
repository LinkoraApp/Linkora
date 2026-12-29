package com.sakethh.linkora.domain.repository

import com.sakethh.linkora.data.export.JSONExportSchema
import com.sakethh.linkora.domain.Result
import kotlinx.coroutines.flow.Flow

interface ImportDataRepo {
    suspend fun importDataFromObj(jsonExportSchema: JSONExportSchema): Flow<Result<Unit>>

    suspend fun importDataFromHTML(html: String): Flow<Result<Unit>>
}
