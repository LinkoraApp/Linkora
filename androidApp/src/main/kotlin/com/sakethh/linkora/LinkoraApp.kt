package com.sakethh.linkora

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import androidx.core.net.toUri
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.sakethh.linkora.data.local.LocalDatabase
import com.sakethh.linkora.data.local.WebCaptureDatabaseManager
import com.sakethh.linkora.data.remote.dto.server.Correlation
import com.sakethh.linkora.di.DependencyContainer
import com.sakethh.linkora.di.LinkoraSDK
import com.sakethh.linkora.domain.AppPreferences
import com.sakethh.linkora.domain.SyncType
import com.sakethh.linkora.domain.model.ServerConnection
import com.sakethh.linkora.platform.FileManager
import com.sakethh.linkora.platform.NativeUtils
import com.sakethh.linkora.platform.Network
import com.sakethh.linkora.platform.PermissionManager
import com.sakethh.linkora.platform.PlatformPreference
import com.sakethh.linkora.ui.screens.settings.section.data.ExportLocationType
import com.sakethh.linkora.ui.utils.linkoraLog
import com.sakethh.linkora.utils.AndroidConstants
import com.sakethh.linkora.utils.Constants
import com.sakethh.linkora.ui.utils.collectIndefinitelyAndReportToUI
import com.sakethh.linkora.utils.currentAndroidPlatform
import com.sakethh.linkora.utils.getDefaultFolder
import com.sakethh.linkora.utils.getPOSIXPathFromSafUri
import com.sakethh.linkora.utils.onTV
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okio.Path.Companion.toPath

class LinkoraApp : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        LinkoraSDK.set(
            linkoraSdk =
                LinkoraSDK(
                    platform = currentAndroidPlatform(),
                    nativeUtils = NativeUtils(applicationContext),
                    fileManager =
                        FileManager(
                            applicationContext,
                            localizedStrings = {
                                DependencyContainer.localizationRepo.localizedStrings.value
                            },
                        ),
                    permissionManager = PermissionManager(applicationContext),
                    localDatabase =
                        run {
                            val dbFile = applicationContext.getDatabasePath(LocalDatabase.NAME)
                            Room.databaseBuilder<LocalDatabase>(
                                    applicationContext,
                                    name = dbFile.absolutePath,
                                )
                                .setDriver(BundledSQLiteDriver())
                                .setQueryCoroutineContext(Dispatchers.IO)
                                .addMigrations(
                                    LocalDatabase.MIGRATION_1_2,
                                    LocalDatabase.MIGRATION_2_3,
                                    LocalDatabase.MIGRATION_3_4,
                                    LocalDatabase.MIGRATION_4_5,
                                    LocalDatabase.MIGRATION_5_6,
                                    LocalDatabase.MIGRATION_6_7,
                                    LocalDatabase.MIGRATION_7_8,
                                    LocalDatabase.MIGRATION_8_9,
                                    LocalDatabase.MIGRATION_9_10,
                                    LocalDatabase.MIGRATION_10_11,
                                    LocalDatabase.MIGRATION_11_12,
                                    LocalDatabase.MIGRATION_12_13,
                                    LocalDatabase.MIGRATION_13_14,
                                    LocalDatabase.MIGRATION_14_15,
                                )
                                .build()
                        },
                    network =
                        Network(
                            applicationContext,
                            localizedStrings = {
                                DependencyContainer.localizationRepo.localizedStrings.value
                            },
                        ),
                    platformPreference =
                        PlatformPreference(
                            dataStore =
                                PreferenceDataStoreFactory.createWithPath(
                                    produceFile = {
                                        applicationContext.filesDir
                                            .resolve(Constants.DATA_STORE_NAME)
                                            .absolutePath
                                            .toPath()
                                    },
                                ),
                        ),
                    webCapture = NativeUtils.WebCapture(applicationContext),
                    webCaptureDatabaseManager =
                        WebCaptureDatabaseManager(
                            databaseBuilder = { webCaptureDirUri ->
                                val folderPath =
                                    if (with(applicationContext) { onTV() }) {
                                        getDefaultFolder(ExportLocationType.WEB_CAPTURE)
                                            .absolutePath
                                    } else {
                                        getPOSIXPathFromSafUri(
                                            applicationContext,
                                            webCaptureDirUri.toUri(),
                                        )
                                    }
                                val dbFilePath = "$folderPath/${WebCaptureDatabase.NAME}.db"
                                Room.databaseBuilder<WebCaptureDatabase>(
                                        name = dbFilePath,
                                        context = applicationContext,
                                    )
                                    .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
                                    .setDriver(BundledSQLiteDriver())
                                    .setQueryCoroutineContext(Dispatchers.IO)
                                    .build()
                            },
                        ),
                ),
        )

        applicationScope.launch(Dispatchers.IO) {
            val preferencesRepository = DependencyContainer.preferencesRepo

            val serverBaseUrl =
                preferencesRepository.readPreferenceFromDisk(AppPreferences.SERVER_URL)
                    ?: return@launch

            val authToken =
                preferencesRepository.readPreferenceFromDisk(AppPreferences.SERVER_AUTH_TOKEN)
                    ?: return@launch

            val syncType =
                preferencesRepository.readPreferenceFromDisk(AppPreferences.SERVER_SYNC_TYPE)?.run {
                    SyncType.valueOf(this)
                } ?: return@launch

            val skipCertCheckForSync =
                preferencesRepository.readPreferenceFromDisk(
                    AppPreferences.SKIP_CERT_CHECK_FOR_SYNC_SERVER,
                ) ?: return@launch

            val correlation =
                preferencesRepository
                    .readPreferenceFromDisk(
                        AppPreferences.SERVER_CORRELATION,
                    )
                    ?.run {
                        Json.decodeFromString<
                            com.sakethh.linkora.data.remote.dto.server.Correlation,
                        >(
                            this,
                        )
                    } ?: return@launch

            linkoraLog("syncing data...")
            with({ DependencyContainer.localizationRepo.localizedStrings.value }) {
                DependencyContainer.syncSessionService
                    .start(
                        lastSynced =
                            DependencyContainer.preferencesRepo.readPreferenceFromDisk(
                                AppPreferences.LAST_TIME_SYNCED_WITH_SERVER,
                            ) ?: 0,
                        correlation = correlation,
                        serverConnection =
                            ServerConnection(
                                serverUrl = serverBaseUrl,
                                authToken = authToken,
                                syncType = syncType,
                            ),
                        bypassCertCheck = skipCertCheckForSync,
                    )
                    .collectIndefinitelyAndReportToUI({}, {}, {}, {})
            }
        }

        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            val crashLogActivityIntent = Intent(this, CrashLogActivity::class.java)
            crashLogActivityIntent.putExtra(
                AndroidConstants.CRASH_LOG_KEY,
                throwable.stackTraceToString(),
            )
            crashLogActivityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(crashLogActivityIntent)
        }
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel =
                NotificationChannel(
                    "1",
                    "Data Syncing",
                    NotificationManager.IMPORTANCE_HIGH,
                )
            notificationChannel.description =
                "Used to notify about the data syncing status, link refreshes, and auto-save status."
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(notificationChannel)
        }
    }
}
