package com.sakethh.linkora.data.remote.sync

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class WebSocketEvent(
    val operation: String,
    val payload: JsonElement,
)
