package com.sakethh.linkora.data.remote.dto.localization

import kotlinx.serialization.Serializable

@Serializable
data class LocalizationInfoDTO(
    val availableLanguages:
        List<com.sakethh.linkora.data.remote.dto.localization.AvailableLanguageDTO>,
    val totalAvailableLanguages: Int,
    val totalStrings: Int,
    val lastUpdatedOn: String,
)
