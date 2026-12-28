package com.sakethh.linkora.ui.screens.settings.section.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.sakethh.linkora.ui.domain.StateObservable
import kotlinx.coroutines.flow.Flow

object OnGoingWebCaptureStateObservable : StateObservable<OnGoingWebCaptureState> {
    private var state by
        mutableStateOf(
            OnGoingWebCaptureState(
                currentIteration = 0,
                isInProgress = false,
                total = 0,
            ),
        )

    override fun getStateAsFlow(): Flow<OnGoingWebCaptureState> {
        return snapshotFlow { state }
    }

    override fun getCurrentState(): OnGoingWebCaptureState = state

    override fun updateState(transform: (OnGoingWebCaptureState) -> OnGoingWebCaptureState) {
        state = transform(state)
    }

    override fun resetState() {
        state =
            OnGoingWebCaptureState(
                currentIteration = 0,
                isInProgress = false,
                total = 0,
            )
    }
}
