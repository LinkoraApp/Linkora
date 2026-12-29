package com.sakethh.linkora.ui.model

import com.sakethh.linkora.ui.config.SortingType

data class SortingBtmSheet(
    val sortingName: String,
    val onClick: () -> Unit,
    val sortingType: SortingType,
)
