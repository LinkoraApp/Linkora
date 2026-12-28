package com.sakethh.linkora.ui.domain

import kotlinx.coroutines.flow.Flow

interface StateObservable<T> {
    fun getStateAsFlow(): Flow<T>

    fun getCurrentState(): T

    fun updateState(transform: (T) -> T)

    fun resetState()
}
