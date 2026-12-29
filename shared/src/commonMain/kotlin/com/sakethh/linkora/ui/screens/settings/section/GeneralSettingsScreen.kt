package com.sakethh.linkora.ui.screens.settings.section

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Start
import androidx.compose.material.icons.filled.VideoLabel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sakethh.linkora.di.linkoraViewModel
import com.sakethh.linkora.domain.AppPreferences
import com.sakethh.linkora.domain.Platform
import com.sakethh.linkora.ui.screens.settings.SettingComponentParam
import com.sakethh.linkora.ui.LocalNavController
import com.sakethh.linkora.ui.LocalPlatform
import com.sakethh.linkora.ui.LocalizedStrings
import com.sakethh.linkora.ui.components.HorizontalInfoCard
import com.sakethh.linkora.ui.config.AppIconCode
import com.sakethh.linkora.ui.theme.Font
import com.sakethh.linkora.ui.screens.settings.SettingsScreenViewModel
import com.sakethh.linkora.ui.screens.settings.common.composables.SettingComponent
import com.sakethh.linkora.ui.screens.settings.common.composables.SettingsSectionScaffold
import com.sakethh.linkora.ui.utils.pressScaleEffect
import com.sakethh.linkora.ui.utils.addEdgeToEdgeScaffoldPadding
import com.sakethh.linkora.ui.utils.highlightOnFocused
import com.sakethh.linkora.utils.initialRoutePairs
import com.sakethh.linkora.utils.toInitialRoutePair
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.toPersistentList
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GeneralSettingsScreen() {
    val localizedStrings = LocalizedStrings.current
    val navController = LocalNavController.current
    val settingsScreenViewModel: SettingsScreenViewModel = linkoraViewModel()
    val preferences by settingsScreenViewModel.preferencesAsFlow.collectAsStateWithLifecycle()
    var showInitialNavigationChangerDialogBox by rememberSaveable {
        mutableStateOf(false)
    }
    val platform = LocalPlatform.current
    val onAndroidMobile = Platform.Android.onMobile()

    // TODO: GET RID OF THIS
    val generalSectionData =
        retain(preferences, localizedStrings) {
            settingsScreenViewModel.generalSection(
                onAndroidMobile,
                preferences,
                localizedStrings,
            )
        }
    val isLinkoraTopAppBarEnabled by
        rememberSaveable(preferences.useLinkoraTopDecoratorOnDesktop) {
            mutableStateOf(preferences.useLinkoraTopDecoratorOnDesktop)
        }
    var tempSelectedAppIcon by rememberSaveable {
        mutableStateOf(preferences.selectedAppIcon)
    }
    var showIconSwitchDialogBox by rememberSaveable {
        mutableStateOf(false)
    }
    val fontsEntries = retain {
        Font.entries.toPersistentList()
    }
    val initialRouteEntries =
        retain(localizedStrings) {
            initialRoutePairs(localizedStrings)
        }
    var fontScale by rememberSaveable { mutableFloatStateOf(preferences.fontScale) }
    SettingsSectionScaffold(
        topAppBarText = localizedStrings.General,
    ) { paddingValues, topAppBarScrollBehaviour ->
        LazyColumn(
            modifier =
                Modifier.fillMaxSize()
                    .addEdgeToEdgeScaffoldPadding(paddingValues)
                    .nestedScroll(topAppBarScrollBehaviour.nestedScrollConnection),
            verticalArrangement = Arrangement.spacedBy(30.dp),
        ) {
            item {
                Spacer(Modifier)
            }
            if (platform == Platform.Desktop) {
                item {
                    SettingComponent(
                        SettingComponentParam(
                            title = localizedStrings.TopDecoratorSetting,
                            doesDescriptionExists = true,
                            description = localizedStrings.TopDecoratorSettingDesc,
                            isSwitchNeeded = true,
                            isSwitchEnabled = isLinkoraTopAppBarEnabled,
                            onSwitchStateChange = {
                                settingsScreenViewModel.changeSettingPreferenceValue(
                                    preference = AppPreferences.DESKTOP_TOP_DECORATOR,
                                    newValue = it,
                                )
                            },
                            isIconNeeded = true,
                            icon = Icons.Default.VideoLabel,
                        ),
                    )
                }
            }
            items(
                generalSectionData,
                key = {
                    it.title
                },
            ) { setting ->
                SettingComponent(setting)
            }

            item {
                SettingComponent(
                    SettingComponentParam(
                        title = localizedStrings.ChangeInitialRoute,
                        doesDescriptionExists = true,
                        description = localizedStrings.ChangeInitialRouteDesc,
                        isSwitchNeeded = false,
                        isSwitchEnabled = true,
                        onSwitchStateChange = {
                            showInitialNavigationChangerDialogBox = true
                        },
                        isIconNeeded = true,
                        icon = Icons.Default.Start,
                    ),
                )
            }

            item {
                Column(
                    modifier =
                        Modifier.padding(
                                start = 25.dp,
                                end = 25.dp,
                                bottom = 15.dp,
                            )
                            .fillMaxWidth(),
                ) {
                    Text(text = "Font Scale", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(2.5.dp))
                    Text(
                        text = "Current Scale - ${fontScale}x",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Slider(
                        modifier = Modifier.fillMaxWidth(),
                        value = fontScale,
                        onValueChange = { fontScale = it },
                        valueRange = 1f..5f,
                        onValueChangeFinished = {
                            settingsScreenViewModel.changeSettingPreferenceValue(
                                preference = AppPreferences.FONT_SCALE,
                                newValue = fontScale,
                                onCompletion = {},
                            )
                        },
                    )
                }
            }
            if (platform is Platform.Android) {
                item {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth().padding(start = 15.dp, end = 15.dp),
                    )
                }
                item {
                    Text(
                        text = localizedStrings.SelectAnAppIcon,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 15.dp, end = 15.dp, bottom = 15.dp),
                    )
                    FlowRow(
                        modifier = Modifier.padding(start = 15.dp, end = 15.dp),
                        horizontalArrangement = Arrangement.spacedBy(15.dp),
                    ) {
                        AppIconCode.entries.forEach {
                            key(it.name) {
                                Box(
                                    Modifier.pointerHoverIcon(icon = PointerIcon.Hand)
                                        .highlightOnFocused()
                                        .clickable(
                                            interactionSource =
                                                remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = {
                                                showIconSwitchDialogBox = true
                                                tempSelectedAppIcon = it.name
                                            },
                                        )
                                        .pressScaleEffect()
                                        .size(65.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    with(this@FlowRow) {
                                        AnimatedVisibility(
                                            preferences.selectedAppIcon == it.name,
                                            enter = fadeIn(),
                                            exit = fadeOut(),
                                        ) {
                                            Box(
                                                modifier =
                                                    Modifier.fillMaxSize()
                                                        .border(
                                                            width = 5.dp,
                                                            color =
                                                                MaterialTheme.colorScheme.primary,
                                                            shape = CircleShape,
                                                        ),
                                            )
                                        }
                                    }
                                    Image(
                                        painter = painterResource(it.icon),
                                        contentDescription = null,
                                        modifier = Modifier.clip(CircleShape).size(50.dp),
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = localizedStrings.AppIconCurrentlyInUse,
                        style = MaterialTheme.typography.labelLarge,
                        modifier =
                            Modifier.padding(
                                start = 15.dp,
                                end = 15.dp,
                                top = 15.dp,
                                bottom = 5.dp,
                            ),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        text = preferences.selectedAppIcon,
                        style = MaterialTheme.typography.titleMedium,
                        modifier =
                            Modifier.padding(
                                start = 15.dp,
                                end = 15.dp,
                                bottom = 15.dp,
                            ),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
    var showIconSwitchingProgressbar by rememberSaveable {
        mutableStateOf(false)
    }
    if (showIconSwitchDialogBox) {
        AlertDialog(
            modifier = Modifier.animateContentSize(),
            onDismissRequest = {
                if (!showIconSwitchingProgressbar) {
                    showIconSwitchDialogBox = false
                }
            },
            confirmButton = {
                if (!showIconSwitchingProgressbar) {
                    Button(
                        onClick = {
                            showIconSwitchingProgressbar = true
                            settingsScreenViewModel.onIconChange(
                                newIconCode = tempSelectedAppIcon,
                                onCompletion = {
                                    showIconSwitchDialogBox = false
                                },
                            )
                        },
                        modifier =
                            Modifier.pressScaleEffect()
                                .pointerHoverIcon(icon = PointerIcon.Hand)
                                .fillMaxWidth()
                                .highlightOnFocused(shape = ButtonDefaults.shape),
                    ) {
                        Text(
                            text = localizedStrings.Confirm,
                            style = MaterialTheme.typography.labelLargeEmphasized,
                        )
                    }
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            },
            dismissButton = {
                if (!showIconSwitchingProgressbar) {
                    OutlinedButton(
                        onClick = {
                            showIconSwitchDialogBox = false
                        },
                        modifier =
                            Modifier.pressScaleEffect()
                                .pointerHoverIcon(icon = PointerIcon.Hand)
                                .fillMaxWidth()
                                .highlightOnFocused(shape = ButtonDefaults.shape),
                    ) {
                        Text(
                            text = localizedStrings.Cancel,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            },
            title = {
                Column {
                    AppIconCode.entries
                        .find {
                            it.name == tempSelectedAppIcon
                        }
                        ?.let {
                            Image(
                                painter = painterResource(it.icon),
                                modifier =
                                    Modifier.clip(RoundedCornerShape(15.dp))
                                        .border(
                                            width = 1.5.dp,
                                            color = MaterialTheme.colorScheme.primary.copy(0.5f),
                                            shape = RoundedCornerShape(15.dp),
                                        )
                                        .size(75.dp),
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                        }
                    Text(
                        text = localizedStrings.ChangeAppIcon,
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            },
            text = {
                Column {
                    Text(
                        text = localizedStrings.ChangeAppIconDesc,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    if (tempSelectedAppIcon == AppIconCode.must_be_weather.name) {
                        HorizontalInfoCard(
                            paddingValues = PaddingValues(top = 10.dp),
                            info = localizedStrings.ChangeInAppNameDesc,
                        )
                    }
                }
            },
        )
    }
    if (showInitialNavigationChangerDialogBox) {
        var selectedRoute by
            rememberSerializable(preferences.initialRouteId) {
                mutableStateOf(preferences.initialRouteId.toInitialRoutePair(localizedStrings))
            }

        SwitchDialogBox(
            title = localizedStrings.SelectTheInitialScreen,
            entries = initialRouteEntries,
            selected = {
                selectedRoute == it
            },
            onEntryClick = {
                selectedRoute = it
            },
            onDismissRequest = {
                showInitialNavigationChangerDialogBox = false
            },
            onConfirm = {
                settingsScreenViewModel.changeSettingPreferenceValue(
                    AppPreferences.INITIAL_ROUTE_ID,
                    selectedRoute.second,
                )
                showInitialNavigationChangerDialogBox = false
            },
            entryLabel = {
                it.first
            },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun <T> SwitchDialogBox(
    title: String,
    entries: PersistentList<T>,
    entryLabel: (T) -> String = { it.toString() },
    selected: (T) -> Boolean,
    onEntryClick: (T) -> Unit,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
) {
    val localizedStrings = LocalizedStrings.current
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier =
                    Modifier.pointerHoverIcon(icon = PointerIcon.Hand)
                        .fillMaxWidth()
                        .highlightOnFocused(shape = ButtonDefaults.shape),
            ) {
                Text(
                    text = localizedStrings.Confirm,
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismissRequest,
                modifier =
                    Modifier.pointerHoverIcon(icon = PointerIcon.Hand)
                        .fillMaxWidth()
                        .highlightOnFocused(shape = ButtonDefaults.shape),
            ) {
                Text(
                    text = localizedStrings.Cancel,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
                entries.forEach {
                    Row(
                        modifier =
                            Modifier.pointerHoverIcon(icon = PointerIcon.Hand)
                                .highlightOnFocused()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        onEntryClick(it)
                                    },
                                )
                                .fillMaxWidth()
                                .pressScaleEffect(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            modifier = Modifier.pointerHoverIcon(icon = PointerIcon.Hand),
                            selected = selected(it),
                            onClick = {
                                onEntryClick(it)
                            },
                        )
                        Text(
                            style =
                                if (selected(it)) {
                                    MaterialTheme.typography.titleMediumEmphasized
                                } else {
                                    MaterialTheme.typography.titleMedium
                                },
                            text = entryLabel(it),
                            color =
                                if (selected(it)) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    LocalContentColor.current
                                },
                        )
                    }
                }
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
            )
        },
    )
}
