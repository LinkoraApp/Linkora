package com.sakethh.linkora.utils

import LocalizedStrings
import com.sakethh.linkora.WebCaptureMetadata
import com.sakethh.linkora.domain.AppPreferences
import com.sakethh.linkora.domain.Result
import com.sakethh.linkora.domain.SyncType
import com.sakethh.linkora.domain.model.FlatChildFolderData
import com.sakethh.linkora.domain.model.FlatSearchResult
import com.sakethh.linkora.domain.model.ServerConnection
import com.sakethh.linkora.domain.model.link.Link
import com.sakethh.linkora.domain.repository.local.PreferencesRepository
import com.sakethh.linkora.domain.repository.local.WebCaptureRepo
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.http.isSuccess
import kotlin.jvm.JvmName
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.transform

fun String.addZeroAtPrefixOnInt() =
    try {
        if (toInt() > 9) this else "0$this"
    } catch (e: Exception) {
        e.printStackTrace()
        this
    }

fun String.initialCaps(): String =
    when {
        length > 1 -> {
            get(0).uppercase() + substring(1).lowercase()
        }

        else -> this.uppercase()
    }

fun String.host(throwOnException: Boolean = true): String =
    try {
        this.split("/")[2]
    } catch (e: Exception) {
        if (throwOnException) {
            throw e
        }
        this
    }

fun String?.isNotNullOrNotBlank(): Boolean = !this.isNullOrBlank()

fun String.isAValidLink(): Boolean =
    try {
        this.host()
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }

inline fun Boolean.ifNot(init: () -> Unit): Boolean {
    if (!this) {
        init()
    }
    return this
}

inline fun Boolean.ifTrue(init: () -> Unit): Boolean {
    if (this) {
        init()
    }
    return this
}

fun <T> Result.Success<T>.isRemoteSuccessful() =
    this.remoteExecResult?.isRemoteExecutionSuccessful == true

fun <T> Result.Success<T>.getRemoteOnlyFailureMsg(remoteExecFailedLocalizedLabel: String): String =
    if (this.remoteExecResult != null) {
        "\n\n${remoteExecFailedLocalizedLabel}\n" + this.remoteExecResult.e.toString()
    } else {
        ""
    }

fun <T> Flow<Result<T>>.catchAsThrowableAndEmitFailure(
    init: suspend () -> Unit = {},
): Flow<Result<T>> =
    this.catch {
        init()
        it.printStackTrace()
        emit(Result.Failure(it))
    }

fun <T> Flow<Result<T>>.catchAsExceptionAndEmitFailure(): Flow<Result<T>> =
    this.catch {
        try {
            it as Exception
            it.printStackTrace()
            emit(Result.Failure(it))
        } catch (e: Exception) {
            e.printStackTrace()
            it.printStackTrace()
            emit(Result.Failure(it))
        }
    }

fun String.replaceActual(vararg actuals: String): String {
    val finalStr = StringBuilder()
    var currIteration = 0
    while (currIteration < length) {
        if (
            currIteration + 1 < length &&
                this[currIteration] == '>' &&
                this[currIteration + 1] == '{'
        ) {
            val closeTagIndex = indexOf('}', startIndex = currIteration)
            if (closeTagIndex != -1) {
                val indexValue =
                    this.substring(startIndex = currIteration + 2, endIndex = closeTagIndex)
                        .toIntOrNull()

                if (indexValue != null && indexValue >= 0 && indexValue <= actuals.lastIndex) {
                    finalStr.append(actuals[indexValue])
                } else {
                    finalStr.append(
                        this,
                        currIteration,
                        closeTagIndex + 1,
                    ) // '}' is also appended with the rest of the invalid value
                }
                currIteration = closeTagIndex + 1
            } else {
                // at this point we don't have the closing tag at all,
                // so append the rest of the string
                finalStr.append(this, currIteration, length)
                currIteration = length
            }
        } else {
            finalStr.append(this[currIteration])
            ++currIteration
        }
    }
    return finalStr.toString()
}

fun String.isATwitterUrl(): Boolean =
    this.trim().startsWith("http://twitter.com/") ||
        this.trim().startsWith("https://twitter.com/") ||
        this.trim().startsWith("http://x.com/") ||
        this.trim().startsWith("https://x.com/")

suspend fun <T : Any> T.then(init: suspend () -> Unit): T {
    init()
    return this
}

fun String.inDoubleQuotes(): String = "\"$this\""

suspend inline fun <reified IncomingBody> HttpResponse.handleResponseBody(): Result<IncomingBody> =
    if (!this.status.isSuccess()) {
        Result.Failure(Throwable(this.status.value.toString() + " " + this.status.description))
    } else {
        Result.Success(this.body<IncomingBody>())
    }

