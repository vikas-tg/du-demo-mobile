package com.tgdemo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay


/**
 * A composable that animates its content's appearance.
 * The animation is a fade-in and slide-in from the top, with a delay based on the item's index.
 * This creates a staggered animation effect when used in a list.
 *
 * @param index The index of the item, used to calculate the animation delay.
 * @param content The composable content to be animated.
 */
@Composable
fun AnimatedItem(
    index: Int,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }

    // Trigger the animation with delay based on item index
    LaunchedEffect(Unit) {
        delay(index * 150L) // 150ms gap between each item
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(600)) + slideInVertically(
            initialOffsetY = { it / 3 },
            animationSpec = tween(600)
        )
    ) {
        content()
    }
}


