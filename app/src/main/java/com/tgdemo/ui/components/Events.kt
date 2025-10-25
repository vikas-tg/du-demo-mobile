package com.tgdemo.ui.components

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.tgdemo.R
import com.tgdemo.model.Events
import com.tgdemo.ui.AnimatedItem
import com.tgdemo.ui.theme.clashDisplay
import com.tgdemo.ui.theme.uxum
import kotlin.math.absoluteValue

/**
 * A composable that displays the main screen for events.
 * It includes a title and a horizontal pager of event cards.
 *
 * @param events The list of [Events] to be displayed.
 */
@Composable
fun EventScreenUI(events: ArrayList<Events>) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (events.isNotEmpty())
            AnimatedItem(index = 1) {
                Text(
                    text = "Event Near by",
                    color = Color.White,
                    fontFamily = uxum,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        EventUI(events)
    }
}


/**
 * A composable that displays a horizontal pager of events.
 * It uses a [HorizontalPager] to show event cards with a parallax and scale effect.
 * It also manages an [ExoPlayer] instance to play videos for the currently focused event.
 * @param events The list of [Events] to be displayed in the pager.
 */
@Composable
fun EventUI(events: List<Events>) {

    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
            volume = 0f // mute for preview
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }
// 1. Remember the PagerState
    val pagerState = rememberPagerState(pageCount = { events.size })


    // 2. Create the HorizontalPager
    AnimatedItem(index = 4) {
        HorizontalPager(
            state = pagerState,
            flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                pagerSnapDistance = PagerSnapDistance.atMost(0)
            ),
            contentPadding = PaddingValues(horizontal = 64.dp),
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val isCurrentPage = pagerState.currentPage == page

//            val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
//            //        val scale = 1f - (abs(pageOffset) * 0.2f)
//            val scale by animateFloatAsState(
//                targetValue = 1f - (abs(pageOffset) * 0.05f),
//                label = "pager_scale_animation"
//            )


            val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val scale = lerp(
                start = 0.85f, // Scale for non-selected items
                stop = 1f,    // Scale for selected item
                fraction = 1f - pageOffset.absoluteValue.coerceIn(0f, 1f)
            )

            // Scale and alpha depending on distance from center

            val alpha = lerp(0.6f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
            val rotationY = lerp(-12f, 0f, 1f - pageOffset.coerceIn(0f, 1f))

            val ld = LocalDensity.current.density

            // The content for each page
            // 'page' is the index of the current page
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                        this.rotationY = rotationY
                        cameraDistance = 12 * density
                    }
                    .clickable { /* Handle card click */ },
                contentAlignment = Alignment.TopStart
            ) {
                EventCard(
                    event = events[page],
                    Modifier.graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.rotationY = -2f // Tilt the card on the Y-axis
                        this.rotationX = 1f  // Tilt the card on the X-axis
                        // Add a perspective effect
                        cameraDistance = 12f * ld
                    },
                    exoPlayer = if (isCurrentPage && events[page].image?.endsWith("mp4") == true) exoPlayer else null
                )
            }
        }
    }
}


@SuppressLint("UnsafeOptInUsageError")
@Composable
fun EventCard(event: Events, modifier: Modifier, exoPlayer: ExoPlayer? = null) {
    Card(
        modifier = modifier
            .fillMaxWidth()
//            .padding(vertical = 16.dp)
            .background(
                Color.Transparent, RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = 0.dp,
                    bottomEnd = 0.dp
                )
            ),

        //            .shadow(
        //                8.dp,
        //                RoundedCornerShape(16.dp),
        //            ),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(width = 1.82.dp, color = Color.White.copy(0.7f)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
        ) {
            // Background Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 20.dp,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomEnd = 16.dp,
                            bottomStart = 16.dp
                        ),
                        clip = true,
                        ambientColor = Color(0xFFFFFFFF),
                        spotColor = Color(0xFFFFFFFF)
                    )
            ) {
                if (exoPlayer != null) {
                    val player = exoPlayer
                    val context = LocalContext.current
                    val mediaItem = remember(event.image) {
                        MediaItem.fromUri(
                            event.image!!.toUri()
                        )
                    }

                    LaunchedEffect(event.image) {
                        player.setMediaItem(mediaItem)
                        player.prepare()
                        player.repeatMode = ExoPlayer.REPEAT_MODE_ALL
                        player.play()
                    }

                    AndroidView(
                        modifier = Modifier
                            .height(350.dp)
                            .fillMaxWidth()
                            .clip(
                                RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = 0.dp,
                                    bottomEnd = 0.dp
                                )
                            ),
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                this.player = player
                                useController = false
                                layoutParams = FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM

                            }
                        },
                    )
                } else {
                    AsyncImage(
                        model = event.image,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(350.dp)
                    )
                }
            }

            // Content laid out on top of the image
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = Color.Transparent),
                verticalArrangement = Arrangement.Bottom // Align content to the bottom
            ) {
                // Purple Banner
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                )
                {
                    Image(
                        painter = painterResource(id = R.drawable.bar),
                        contentDescription = "sd",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_price),
                            contentDescription = "Payment Offer",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pay only 50% to reserve your tickets",
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 12.sp,
                            fontFamily = uxum,
                            fontWeight = FontWeight.Normal
                        )
                    }

                }
                Column(modifier = Modifier.padding(16.dp)) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Event Details
                    Row() {
                        Column(modifier = Modifier.weight(0.9f)) {
                            Text(
                                text = event.dateString ?: "Thu 06 Nov - Sun 09 Nov",
                                color = Color.White,
                                fontFamily = clashDisplay,
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = event.title ?: "G.O.A.T India Tour - 2025",
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontFamily = clashDisplay,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    //                                    Text(
                                    //                                        text = "${event.artists} | ${event.location}",
                                    //                                        color = Color.White.copy(alpha = 0.8f),
                                    //                                        fontSize = 16.sp,
                                    //                                        fontFamily = uxum
                                    //                                    )
                                }

                            }
                        }
                        Column(modifier = Modifier.weight(0.1f)) {
                            IconButton(onClick = { }) {
                                Image(
                                    painter = painterResource(R.drawable.bookmark),
                                    contentDescription = "Bookmark",
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                }
            }
        }
    }
}
