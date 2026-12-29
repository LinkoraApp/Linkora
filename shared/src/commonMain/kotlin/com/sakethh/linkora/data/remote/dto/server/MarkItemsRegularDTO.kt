package com.sakethh.linkora.data.remote.dto.server

import kotlinx.serialization.Serializable

@Serializable
data class MarkItemsRegularDTO(
    val foldersIds: List<Long>,
    val linkIds: List<Long>,
    val eventTimestamp: Long,
    val correlation: com.sakethh.linkora.data.remote.dto.server.Correlation? = null,
)
