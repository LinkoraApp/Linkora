package com.sakethh.linkora.ui.components.folder

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import com.sakethh.linkora.ui.LocalizedStrings
import com.sakethh.linkora.ui.domain.model.AddNewFolderDialogBoxParam
import com.sakethh.linkora.ui.utils.pressScaleEffect
import com.sakethh.linkora.utils.highlightOnFocused
import com.sakethh.linkora.utils.inDoubleQuotes
import com.sakethh.linkora.utils.replaceActual

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AddANewFolderDialogBox(addNewFolderDialogBoxParam: AddNewFolderDialogBoxParam) {
    val localizedStrings = LocalizedStrings.current
    val scrollState = rememberScrollState()
    val isFolderCreationInProgress = rememberSaveable {
        mutableStateOf(false)
    }
    val folderNameTextFieldValue = rememberSaveable {
        mutableStateOf("")
    }
    val noteTextFieldValue = rememberSaveable {
        mutableStateOf("")
    }
    val focusRequester = remember {
        FocusRequester()
    }
    AlertDialog(
        dismissButton = {
            if (!isFolderCreationInProgress.value) {
                OutlinedButton(
                    modifier =
                        Modifier.pointerHoverIcon(icon = PointerIcon.Hand)
                            .highlightOnFocused(shape = ButtonDefaults.shape)
                            .fillMaxWidth()
                            .pressScaleEffect(),
                    onClick = addNewFolderDialogBoxParam.onDismiss,
                ) {
                    Text(
                        text = localizedStrings.Cancel,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        },
        confirmButton = {
            if (!isFolderCreationInProgress.value) {
                Button(
                    modifier =
                        Modifier.pointerHoverIcon(icon = PointerIcon.Hand)
                            .highlightOnFocused(shape = ButtonDefaults.shape)
                            .fillMaxWidth()
                            .pressScaleEffect(),
                    onClick = {
                        isFolderCreationInProgress.value = true
                        addNewFolderDialogBoxParam.onFolderCreateClick(
                            folderNameTextFieldValue.value,
                            noteTextFieldValue.value,
                            {
                                addNewFolderDialogBoxParam.onDismiss()
                                isFolderCreationInProgress.value = false
                            },
                        )
                    },
                ) {
                    Text(
                        text = localizedStrings.Create,
                        style = MaterialTheme.typography.labelLargeEmphasized,
                    )
                }
            }
        },
        modifier = Modifier.animateContentSize().wrapContentHeight(),
        onDismissRequest = {
            if (!isFolderCreationInProgress.value) {
                addNewFolderDialogBoxParam.onDismiss()
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(scrollState)) {
                OutlinedTextField(
                    readOnly = isFolderCreationInProgress.value,
                    modifier = Modifier.focusRequester(focusRequester).fillMaxWidth(),
                    maxLines = 1,
                    label = {
                        Text(
                            text = localizedStrings.FolderName,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    singleLine = true,
                    value = folderNameTextFieldValue.value,
                    onValueChange = {
                        folderNameTextFieldValue.value = it
                    },
                )
                LaunchedEffect(Unit) {
                    focusRequester.requestFocus()
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    readOnly = isFolderCreationInProgress.value,
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(
                            text = localizedStrings.NoteForCreatingTheFolder,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    value = noteTextFieldValue.value,
                    onValueChange = {
                        noteTextFieldValue.value = it
                    },
                )
                if (isFolderCreationInProgress.value) {
                    Spacer(modifier = Modifier.height(40.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        },
        title = {
            Text(
                text =
                    if (
                        addNewFolderDialogBoxParam.inCollectionDetailPane &&
                            addNewFolderDialogBoxParam.currentFolder != null
                    ) {
                        localizedStrings.CreateANewFolderIn.replaceActual(
                            addNewFolderDialogBoxParam.currentFolder.name.inDoubleQuotes(),
                        )
                    } else {
                        localizedStrings.CreateANewFolder
                    },
                style = MaterialTheme.typography.titleLarge,
            )
        },
    )
}
