import com.sakethh.linkora.di.DependencyContainer
import com.sakethh.linkora.domain.onFailure
import com.sakethh.linkora.domain.onSuccess
import com.sakethh.linkora.domain.repository.local.LocalLinksRepo
import com.sakethh.linkora.platform.PlatformIODispatcher
import com.sakethh.linkora.ui.screens.settings.section.data.RefreshLinksStateObservable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.launch

object RefreshAllLinksService {
    private var linksRefreshJob: Job? = null

    fun cancel() {
        linksRefreshJob?.cancel()
        RefreshLinksStateObservable.resetState()
    }

    fun invoke(localLinksRepo: LocalLinksRepo) {
        val preferences = DependencyContainer.preferencesRepo.getCurrentPreferencesState()

        linksRefreshJob =
            CoroutineScope(PlatformIODispatcher).launch {
                localLinksRepo.getAllLinks().let { allLinks ->
                    RefreshLinksStateObservable.updateState {
                        it.copy(
                            isInRefreshingState = true,
                            currentIteration = 0,
                            total = allLinks.size,
                        )
                    }
                    var processedCount = 0

                    allLinks
                        .asFlow()
                        .flatMapMerge(concurrency = preferences.maxConcurrentRefreshCount) { link ->
                            localLinksRepo.refreshLinkMetadata(
                                link,
                                preferences.selectedLinkRefreshType,
                                useWebCapture = false,
                            )
                        }
                        .catch { it.printStackTrace() }
                        .collect { result ->
                            result.onSuccess {
                                processedCount++
                                RefreshLinksStateObservable.updateState {
                                    it.copy(
                                        currentIteration = processedCount,
                                    )
                                }
                            }
                            result.onFailure {
                                processedCount++
                            }
                        }
                }
            }

        linksRefreshJob?.invokeOnCompletion {
            RefreshLinksStateObservable.resetState()
        }
    }
}
