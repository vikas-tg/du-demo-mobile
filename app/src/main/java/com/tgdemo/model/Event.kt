package com.tgdemo.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes

data class Event(
    val title: String,
    val artists: String,
    val location: String,
    val date: String,
    @RawRes val videoRes: Int,
    @DrawableRes val thumbRes: Int,
)