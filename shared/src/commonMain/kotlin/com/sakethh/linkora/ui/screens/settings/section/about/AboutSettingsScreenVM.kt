package com.sakethh.linkora.ui.screens.settings.section.about

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakethh.linkora.data.remote.dto.github.GitHubReleaseDTOItem
import com.sakethh.linkora.domain.LinkSaveConfig
import com.sakethh.linkora.domain.LinkType
import com.sakethh.linkora.domain.model.link.Link
import com.sakethh.linkora.domain.onFailure
import com.sakethh.linkora.domain.onLoading
import com.sakethh.linkora.domain.onSuccess
import com.sakethh.linkora.domain.repository.LocalizationRepo
import com.sakethh.linkora.domain.repository.local.LocalLinksRepo
import com.sakethh.linkora.domain.repository.remote.GitHubReleasesRepo
import com.sakethh.linkora.ui.utils.UIEvent
import com.sakethh.linkora.ui.utils.UIEvent.pushUIEvent
import com.sakethh.linkora.utils.getRemoteOnlyFailureMsg
import com.sakethh.linkora.utils.isRemoteSuccessful
import com.sakethh.linkora.ui.utils.pushSnackbarOnFailure
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AboutSettingsScreenVM(
    private val localLinksRepo: LocalLinksRepo,
    private val gitHubReleasesRepo: GitHubReleasesRepo,
    private val localizationRepo: LocalizationRepo.Local,
) : ViewModel() {
    val localizedStrings
        get() = localizationRepo.localizedStrings.value

    fun addANewLinkToHistory(
        link: Link,
        tagIds: List<Long>?,
        useProxy: Boolean,
        skipSavingIfExists: Boolean,
        forceSaveIfRetrievalFails: Boolean,
    ) {
        viewModelScope.launch {
            localLinksRepo
                .addANewLink(
                    link =
                        link.copy(
                            linkType = LinkType.HISTORY_LINK,
                            idOfLinkedFolder = null,
                        ),
                    linkSaveConfig =
                        LinkSaveConfig(
                            forceAutoDetectTitle = false,
                            forceSaveWithoutRetrievingData = true,
                            useProxy = useProxy,
                            skipSavingIfExists = skipSavingIfExists,
                            forceSaveIfRetrievalFails = forceSaveIfRetrievalFails,
                        ),
                    selectedTagIds = tagIds,
                )
                .collectLatest {
                    it.onSuccess {
                        if (!it.isRemoteSuccessful()) {
                            pushUIEvent(
                                UIEvent.Type.ShowSnackbar(
                                    it.getRemoteOnlyFailureMsg(
                                        localizedStrings.RemoteExecutionFailed,
                                    ),
                                ),
                            )
                        }
                    }
                    it.pushSnackbarOnFailure()
                }
        }
    }

    fun retrieveLatestVersionData(
        onLoading: () -> Unit,
        onCompletion:
            (
                gitHubReleaseDTOItem:
                    com.sakethh.linkora.data.remote.dto.github.GitHubReleaseDTOItem?,
            ) -> Unit,
    ) {
        viewModelScope.launch {
            gitHubReleasesRepo.getLatestVersionData().collectLatest {
                it.onLoading {
                        onLoading()
                    }
                    .onSuccess { success ->
                        onCompletion(success.data)
                    }
                    .onFailure { exception ->
                        onCompletion(null)
                        this.pushUIEvent(UIEvent.Type.ShowSnackbar(exception.message.toString()))
                    }
            }
        }
    }
}
