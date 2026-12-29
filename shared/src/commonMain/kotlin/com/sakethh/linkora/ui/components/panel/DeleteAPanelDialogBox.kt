package com.sakethh.linkora.ui.components.panel

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.sakethh.linkora.ui.LocalizedStrings
import com.sakethh.linkora.ui.utils.pressScaleEffect
import com.sakethh.linkora.ui.utils.highlightOnFocused
import com.sakethh.linkora.utils.replaceActual

data class DeleteAPanelDialogBoxParam(
    val isDialogBoxVisible: MutableState<Boolean>,
    val onDeleteClick: (onCompletion: () -> Unit) -> Unit,
    val panelName: String,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DeleteAPanelDialogBox(deleteAPanelDialogBoxParam: DeleteAPanelDialogBoxParam) {
    val localizedStrings = LocalizedStrings.current
    if (deleteAPanelDialogBoxParam.isDialogBoxVisible.value) {
        val isInProgress = rememberSaveable {
            mutableStateOf(false)
        }
        AlertDialog(
            confirmButton = {
                if (isInProgress.value) return@AlertDialog
                Button(
                    modifier =
                        Modifier.fillMaxWidth()
                            .pressScaleEffect()
                            .highlightOnFocused(shape = ButtonDefaults.shape),
                    onClick = {
                        isInProgress.value = true
                        deleteAPanelDialogBoxParam.onDeleteClick(
                            {
                                isInProgress.value = false
                                deleteAPanelDialogBoxParam.isDialogBoxVisible.value = false
                            },
                        )
                    },
                ) {
                    Text(
                        text = localizedStrings.PermanentlyDeleteThePanel,
                        style = MaterialTheme.typography.labelLargeEmphasized,
                    )
                }
            },
            dismissButton = {
                if (!isInProgress.value) {
                    OutlinedButton(
                        modifier =
                            Modifier.fillMaxWidth()
                                .pressScaleEffect()
                                .highlightOnFocused(shape = ButtonDefaults.shape),
                        onClick = {
                            deleteAPanelDialogBoxParam.isDialogBoxVisible.value = false
                        },
                    ) {
                        Text(
                            text = localizedStrings.Cancel,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                } else {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
            },
            title = {
                Text(
                    text =
                        localizedStrings.AreYouSureWantToDeleteThePanel.replaceActual(
                            deleteAPanelDialogBoxParam.panelName,
                        ),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Start,
                )
            },
            text = {
                Text(
                    text = localizedStrings.OnceDeletedThisPanelCannotBeRestored,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Start,
                )
            },
            onDismissRequest = {
                if (!isInProgress.value) {
                    deleteAPanelDialogBoxParam.isDialogBoxVisible.value = false
                }
            },
        )
    }
}
