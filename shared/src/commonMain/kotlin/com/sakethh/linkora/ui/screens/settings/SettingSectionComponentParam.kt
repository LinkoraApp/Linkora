package com.sakethh.linkora.ui.screens.settings

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Stable
data class SettingSectionComponentParam @OptIn(ExperimentalMaterial3ExpressiveApi::class) constructor(
    val onClick: () -> Unit,
    val sectionTitle: String,
    val sectionIcon: ImageVector,
    val shouldArrowIconAppear: Boolean = true,
    val textStyle: @Composable () -> TextStyle = {
        MaterialTheme.typography.headlineSmall
    },
    val bottomSpacing: Dp = 10.dp,
)
