package com.sakethh.linkora.ui.screens.settings.section.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.sakethh.linkora.ui.domain.StateObservable
import kotlinx.coroutines.flow.Flow

object RefreshLinksStateObservable : StateObservable<RefreshLinksState> {
    private var state by
        mutableStateOf(
            RefreshLinksState(
                isInRefreshingState = false,
                currentIteration = 0,
                total = 0,
            ),
        )

    override fun getStateAsFlow(): Flow<RefreshLinksState> {
        return snapshotFlow {
            state
        }
    }

    override fun getCurrentState(): RefreshLinksState = state

    override fun updateState(transform: (RefreshLinksState) -> RefreshLinksState) {
        state = transform(state)
    }

    override fun resetState() {
        state =
            RefreshLinksState(
                isInRefreshingState = false,
                currentIteration = 0,
                total = 0,
            )
    }
}
