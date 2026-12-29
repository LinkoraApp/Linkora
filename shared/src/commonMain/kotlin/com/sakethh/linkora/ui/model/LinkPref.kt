package com.sakethh.linkora.ui.model

data class LinkPref(
    val title: String,
    val onClick: () -> Unit,
    val isSwitchChecked: () -> Boolean,
)
