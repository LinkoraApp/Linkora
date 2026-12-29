package com.sakethh.linkora.ui.components.sorting

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sakethh.linkora.di.linkoraViewModel
import com.sakethh.linkora.domain.AppPreferences
import com.sakethh.linkora.domain.ComposableContent
import com.sakethh.linkora.ui.screens.settings.SettingComponentParam
import com.sakethh.linkora.ui.LocalizedStrings
import com.sakethh.linkora.ui.config.SortingBtmSheetType
import com.sakethh.linkora.ui.config.SortingType
import com.sakethh.linkora.ui.screens.collections.components.ItemDivider
import com.sakethh.linkora.ui.screens.settings.common.composables.SettingComponent
import com.sakethh.linkora.ui.utils.pressScaleEffect
import com.sakethh.linkora.ui.utils.highlightOnFocused
import kotlinx.coroutines.launch

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
fun SortingBottomSheet(sortingBottomSheetParam: SortingBottomSheetParam) {
    val localizedStrings = LocalizedStrings.current
    val coroutineScope = rememberCoroutineScope()
    val sortingBtmSheetVM: SortingBtmSheetVM = linkoraViewModel()
    val preferences by sortingBtmSheetVM.preferencesAsFlow.collectAsStateWithLifecycle()
    val linksSortingSelectedState = rememberSaveable {
        mutableStateOf(sortingBottomSheetParam.showLinksSelection.value)
    }
    val foldersSortingSelectedState = rememberSaveable {
        mutableStateOf(sortingBottomSheetParam.showFoldersSelection.value)
    }
    val didAnyCheckBoxStateChanged = rememberSaveable {
        mutableStateOf(false)
    }
    val hideBtmSheet: () -> Unit = {
        coroutineScope
            .launch {
                sortingBottomSheetParam.bottomModalSheetState.hide()
            }
            .invokeOnCompletion {
                sortingBottomSheetParam.onDismiss()
            }
    }
    val sortByContent: ComposableContent = {
        sortingBtmSheetVM.sortingBtmSheetData(localizedStrings).forEach {
            val isSelected =
                it.sortingType == SortingType.valueOf(preferences.selectedSortingType) &&
                    !didAnyCheckBoxStateChanged.value
            Row(
                modifier =
                    Modifier.pointerHoverIcon(icon = PointerIcon.Hand)
                        .highlightOnFocused()
                        .clickable(
                            onClick = {
                                sortingBottomSheetParam.onSelected(
                                    it.sortingType,
                                    linksSortingSelectedState.value,
                                    foldersSortingSelectedState.value,
                                )
                                it.onClick()
                                hideBtmSheet()
                            },
                        )
                        .pressScaleEffect()
                        .padding(start = 15.dp)
                        .fillMaxWidth()
                        .wrapContentHeight(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = it.sortingName,
                    style =
                        if (isSelected) MaterialTheme.typography.bodyLargeEmphasized
                        else MaterialTheme.typography.bodyLarge,
                    color =
                        if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            LocalTextStyle.current.color
                        },
                )
                RadioButton(
                    selected =
                        it.sortingType.name == preferences.selectedSortingType &&
                            !didAnyCheckBoxStateChanged.value,
                    onClick = {
                        sortingBottomSheetParam.onSelected(
                            it.sortingType,
                            linksSortingSelectedState.value,
                            foldersSortingSelectedState.value,
                        )
                        it.onClick()
                        hideBtmSheet()
                    },
                    modifier =
                        Modifier.padding(end = 5.dp).pointerHoverIcon(icon = PointerIcon.Hand),
                )
            }
        }
    }
    ModalBottomSheet(
        sheetState = sortingBottomSheetParam.bottomModalSheetState,
        onDismissRequest = hideBtmSheet,
    ) {
        Column(modifier = Modifier.animateContentSize()) {
            Text(
                text = localizedStrings.SortBy,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 15.dp),
            )
            val isFolderScreen =
                sortingBottomSheetParam.sortingBtmSheetType ==
                    SortingBtmSheetType.REGULAR_FOLDER_SCREEN ||
                    sortingBottomSheetParam.sortingBtmSheetType ==
                        SortingBtmSheetType.ARCHIVE_FOLDER_SCREEN
            if (isFolderScreen) {
                Spacer(modifier = Modifier.height(10.dp))
            }
            if (
                isFolderScreen &&
                    (foldersSortingSelectedState.value || linksSortingSelectedState.value)
            ) {
                Text(
                    text = localizedStrings.SortBy,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 15.dp, top = 20.dp),
                )
                sortByContent()
            }
            if (
                sortingBottomSheetParam.sortingBtmSheetType !=
                    SortingBtmSheetType.REGULAR_FOLDER_SCREEN &&
                    sortingBottomSheetParam.sortingBtmSheetType !=
                        SortingBtmSheetType.ARCHIVE_FOLDER_SCREEN
            ) {
                sortByContent()
            }
            ItemDivider(
                paddingValues =
                    PaddingValues(
                        top = 10.dp,
                        start = 15.dp,
                        end = 15.dp,
                        bottom = 18.dp,
                    ),
            )
            SettingComponent(
                SettingComponentParam(
                    title = localizedStrings.ForceShuffleLinks,
                    doesDescriptionExists = true,
                    description = localizedStrings.ForceShuffleLinksDesc,
                    isSwitchNeeded = true,
                    isSwitchEnabled = preferences.forceShuffleLinks,
                    onSwitchStateChange = {
                        sortingBtmSheetVM.changeSettingPreferenceValue(
                            preference = AppPreferences.FORCE_SHUFFLE_LINKS,
                            newValue = it,
                            onCompletion = hideBtmSheet,
                        )
                    },
                    isIconNeeded = false,
                ),
            )
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}
