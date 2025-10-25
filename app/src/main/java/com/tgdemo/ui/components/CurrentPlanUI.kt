package com.tgdemo.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tgdemo.model.CurrentPlanDetails
import com.tgdemo.ui.AnimatedItem
import com.tgdemo.ui.theme.uxum
import kotlinx.coroutines.delay

/**
 * A composable that displays the user's current plan in an expandable card.
 * The UI consists of a title "Your Plan" and a card that shows the plan name.
 * The card can be tapped to expand and show the plan's description.
 *
 * @param currentPlanDetails The data object containing details about the current plan.
 */
@Composable
fun CurrentPlanUI(currentPlanDetails: CurrentPlanDetails) {
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f)
    val interactionSource = remember { MutableInteractionSource() }

    AnimatedColumn(
        modifier = Modifier
            .fillMaxWidth()
//            .background(Color(0xFFF9F9F9))
            .padding(horizontal = 12.dp, vertical = 4.dp), delayBetweenItems = 200
    ) {
        AnimatedItem(index = 1) {
            Text(
                text = "Your Plan",
                color = Color.White,
                fontFamily = uxum,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 0.8.sp
            )
        }

        AnimatedItem(index = 2) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize() // magic: auto-animates size changes
                    .clickable(
                        interactionSource = interactionSource, indication = null
                    ) { expanded = !expanded },
                border = BorderStroke(1.dp, Color.White),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.2f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        SlideFadeItem(true, enterDelayMs = 1250) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = currentPlanDetails.currentPlan?.name ?: "New BMP200",
                                    color = Color(0xFFFFFFFF),
                                    fontSize = 20.sp,
                                    fontFamily = uxum,
                                    fontWeight = FontWeight.Bold
                                )

                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.rotate(rotation)
                                )
                            }
                        }
                        if (expanded) {
                            Spacer(modifier = Modifier.height(8.dp))
                            SlideFadeItem(true, enterDelayMs = 400) {
                                Text(
                                    text = currentPlanDetails.currentPlan?.description
                                        ?: "New BMP200",
                                    color = Color.White,
                                    fontFamily = uxum,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                }
            }
        }
    }
}


/**
 * A composable that arranges its children in a column and animates their appearance.
 * Each child fades and slides in sequentially, with a customizable delay between them.
 *
 * This composable uses a `CompositionLocalProvider` trick to intercept its children
 * from the `content` lambda. It first lays them out in a hidden `Column` to collect them,
 * then iterates through the collected children in a visible `Column`, applying animations
 * to each one.
 *
 * @param modifier The modifier to be applied to the `AnimatedColumn`.
 * @param delayBetweenItems The delay in milliseconds between the start of each child's animation.
 * @param content The composable content to be animated. Children should be direct descendants.
 */
@Composable
fun AnimatedColumn(
    modifier: Modifier = Modifier,
    delayBetweenItems: Int = 100,
    content: @Composable ColumnScope.() -> Unit,
) {
    val children = mutableListOf<@Composable () -> Unit>()

    // Use CompositionLocalProvider trick to capture each child
    CompositionLocalProvider(
        LocalAnimatedItemCollector provides { children.add(it) }) {
        Column(
            modifier = modifier,
            content = content,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        )
    }

    // Animate collected items
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        children.forEachIndexed { index, child ->
            var visible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(index * delayBetweenItems.toLong())
                visible = true
            }
            SlideFadeItem(visible = visible) {
                child()
            }
        }
    }
}

/**
 * A `CompositionLocal` used by `AnimatedColumn` to capture its children composables.
 * This is a pattern to intercept children from a content slot. The `AnimatedColumn` provides
 * a lambda that adds the child to a list.
 */
private val LocalAnimatedItemCollector =
    compositionLocalOf<(@Composable () -> Unit) -> Unit> { error("No collector!") }


/**
 * A composable that wraps its content in an `AnimatedVisibility` to create a slide-in and
 * fade-in effect.
 *
 * @param visible A boolean that controls the visibility of the content. The enter animation runs when it becomes true.
 * @param modifier The modifier to be applied to the `AnimatedVisibility` container.
 * @param enterDelayMs An optional delay in milliseconds before the enter animation starts.
 * @param content The composable content to be animated.
 */
@Composable
fun SlideFadeItem(
    visible: Boolean,
    modifier: Modifier = Modifier,
    enterDelayMs: Int = 0,
    content: @Composable () -> Unit,
) {
    val enter = remember {
        slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
        ) + fadeIn(animationSpec = tween(300))
    }
    AnimatedVisibility(
        visible = visible,
        enter = enter.delay(enterDelayMs),
        exit = fadeOut(animationSpec = tween(220)),
        modifier = modifier
    ) {
        content()
    }
}


/**
 * An extension function on `EnterTransition` to add a delay to the start of the transition.
 * It works by combining the existing transition with a `fadeIn` that has a duration of 0
 * but a specified `delayMillis`.
 * @param delayMs The delay in milliseconds.
 */
private fun EnterTransition.delay(delayMs: Int): EnterTransition =
    this + fadeIn(animationSpec = tween(0, delayMillis = delayMs))