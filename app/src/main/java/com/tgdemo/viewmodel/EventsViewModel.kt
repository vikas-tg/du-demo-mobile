package com.tgdemo.viewmodel

import androidx.lifecycle.ViewModel
import com.tgdemo.R
import com.tgdemo.model.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EventsViewModel @Inject constructor() : ViewModel() {

    val events = listOf(
        Event(
            title = "Skyline Sessions: Martin Garrix",
            artists = "Martin Garrix | Justin Mylo",
            location = "Dubai | Coca-Cola Arena",
            date = "Fri, 21 Nov, 9:00 PM",
            videoRes = R.raw.video1,
            thumbRes = R.drawable.ss1
        ),
        Event(
            title = "Global Art Forum: Dubai 2025",
            artists = "Refik Anadol | TeamLab",
            location = "Dubai | Museum of the Future",
            date = "Wed, 03 Dec, 10:00 AM",
            videoRes = R.raw.video2,
            thumbRes = R.drawable.ss2
        ),
        Event(
            title = "Desert Soundwave Festival",
            artists = "Kygo | Amr Diab",
            location = "Dubai | Al Marmoom Desert",
            date = "Wed, 31 Dec, 6:00 PM",
            videoRes = R.raw.video3,
            thumbRes = R.drawable.ss3
        ),
    )
}