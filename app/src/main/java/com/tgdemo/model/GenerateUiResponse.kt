package com.tgdemo.model

import com.tgdemo.helper.UIElement

data class GenerateUiResponse(
    val success: Boolean,
    val ui: UIElement?,       // your custom UI structure class
    val error: String?,
    val session_id: String?,
    val message_count: Int?
)

