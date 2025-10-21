package com.tgdemo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.tgdemo.helper.ZoomInWrapper
import com.tgdemo.model.Secrets
import com.tgdemo.model.Vips
import com.tgdemo.ui.theme.uxum

@Composable
fun SpecialSpot(vips: ArrayList<Vips>, secret: ArrayList<Secrets>) {
    AnimatedColumn(modifier = Modifier.padding(horizontal = 12.dp), delayBetweenItems = 200) {
        Spacer(Modifier.height(20.dp))
        ZoomInWrapper(delayMillis = 1000) {
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {

                SecretItem(
                    vips.firstOrNull()?.images?.firstOrNull(),
                    title = "Secret Spot",
                    modifier = Modifier.weight(0.5f)
                )

                Spacer(Modifier.width(10.dp))

                SecretItem(
                    secret.firstOrNull()?.images?.firstOrNull(),
                    title = "VIP Spot",
                    modifier = Modifier.weight(0.5f)
                )


            }
        }
    }
}

@Composable
fun SecretItem(image: String?, title: String = "Secret Spot", modifier: Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        AsyncImage(
            model = image,
            contentDescription = "",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .height(110.dp)
                .clip(RoundedCornerShape(10.dp))
        )
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            title,
            fontFamily = uxum,
            fontSize = 16.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

