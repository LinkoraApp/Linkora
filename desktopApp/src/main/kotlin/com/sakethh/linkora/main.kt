package com.sakethh.linkora

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.sakethh.linkora.data.local.LocalDatabase
import com.sakethh.linkora.data.local.WebCaptureDatabaseManager
import com.sakethh.linkora.di.DependencyContainer
import com.sakethh.linkora.di.LinkoraSDK
import com.sakethh.linkora.domain.AppPreferences
import com.sakethh.linkora.domain.Platform
import com.sakethh.linkora.platform.FileManager
import com.sakethh.linkora.platform.NativeUtils
import com.sakethh.linkora.platform.Network
import com.sakethh.linkora.platform.PermissionManager
import com.sakethh.linkora.platform.PlatformPreference
import com.sakethh.linkora.ui.App
import com.sakethh.linkora.ui.FabStateController
import com.sakethh.linkora.ui.LocalFabController
import com.sakethh.linkora.ui.LocalNavController
import com.sakethh.linkora.ui.LocalPlatform
import com.sakethh.linkora.ui.LocalizedStrings
import com.sakethh.linkora.ui.theme.DarkColors
import com.sakethh.linkora.ui.theme.Icons
import com.sakethh.linkora.ui.theme.LightColors
import com.sakethh.linkora.ui.theme.LinkoraTheme
import com.sakethh.linkora.ui.theme.wordmarkStyle
import com.sakethh.linkora.ui.utils.linkoraLog
import com.sakethh.linkora.ui.utils.collectIndefinitelyAndReportToUI
import com.sakethh.linkora.utils.currentSavedServerConfig
import com.sakethh.linkora.utils.isServerConfigured
import java.awt.Dimension
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

