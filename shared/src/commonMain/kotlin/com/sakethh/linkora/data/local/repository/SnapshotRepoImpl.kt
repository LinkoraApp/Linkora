package com.sakethh.linkora.data.local.repository

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshotFlow
import com.sakethh.linkora.data.export.JSONExportSchema
import com.sakethh.linkora.data.export.PanelForJSONExportSchema
import com.sakethh.linkora.data.local.dao.SnapshotDao
import com.sakethh.linkora.domain.ExportFileType
import com.sakethh.linkora.domain.FileType
import com.sakethh.linkora.domain.model.Folder
import com.sakethh.linkora.domain.model.Snapshot
import com.sakethh.linkora.domain.model.link.Link
import com.sakethh.linkora.domain.model.panel.Panel
import com.sakethh.linkora.domain.model.panel.PanelFolder
import com.sakethh.linkora.domain.model.tag.LinkTag
import com.sakethh.linkora.domain.model.tag.Tag
import com.sakethh.linkora.domain.repository.ExportDataRepo
import com.sakethh.linkora.domain.repository.local.LocalFoldersRepo
import com.sakethh.linkora.domain.repository.local.LocalLinksRepo
import com.sakethh.linkora.domain.repository.local.LocalPanelsRepo
import com.sakethh.linkora.domain.repository.local.LocalTagsRepo
import com.sakethh.linkora.domain.repository.local.PreferencesRepository
import com.sakethh.linkora.domain.repository.local.SnapshotRepo
import com.sakethh.linkora.platform.FileManager
import com.sakethh.linkora.ui.AppVM.Companion.pauseSnapshots
import com.sakethh.linkora.ui.utils.linkoraLog
import com.sakethh.linkora.utils.Constants
import com.sakethh.linkora.ui.utils.pushSnackbar
import com.sakethh.linkora.utils.septetCombine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.cancellable
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class SnapshotRepoImpl(
    private val snapshotDao: SnapshotDao,
    private val linksRepo: LocalLinksRepo,
    private val foldersRepo: LocalFoldersRepo,
    private val localPanelsRepo: LocalPanelsRepo,
    private val exportDataRepo: ExportDataRepo,
    private val localTagsRepo: LocalTagsRepo,
    private val fileManager: FileManager,
    private val preferencesRepository: PreferencesRepository,
) : SnapshotRepo {

    private var snapshotsJob: Job? = null

    private val _isAnySnapshotOngoing = mutableStateOf(false)

    override val isAnySnapshotOngoing: State<Boolean> = _isAnySnapshotOngoing

    companion object {
        private val forceSnapshot = mutableStateOf(false)

        fun forceTriggerASnapshot() {
            forceSnapshot.value = !forceSnapshot.value
        }
    }

    override suspend fun getASnapshot(id: Long): Snapshot = snapshotDao.getASnapshot(id)

    override suspend fun addASnapshot(snapshot: Snapshot): Long = snapshotDao.addASnapshot(snapshot)

    override suspend fun deleteASnapshot(id: Long) {
        snapshotDao.deleteASnapshot(id)
    }

    // TODO: NESTED collectLatest
    context(coroutineScope: CoroutineScope)
    override fun collectLatestAndExport() {
        snapshotsJob?.cancel()
        coroutineScope.launch {
            preferencesRepository.currentPreferencesStateAsFlow
                .map {
                    it.areSnapshotsEnabled
                }
                .debounce(1000)
                .distinctUntilChanged()
                .collectLatest {
                    if (it) {
                        snapshotsJob =
                            this.launch(Dispatchers.Default) {
                                linkoraLog("data checks for snapshots are now enabled")
                                septetCombine(
                                        linksRepo.getAllLinksAsFlow(),
                                        foldersRepo.getAllFoldersAsFlow(),
                                        localPanelsRepo.getAllThePanels(),
                                        localPanelsRepo.getAllThePanelFoldersAsAFlow(),
                                        snapshotFlow {
                                            forceSnapshot.value
                                        },
                                        localTagsRepo.getAllTags(
                                            preferencesRepository
                                                .getCurrentPreferencesState()
                                                .selectedSortingType,
                                        ),
                                        localTagsRepo.getAllLinkTags(),
                                    ) { links, folders, panels, panelFolders, _, tags, linkTags ->
                                        com.sakethh.linkora.data.remote.dto
                                            .server
                                            .AllTablesDTO(
                                                links = links,
                                                folders = folders,
                                                panels = panels,
                                                panelFolders = panelFolders,
                                                tags = tags,
                                                linkTagsPairs = linkTags,
                                            )
                                    }
                                    .cancellable()
                                    .drop(1)
                                    .debounce(1000)
                                    .flowOn(Dispatchers.Default)
                                    .collectLatest {
                                        if (
                                            pauseSnapshots ||
                                                (it.links +
                                                        it.folders +
                                                        it.panelFolders +
                                                        it.panels +
                                                        it.tags +
                                                        it.linkTagsPairs)
                                                    .isEmpty()
                                        ) {
                                            return@collectLatest
                                        }
                                        try {
                                            _isAnySnapshotOngoing.value = true
                                            createAManualSnapshot(
                                                allLinks = it.links,
                                                allFolders = it.folders,
                                                allPanels = it.panels,
                                                allPanelFolders = it.panelFolders,
                                                allTags = it.tags,
                                                allLinkTagsPairs = it.linkTagsPairs,
                                                onCompletion = {},
                                            )
                                        } catch (e: Exception) {
                                            e.pushSnackbar()
                                        } finally {
                                            _isAnySnapshotOngoing.value = false
                                        }
                                    }
                            }
                    } else {
                        linkoraLog("data checks for snapshots are disabled")
                        snapshotsJob?.cancel()
                    }
                }
        }
    }

    override suspend fun createAManualSnapshot(
        allLinks: List<Link>,
        allFolders: List<Folder>,
        allPanels: List<Panel>,
        allPanelFolders: List<PanelFolder>,
        allTags: List<Tag>,
        allLinkTagsPairs: List<LinkTag>,
        onCompletion: () -> Unit,
    ) {
        val preferences = preferencesRepository.getCurrentPreferencesState()
        if (preferences.backupAutoDeletionEnabled) {
            fileManager.deleteAutoBackups(
                backupLocation = preferences.currentBackupLocation,
                threshold = preferences.backupAutoDeleteThreshold,
                onCompletion = {
                    linkoraLog(
                        "Deleted $it snapshot files as the threshold was ${preferences.backupAutoDeleteThreshold}",
                    )
                },
            )
        }

        if (
            preferences.snapshotExportFormatID.toInt() == Constants.SNAPSHOT_JSON_FORMAT_ID ||
                preferences.snapshotExportFormatID.toInt() == Constants.SNAPSHOT_BOTH_FORMAT_ID
        ) {
            val serializedJsonExportString =
                JSONExportSchema(
                        schemaVersion = JSONExportSchema.VERSION,
                        links =
                            allLinks.map {
                                it.copy(
                                    remoteId = null,
                                    lastModified = 0,
                                )
                            },
                        folders =
                            allFolders.map {
                                it.copy(
                                    remoteId = null,
                                    lastModified = 0,
                                )
                            },
                        panels =
                            PanelForJSONExportSchema(
                                panels =
                                    allPanels.map {
                                        it.copy(
                                            remoteId = null,
                                            lastModified = 0,
                                        )
                                    },
                                panelFolders =
                                    allPanelFolders.map {
                                        it.copy(
                                            remoteId = null,
                                            lastModified = 0,
                                        )
                                    },
                            ),
                        tags =
                            allTags.map {
                                it.copy(remoteId = null, lastModified = 0)
                            },
                        linkTags =
                            allLinkTagsPairs.map {
                                it.copy(remoteId = null, lastModified = 0)
                            },
                    )
                    .run {
                        Json.encodeToString(this)
                    }

            fileManager.exportSnapshotData(
                exportLocation = preferences.currentBackupLocation,
                rawExportString = serializedJsonExportString,
                fileType = FileType.JSON,
            )
        }

        if (
            preferences.snapshotExportFormatID.toInt() == Constants.SNAPSHOT_HTML_FORMAT_ID ||
                preferences.snapshotExportFormatID.toInt() == Constants.SNAPSHOT_BOTH_FORMAT_ID
        ) {
            fileManager.exportSnapshotData(
                rawExportString =
                    exportDataRepo.rawExportDataAsHTML(
                        links = allLinks,
                        folders = allFolders,
                    ),
                fileType = ExportFileType.HTML,
                exportLocation = preferences.currentBackupLocation,
            )
        }
        onCompletion()
    }
}