fun AppPreferences.ifServerConfigured(init: () -> Unit) {
    if (serverBaseUrl.isNotBlank()) {
        init()
    }
}

fun AppPreferences.currentSavedServerConfig(): ServerConnection =
    ServerConnection(
        serverUrl = serverBaseUrl,
        authToken = serverSecurityToken,
        syncType = serverSyncType,
        webSocketScheme = "wss",
    )

fun AppPreferences.isServerConfigured(): Boolean = serverBaseUrl.isNotBlank()

fun AppPreferences.canPushToServer(): Boolean =
    listOf(SyncType.TwoWay, SyncType.ClientToServer).any {
        isServerConfigured() && serverSyncType == it
    }

fun AppPreferences.canReadFromServer(): Boolean =
    listOf(SyncType.TwoWay, SyncType.ServerToClient).any {
        isServerConfigured() && serverSyncType == it
    }

suspend fun PreferencesRepository.lastSyncedLocally(): Long =
    readPreferenceFromDisk(
        preference = AppPreferences.LAST_TIME_SYNCED_WITH_SERVER,
    ) ?: 0

suspend fun PreferencesRepository.updateLastSyncedWithServerTimeStamp(newValue: Long) {
    val preferenceKey = AppPreferences.LAST_TIME_SYNCED_WITH_SERVER
    if ((this.readPreferenceFromDisk(preferenceKey) ?: 0) < newValue) {
        this.writePreferenceToDisk(
            preference = preferenceKey,
            newValue = newValue,
        )
    }
}

@JvmName("shuffleLinksFlatChildFolderData")
fun Flow<Result<List<FlatChildFolderData>>>.shuffleLinks():
    Flow<Result<List<FlatChildFolderData>>> = transform {
    when (it) {
        is Result.Success ->
            emit(
                it.copy(
                    data =
                        it.data.filter {
                            it.itemType != Constants.LINK
                        } +
                            it.data
                                .filter {
                                    it.itemType == Constants.LINK
                                }
                                .shuffled(),
                ),
            )

        else -> emit(it)
    }
}

fun Flow<Result<List<Link>>>.shuffleLinks(): Flow<Result<List<Link>>> = transform {
    when (it) {
        is Result.Success -> emit(it.copy(data = it.data.shuffled()))
        else -> emit(it)
    }
}

@JvmName("shuffleLinksFlatSearchResult")
fun Flow<Result<List<FlatSearchResult>>>.shuffleLinks(): Flow<Result<List<FlatSearchResult>>> =
    transform {
        when (it) {
            is Result.Success ->
                emit(
                    it.copy(
                        data =
                            it.data.filter {
                                it.itemType != Constants.LINK
                            } +
                                it.data
                                    .filter {
                                        it.itemType == Constants.LINK
                                    }
                                    .shuffled(),
                    ),
                )

            else -> emit(it)
        }
    }

@OptIn(ExperimentalUuidApi::class)
suspend fun WebCaptureRepo.getOrCreateFolderUuid(url: String): String =
    this.getFolderNameByLink(url)
        ?: run {
            val newUuid = Uuid.random().toString()
            this.insertMetadata(WebCaptureMetadata(link = url, uuid = newUuid))
            newUuid
        }

fun initialRoutePairs(localizedStrings: LocalizedStrings): PersistentList<Pair<String, Int>> =
    persistentListOf(
        localizedStrings.Home to Constants.HOME_SCREEN_ROUTE_ID,
        localizedStrings.Search to Constants.SEARCH_SCREEN_ROUTE_ID,
        localizedStrings.Collections to Constants.COLLECTIONS_SCREEN_ROUTE_ID,
    )

fun Int.toInitialRoutePair(localizedStrings: LocalizedStrings): Pair<String, Int> {
    require(this in 0..2) {
        "$this isn't valid for toInitialRoutePair"
    }
    return when (this) {
        Constants.HOME_SCREEN_ROUTE_ID -> localizedStrings.Home to Constants.HOME_SCREEN_ROUTE_ID
        Constants.SEARCH_SCREEN_ROUTE_ID ->
            localizedStrings.Search to Constants.SEARCH_SCREEN_ROUTE_ID

        else -> localizedStrings.Collections to Constants.COLLECTIONS_SCREEN_ROUTE_ID
    }
}

suspend inline fun <T> runSuspendCatching(block: suspend () -> T): kotlin.Result<T> {
    return try {
        kotlin.Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        kotlin.Result.failure(e)
    }
}
