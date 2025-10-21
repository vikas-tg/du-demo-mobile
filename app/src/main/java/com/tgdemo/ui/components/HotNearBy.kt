package com.tgdemo.ui.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tgdemo.helper.ZoomInWrapper
import com.tgdemo.model.TopSpots
import com.tgdemo.ui.theme.uxum

@Composable
fun HotNearBy(topSpots: ArrayList<TopSpots>, modifier: Modifier = Modifier) {

    val pagerState = rememberPagerState(pageCount = { topSpots.size })



    AnimatedColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp), delayBetweenItems = 200

    ) {
        Text(
            "Hot Near By",
            fontSize = 18.sp,
            fontFamily = uxum,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        ZoomInWrapper {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(start = 0.dp, end = 64.dp),
                pageSpacing = 14.dp,
                modifier = Modifier.fillMaxSize()
            ) { page ->

                NearByItem(topSpots[page])

            }
        }
    }
}

@Composable
fun NearByItem(spots: TopSpots) {
    Box(
        modifier = Modifier
//            .background(
//                color = Color.White.copy(alpha = 0.2f)
//            )
            .fillMaxWidth()
            .height(350.dp)
            .clip(shape = RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.BottomStart

    ) {
        Log.e("TAG", "NearByItem: ${spots.images.first()}")
        AsyncImage(
            model = spots.images.first(),
            contentDescription = spots.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .clip(shape = RoundedCornerShape(10.dp))
                .border(width = 1.dp, color = Color.White, shape = RoundedCornerShape(10.dp))

        )
        Column(
            modifier = Modifier.background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent, Color.Black
                    )
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, bottom = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = "",
                    tint = Color.White,
                )
                Text(
                    spots.dateString ?: "Fri 17 Oct - Sun 26 Oct",
                    fontSize = 16.sp,
                    fontFamily = uxum,
                    fontWeight = FontWeight.Normal,
                    color = Color.White,
                    modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                )
            }
            Text(
                spots.title ?: "Slava’s Snowshow at New Covent Garden",
                fontSize = 19.sp,
                fontFamily = uxum,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
            )
        }

    }
}