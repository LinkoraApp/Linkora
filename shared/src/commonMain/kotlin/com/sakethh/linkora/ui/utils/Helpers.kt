package com.sakethh.linkora.ui.utils

import LocalizedStrings
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.composables.core.ScrollAreaScope
import com.composables.core.Thumb
import com.composables.core.ThumbVisibility
import com.composables.core.VerticalScrollbar
import com.sakethh.linkora.domain.Platform
import com.sakethh.linkora.domain.RefreshLinkType
import com.sakethh.linkora.domain.Result
import com.sakethh.linkora.domain.SyncType
import com.sakethh.linkora.domain.repository.remote.SyncSessionService
import com.sakethh.linkora.ui.LastSeenId
import com.sakethh.linkora.ui.LastSeenString
import com.sakethh.linkora.ui.LocalPlatform
import com.sakethh.linkora.ui.LocalizedStrings
import com.sakethh.linkora.ui.state.PaginationState
import com.sakethh.linkora.ui.navigation.Navigation
import com.sakethh.linkora.ui.utils.UIEvent.Type.ShowSnackbar
import com.sakethh.linkora.ui.utils.UIEvent.pushUIEvent
import com.sakethh.linkora.utils.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlin.time.Duration

@Composable
fun supportsWideDisplay(): Boolean =
    with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.width.toDp() >= 840.dp
    }

suspend fun UriHandler.openUriOrNotify(uri: String, localizedStrings: LocalizedStrings) {
    try {
        openUri(uri)
    } catch (e: Exception) {
        e.printStackTrace()
        pushUIEvent(
            ShowSnackbar(localizedStrings.CouldntOpenLinkInBrowser),
        )
    }
}

@Composable
fun NavHostController.inRootScreen(includeSettingsScreen: Boolean): Boolean? {
    val rootRoutesList = retain {
        listOf(
            Navigation.Root.HomeScreen,
            Navigation.Root.SearchScreen,
            Navigation.Root.CollectionsScreen,
            Navigation.Root.SettingsScreen,
        )
    }
    return this.currentBackStackEntryAsState().value?.destination?.let { destination ->
        rootRoutesList
            .filter {
                includeSettingsScreen || it != Navigation.Root.SettingsScreen
            }
            .any {
                destination.hasRoute(it::class)
            }
    }
}

@Composable
fun RefreshLinkType.asLocalizedString(): String {
    val localizedStrings = LocalizedStrings.current
    return when (this) {
        RefreshLinkType.Title -> localizedStrings.Title
        RefreshLinkType.Image -> localizedStrings.Image
        RefreshLinkType.Both -> localizedStrings.Both
    }
}

@Composable
fun Modifier.highlightOnFocused(shape: Shape = RectangleShape): Modifier {
    // this can be added as preference if needed
    if (LocalPlatform.current !is Platform.Android.TV) return this

    var hasFocus by remember {
        mutableStateOf(false)
    }
    return onFocusChanged { focusState ->
        hasFocus = focusState.hasFocus
    }
        .border(
            width = if (hasFocus) 2.5.dp else 0.dp,
            color = if (hasFocus) MaterialTheme.colorScheme.primary else Color.Transparent,
            shape,
        )
        .background(
            color =
                if (hasFocus) {
                    MaterialTheme.colorScheme.primaryContainer.copy(0.15f)
                } else {
                    Color.Transparent
                },
            shape,
        )
}

@Composable
fun ScrollAreaScope.VerticalScrollbar() {
    VerticalScrollbar(
        modifier =
            Modifier.align(Alignment.TopEnd)
                .pointerHoverIcon(PointerIcon.Hand)
                .fillMaxHeight()
                .padding(end = 2.5.dp, start = 2.5.dp)
                .width(8.dp),
    ) {
        Thumb(
            thumbVisibility =
                ThumbVisibility.HideWhileIdle(
                    enter = fadeIn(),
                    exit = fadeOut(),
                    hideDelay = Duration.parse("2s"),
                ),
            modifier =
                Modifier.pointerHoverIcon(PointerIcon.Hand)
                    .clip(RoundedCornerShape(25.dp))
                    .background(MaterialTheme.colorScheme.secondary.copy(0.65f)),
        )
    }
}

@Composable
fun SyncType.asUIString(): String {
    val localizedStrings = LocalizedStrings.current
    return when (this) {
        SyncType.ClientToServer -> localizedStrings.ClientToServer
        SyncType.ServerToClient -> localizedStrings.ServerToClient
        SyncType.TwoWay -> localizedStrings.TwoWaySync
    }
}

@Composable
fun SyncType.description(): String {
    val localizedStrings = LocalizedStrings.current
    return when (this) {
        SyncType.ClientToServer -> localizedStrings.ClientToServerDesc
        SyncType.ServerToClient -> localizedStrings.ServerToClientDesc
        SyncType.TwoWay -> localizedStrings.TwoWaySyncDesc
    }
}

@Composable
fun Navigation.Root.asLocalizedString(): String {
    val localizedStrings = LocalizedStrings.current
    return when (this) {
        Navigation.Root.HomeScreen -> localizedStrings.Home
        Navigation.Root.SearchScreen -> localizedStrings.Search
        Navigation.Root.CollectionsScreen -> localizedStrings.Collections
        Navigation.Root.SettingsScreen -> localizedStrings.Settings
        else -> localizedStrings.SomethingIsWrong
    }
}