suspend fun main() {
    LinkoraSDK.set(
        linkoraSdk =
            LinkoraSDK(
                platform = Platform.Desktop,
                nativeUtils = NativeUtils(),
                fileManager =
                    FileManager(
                        localizedStrings = {
                            DependencyContainer.localizationRepo.localizedStrings.value
                        },
                    ),
                permissionManager = PermissionManager(),
                localDatabase =
                    File(linkoraSpecificFolder, "${LocalDatabase.NAME}.db").run {
                        Room.databaseBuilder<LocalDatabase>(name = this.absolutePath)
                            .setDriver(BundledSQLiteDriver())
                            .addMigrations(
                                LocalDatabase.MIGRATION_9_10,
                                LocalDatabase.MIGRATION_10_11,
                                LocalDatabase.MIGRATION_11_12,
                                LocalDatabase.MIGRATION_12_13,
                                LocalDatabase.MIGRATION_13_14,
                                LocalDatabase.MIGRATION_14_15,
                            )
                            .build()
                    },
                platformPreference = PlatformPreference,
                network =
                    Network(
                        localizedStrings = {
                            DependencyContainer.localizationRepo.localizedStrings.value
                        },
                    ),
                webCapture = NativeUtils.WebCapture(),
                webCaptureDatabaseManager =
                    WebCaptureDatabaseManager(
                        databaseBuilder = { webCaptureDirPath ->
                            File(webCaptureDirPath, "${WebCaptureDatabase.NAME}.db").run {
                                Room.databaseBuilder<WebCaptureDatabase>(name = this.absolutePath)
                                    .setDriver(BundledSQLiteDriver())
                                    .setQueryCoroutineContext(Dispatchers.IO)
                                    .build()
                            }
                        },
                    ),
            ),
    )

    DependencyContainer.preferencesRepo.readAllPreferencesFromDisk()
    val preferences = DependencyContainer.preferencesRepo.getCurrentPreferencesState()
    DependencyContainer.localizationRepo.loadLanguage(preferences.preferredAppLanguageCode)

    if (
        DependencyContainer.preferencesRepo.readPreferenceFromDisk(
            AppPreferences.DID_AUTO_FORCE_STRICT_FOLDER_IDS_ON_DEFAULT_FOLDERS,
        ) == null
    ) {
        DependencyContainer.localLinksRepo
            .forceSetDefaultFolderToInternalIds(viaSocket = false)
            .collect()
        DependencyContainer.preferencesRepo.writePreferenceToDisk(
            preference = AppPreferences.DID_AUTO_FORCE_STRICT_FOLDER_IDS_ON_DEFAULT_FOLDERS,
            newValue = true,
        )
        linkoraLog("applied DID_AUTO_FORCE_STRICT_FOLDER_IDS_ON_DEFAULT_FOLDERS")
    }

    if (preferences.isServerConfigured()) {
        linkoraLog("syncing data...")

        // JVM-specific: unhandled exceptions (if any, hopefully not) will be sent to the console,
        // we don't need to externally handle them
        CoroutineScope(Dispatchers.IO).launch {
            with({ DependencyContainer.localizationRepo.localizedStrings.value }) {
                DependencyContainer.syncSessionService
                    .start(
                        lastSynced =
                            DependencyContainer.preferencesRepo.readPreferenceFromDisk(
                                AppPreferences.LAST_TIME_SYNCED_WITH_SERVER,
                            ) ?: 0,
                        correlation = preferences.correlation,
                        serverConnection = preferences.currentSavedServerConfig(),
                        bypassCertCheck = preferences.skipCertCheckForSync,
                    )
                    .collectIndefinitelyAndReportToUI({}, {}, {}, onConnectionFailure = {})
            }
        }
    }

    application {
        val localizedStrings = DependencyContainer.localizationRepo.localizedStrings
        val windowState =
            rememberWindowState(
                width = 1054.dp,
                height = 600.dp,
            )
        val navController = rememberNavController()
        val useLinkoraTopDecoratorOnDesktop = preferences.useLinkoraTopDecoratorOnDesktop
        Window(
            state = windowState,
            onCloseRequest = ::exitApplication,
            title = localizedStrings.value.Linkora,
            undecorated = useLinkoraTopDecoratorOnDesktop,
        ) {
            val localizedStrings by localizedStrings.collectAsStateWithLifecycle()
            val preferences by
                DependencyContainer.preferencesRepo.currentPreferencesStateAsFlow
                    .collectAsStateWithLifecycle()
            window.minimumSize = Dimension(1054, 600)
            CompositionLocalProvider(
                LocalNavController provides navController,
                LocalFabController provides
                    retain {
                        FabStateController()
                    },
                LocalPlatform provides Platform.Desktop,
                LocalizedStrings provides localizedStrings,
            ) {
                LinkoraTheme(
                    fontScale = preferences.fontScale,
                    colorScheme = if (preferences.useDarkTheme) DarkColors else LightColors,
                    preferredFont = preferences.selectedFont,
                ) {
                    Scaffold(
                        topBar = {
                            if (useLinkoraTopDecoratorOnDesktop) {
                                WindowDraggableArea {
                                    TopDecorator(
                                        preferences = preferences,
                                        minimize = {
                                            windowState.isMinimized = true
                                        },
                                        currentPlacement = windowState.placement,
                                        changePlacement = {
                                            windowState.placement = it
                                        },
                                    )
                                }
                            }
                        },
                        modifier =
                            Modifier.border(
                                0.5.dp,
                                MaterialTheme.colorScheme.outline.copy(0.25f),
                            ),
                    ) {
                        App(modifier = Modifier.padding(it))
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplicationScope.TopDecorator(
    preferences: AppPreferences,
    minimize: () -> Unit,
    currentPlacement: WindowPlacement,
    changePlacement: (WindowPlacement) -> Unit,
) {
    val localizedStrings = LocalizedStrings.current
    Column {
        Box(Modifier.fillMaxWidth().padding(2.dp), contentAlignment = Alignment.CenterEnd) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.CenterStart),
            ) {
                if (preferences.isServerConfigured()) {
                    Spacer(Modifier.padding(start = 15.dp))
                    Icon(
                        imageVector = Icons.WbCloudy,
                        contentDescription = null,
                    )
                }
                Spacer(
                    Modifier.padding(
                        start = if (!preferences.isServerConfigured()) 15.dp else 5.dp,
                    ),
                )
                Text(
                    text = localizedStrings.Linkora,
                    style = MaterialTheme.wordmarkStyle,
                    fontSize = 16.sp,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    modifier = Modifier.pointerHoverIcon(icon = PointerIcon.Hand),
                    onClick = minimize,
                ) {
                    Icon(imageVector = Icons.Minimize, contentDescription = null)
                }
                IconButton(
                    modifier = Modifier.pointerHoverIcon(icon = PointerIcon.Hand),
                    onClick = {
                        if (currentPlacement == WindowPlacement.Fullscreen) {
                            changePlacement(WindowPlacement.Floating)
                        } else {
                            changePlacement(WindowPlacement.Fullscreen)
                        }
                    },
                ) {
                    Icon(
                        imageVector =
                            if (currentPlacement != WindowPlacement.Fullscreen) {
                                Icons.Maximize
                            } else {
                                Icons.Window
                            },
                        contentDescription = null,
                    )
                }
                IconButton(
                    modifier = Modifier.pointerHoverIcon(icon = PointerIcon.Hand),
                    onClick = {
                        this@TopDecorator.exitApplication()
                    },
                ) {
                    Icon(imageVector = Icons.Close, contentDescription = null)
                }
            }
        }
        HorizontalDivider()
    }
}
