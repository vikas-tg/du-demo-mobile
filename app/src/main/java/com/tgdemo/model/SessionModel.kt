package com.tgdemo.model

import kotlinx.serialization.Serializable

@Serializable
data class SessionModel(
    val session_id: String,
    val message_count: String,
    val created: Boolean,
)
