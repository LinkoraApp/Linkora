package com.sakethh.linkora

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.rememberNavController
import com.sakethh.linkora.ui.App
import com.sakethh.linkora.ui.FabStateController
import com.sakethh.linkora.ui.LocalFabController
import com.sakethh.linkora.ui.LocalNavController
import com.sakethh.linkora.ui.LocalPlatform
import com.sakethh.linkora.ui.LocalizedStrings
import com.sakethh.linkora.ui.components.NotificationPermissionDialogBox
import com.sakethh.linkora.ui.theme.LinkoraTheme
import com.sakethh.linkora.utils.AndroidUIEvent
import com.sakethh.linkora.utils.AndroidUIEvent.pushUIEvent
import com.sakethh.linkora.utils.currentAndroidPlatform
import com.sakethh.linkora.utils.getAppColorScheme

class MainActivity : ComponentActivity() {
    companion object {
        var wasLaunched = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            val navController = rememberNavController()
            val coroutineScope = rememberCoroutineScope()
            val storageRuntimePermission =
                rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                    onResult = { permissionGranted ->
                        coroutineScope.pushUIEvent(
                            AndroidUIEvent.Type.StoragePermissionGrantedForAndBelowQ(
                                isGranted = permissionGranted,
                            ),
                        )
                    },
                )
            val notificationRuntimePermission =
                rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                    onResult = { permissionGranted ->
                        coroutineScope.pushUIEvent(
                            AndroidUIEvent.Type.NotificationPermissionState(
                                isGranted = permissionGranted,
                            ),
                        )
                    },
                )

            var showNotificationPermissionDialog by rememberSaveable {
                mutableStateOf(false)
            }

            val activityResultLauncherForFileImport =
                rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri?
                    ->
                    coroutineScope.pushUIEvent(
                        AndroidUIEvent.Type.UriOfTheFileForImporting(
                            uri,
                        ),
                    )
                }
            val localContext = LocalContext.current
            val activityResultLauncherForPickingADirectory =
                rememberLauncherForActivityResult(
                    contract = OpenDocumentTreeWithPermissionsContract(),
                ) { uri: Uri? ->
                    uri?.let {
                        val flags =
                            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                Intent.FLAG_GRANT_WRITE_URI_PERMISSION

                        val isUriPermissionPersisted =
                            contentResolver.persistedUriPermissions.any { uriPermission ->
                                uriPermission.uri == uri
                            }
                        if (isUriPermissionPersisted) {
                            localContext.contentResolver.releasePersistableUriPermission(uri, flags)
                        }
                        localContext.contentResolver.takePersistableUriPermission(uri, flags)
                    }
                    coroutineScope.pushUIEvent(
                        AndroidUIEvent.Type.PickedDirectory(
                            uri,
                        ),
                    )
                }
            val mainVM =
                viewModel<MainVM>(
                    factory =
                        viewModelFactory {
                            initializer {
                                MainVM(
                                    launchAction = {
                                        when (it) {
                                            Action.LaunchDirectoryPicker -> {
                                                activityResultLauncherForPickingADirectory.launch(
                                                    null,
                                                )
                                            }

                                            is Action.LaunchFileImport -> {
                                                activityResultLauncherForFileImport.launch(
                                                    it.fileType,
                                                )
                                            }

                                            Action.LaunchWriteExternalStoragePermission -> {
                                                storageRuntimePermission.launch(
                                                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                                )
                                            }

                                            Action.Minimize -> moveTaskToBack(true)

                                            Action.ShowNotificationPermissionDialog -> {
                                                showNotificationPermissionDialog = true
                                            }
                                        }
                                    },
                                )
                            }
                        },
                )
            splashScreen.setKeepOnScreenCondition {
                mainVM.shouldKeepSplashScreen.value
            }
            val preferences by mainVM.preferencesAsFlow.collectAsStateWithLifecycle()
            val localizedStrings by mainVM.localizedStrings.collectAsStateWithLifecycle()
            CompositionLocalProvider(
                LocalNavController provides navController,
                LocalFabController provides
                    retain {
                        FabStateController()
                    },
                LocalPlatform provides
                    remember(
                        LocalWindowInfo.current.containerSize,
                        LocalConfiguration.current.orientation,
                    ) {
                        currentAndroidPlatform()
                    },
                LocalizedStrings provides localizedStrings,
            ) {
                val context = LocalContext.current
                val isSystemInDarkTheme = isSystemInDarkTheme()

                val colorScheme =
                    retain(isSystemInDarkTheme, preferences) {
                        getAppColorScheme(preferences, context, isSystemInDarkTheme)
                    }

                LinkoraTheme(
                    fontScale = preferences.fontScale,
                    colorScheme = colorScheme,
                    preferredFont = preferences.selectedFont,
                ) {
                    Surface {
                        App()
                    }
                    NotificationPermissionDialogBox(
                        isVisible = showNotificationPermissionDialog,
                        hideDialog = {
                            showNotificationPermissionDialog = false
                        },
                        launchRuntimePermission = {
                            notificationRuntimePermission.launch(
                                Manifest.permission.POST_NOTIFICATIONS,
                            )
                        },
                    )
                }
            }
        }
        wasLaunched = true
    }
}

class OpenDocumentTreeWithPermissionsContract : ActivityResultContracts.OpenDocumentTree() {
    override fun createIntent(
        context: Context,
        input: Uri?,
    ): Intent =
        super.createIntent(context, input).apply {
            listOf(
                    Intent.FLAG_GRANT_PREFIX_URI_PERMISSION,
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
                .forEach {
                    addFlags(it)
                }
        }
}
