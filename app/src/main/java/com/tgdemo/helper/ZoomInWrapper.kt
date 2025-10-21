package com.tgdemo.helper

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ZoomInWrapper(
    durationMillis: Int = 1500,
    delayMillis: Long = 100,
    content: @Composable () -> Unit,
) {

    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        scope.launch {
            delay(delayMillis)
            visible = true
        }
    }
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(
            animationSpec = tween(
                durationMillis = durationMillis,
                delayMillis = 500,
                easing = FastOutSlowInEasing
            )
        ),
        exit = scaleOut(
            animationSpec = tween(
                durationMillis = durationMillis,
                delayMillis = 300,
                easing = FastOutSlowInEasing
            )
        )
    ) {
        content()
    }
}
