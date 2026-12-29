package com.sakethh.linkora.domain

import androidx.compose.runtime.Composable
import com.sakethh.linkora.data.remote.dto.server.ArchiveMultipleItemsDTO

typealias ComposableContent = @Composable () -> Unit

typealias RawExportString = String

typealias ImportFileType = FileType

typealias ExportFileType = FileType

typealias DeleteMultipleItemsDTO =
    com.sakethh.linkora.data.remote.dto.server.ArchiveMultipleItemsDTO
