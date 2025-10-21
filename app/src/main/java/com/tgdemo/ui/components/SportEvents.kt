package com.tgdemo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tgdemo.model.Sports
import com.tgdemo.ui.theme.uxum

@Composable
fun SportEvents(sports: ArrayList<Sports>, modifier: Modifier = Modifier) {

    val pagerState = rememberPagerState(pageCount = { sports.size })
    AnimatedColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp), delayBetweenItems = 200

    ) {
        Text(
            "Sport Events",
            fontSize = 18.sp,
            fontFamily = uxum,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(start = 0.dp, end = 64.dp),
            pageSpacing = 15.dp,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            SportEventsItem(sports[page])
        }
    }
}

@Composable
private fun SportEventsItem(sports: Sports) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape = RoundedCornerShape(15.dp))
            .background(
                color = Color.White.copy(alpha = 0.2f)
            )
            .border(
                width = 1.dp,
                color = Color.White,
                shape = RoundedCornerShape(size = 15.dp)
            ),

        ) {
        AsyncImage(
            model = sports.image,
            contentDescription = "",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .height(150.dp)
                .clip(shape = RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp))

        )
        Column(
            modifier = Modifier.background(color = Color.White.copy(alpha = 0.2f))
        ) {
            Spacer(Modifier.height(10.dp))
            Text(
                sports.title ?: "Slava’s Snowshow at New Covent Garden",
                fontSize = 19.sp,
                fontFamily = uxum,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .padding(start = 12.dp, bottom = 8.dp)
            )
            Row(
                modifier = Modifier
                    .padding(start = 12.dp, bottom = 4.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = "",
                    tint = Color.White,
                )
                Text(
                    sports.dateString ?: "Fri 17 Oct - Sun 26 Oct",
                    fontSize = 16.sp,
                    fontFamily = uxum,
                    fontWeight = FontWeight.Normal,
                    color = Color.White,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
        }

    }
}