suspend fun <T> Result<T>.pushSnackbarOnFailure() {
    if (this is Result.Failure) {
        pushUIEvent(ShowSnackbar(this.e.message.toString()))
    }
}

suspend fun Exception?.pushSnackbar() {
    if (this != null) {
        pushUIEvent(UIEvent.Type.ShowSnackbar(this.message.toString()))
    }
}

fun Throwable?.pushSnackbar(coroutineScope: CoroutineScope) {
    if (this != null) {
        coroutineScope.pushUIEvent(UIEvent.Type.ShowSnackbar(this.message.toString()))
    }
}

fun <T> MutableStateFlow<PaginationState<Map<Pair<LastSeenId, LastSeenString>, List<T>>>>.onRetrieved(
    currentKey: Pair<LastSeenId, LastSeenString>,
    data: List<T>,
    shouldShuffle: Boolean,
    idSelector: (T) -> Long,
    stringSelector: (T) -> String,
): Pair<LastSeenId, LastSeenString> {
    val lastItem = data.lastOrNull()
    val nextKeyId = lastItem?.let(idSelector) ?: Constants.EMPTY_LAST_SEEN_ID
    val nextKeyString = lastItem?.let(stringSelector) ?: ""

    val dataToDisplay = if (shouldShuffle) data.shuffled() else data

    update { currentState ->
        val updatedData = LinkedHashMap(currentState.data)
        updatedData[currentKey] = dataToDisplay

        currentState.copy(
            data = updatedData,
            isRetrieving = false,
            exception = null,
            pagesCompleted = false,
        )
    }

    return nextKeyId to nextKeyString
}

fun <T> MutableStateFlow<PaginationState<T>>.onError(e: Throwable) {
    update { currentState ->
        currentState.copy(
            isRetrieving = false,
            exception = e,
            pagesCompleted = false,
        )
    }
}

fun <T> MutableStateFlow<PaginationState<T>>.onRetrieving() {
    update { currentState ->
        currentState.copy(
            isRetrieving = true,
            exception = null,
            pagesCompleted = false,
        )
    }
}

fun <T> MutableStateFlow<PaginationState<T>>.onPagesFinished() {
    update { currentState ->
        currentState.copy(
            isRetrieving = false,
            exception = null,
            pagesCompleted = true,
        )
    }
}

context(coroutineScope: CoroutineScope, localizedStrings: () -> LocalizedStrings)
suspend fun Flow<SyncSessionService.SyncState>.collectIndefinitelyAndReportToUI(
    onNewLog: (String) -> Unit,
    onSyncBatchSuccessful: () -> Unit,
    onSyncBatchHadFailure: () -> Unit,
    onConnectionFailure: () -> Unit,
) {
    collect { syncState ->
        when (syncState) {
            is SyncSessionService.SyncState.ConnectionFailed -> {
                onConnectionFailure()
                pushUIEvent(ShowSnackbar(localizedStrings().ConnectionToServerFailed))
            }

            SyncSessionService.SyncState.InvalidServerConfiguration,
            SyncSessionService.SyncState.InvalidSyncServerClientConfiguration -> {
                onConnectionFailure()
                pushUIEvent(
                    ShowSnackbar(localizedStrings().SyncServerConfigurationError),
                )
            }

            is SyncSessionService.SyncState.SocketFailure -> {
                syncState.throwable.pushSnackbar(
                    coroutineScope,
                )
                onConnectionFailure()
            }

            is SyncSessionService.SyncState.SyncOpFailed ->
                syncState.throwable.pushSnackbar(
                    coroutineScope,
                )

            is SyncSessionService.SyncState.SyncLog -> onNewLog(syncState.str)

            SyncSessionService.SyncState.SyncBatchSuccessful -> {
                pushUIEvent(
                    ShowSnackbar(localizedStrings().DataSynchronizationCompletedSuccessfully),
                )
                onSyncBatchSuccessful()
            }

            SyncSessionService.SyncState.SyncBatchHadFailure -> {
                pushUIEvent(ShowSnackbar(localizedStrings().BatchSyncPartialFailureMsg))
                onSyncBatchHadFailure()
            }
        }
    }
}

context(viewModel: ViewModel)
fun <T> Flow<T>.asStateInWhileSubscribed(
    initialValue: T,
    stopTimeoutMillis: Long = 5000,
): StateFlow<T> =
    stateIn(
        scope = viewModel.viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = stopTimeoutMillis),
        initialValue = initialValue,
    )

fun Modifier.fillMaxWidthWithPadding(
    paddingValues: PaddingValues =
        PaddingValues(
            start = 15.dp,
            end = 15.dp,
        ),
): Modifier = this.fillMaxWidth().padding(paddingValues)

@Composable
fun Modifier.bottomNavPaddingAcrossPlatforms(): Modifier =
    if (Platform.Android.onMobile()) {
        this.navigationBarsPadding()
    } else {
        this.padding(bottom = 10.dp)
    }

/*
keeps the nav bar (what's it actually called?) transparent while still applying padding on top, end, bottom;
kinda a hacky workaround, but there doesn't seem to be any clear documentation on how to handle
this properly
*/
fun Modifier.addEdgeToEdgeScaffoldPadding(paddingValues: PaddingValues) =
    this.padding(
        top = paddingValues.calculateTopPadding(),
        start = paddingValues.calculateStartPadding(LayoutDirection.Ltr),
        end = paddingValues.calculateEndPadding(LayoutDirection.Rtl),
    )
        .consumeWindowInsets(paddingValues)
