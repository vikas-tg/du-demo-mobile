package com.tgdemo.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tgdemo.R
import com.tgdemo.model.Plan
import com.tgdemo.ui.theme.uxum

//@Preview(
//    showBackground = true,
//    name = "Plans List Preview",
//    widthDp = 360,
//    heightDp = 640,
//    backgroundColor = 0xff0000
//)
@Composable
fun PlansListUI(planList: ArrayList<Plan>, title: String, modifier: Modifier = Modifier) {

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.padding(start = 12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, color = Color.White, fontFamily = uxum)
            Image(painter = painterResource(R.drawable.ic_price), contentDescription = "")
        }
        LazyRow() {
            items(planList.size) { index ->
                Box(modifier = Modifier.padding(end = 10.dp)) {
                    PlanItem(planList[index])
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {},
            // Set the content padding to zero, we will handle padding on the Text itself
            contentPadding = PaddingValues(0.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent // Make the button's own background transparent
            ),
            modifier = modifier
                .fillMaxWidth()
                .padding(end = 12.dp)
                // The border modifier is the key here!
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF4C57CF),
                            Color(0xFFC850C0),
                            Color(0xFFFFCC70)
                        )
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                .clip(RoundedCornerShape(12.dp)) // Clip the content to the shape
        ) {
            // This is the inner background of the button
            Text(
                text = "View More Plans",
                color = Color.White,
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            )
        }
    }

}

@Composable
fun PlanItem(plan: Plan) {
    Column(
        modifier = Modifier
            .width(200.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, Color.White, shape = RoundedCornerShape(8.dp))
            .background(color = Color.White.copy(alpha = 0.2f))
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.height(30.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.bar),
                contentDescription = "",
                contentScale = ContentScale.FillBounds
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = plan.name ?: "SuperNova",
                    color = Color.White,
                    fontFamily = uxum,
                    fontWeight = FontWeight.Bold,
                )
                Image(painter = painterResource(R.drawable.ic_rocket), contentDescription = "")
            }
        }
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = plan.description ?: "", color = Color.White,
                fontFamily = uxum,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp
            )
            Text(
                text = "${plan.duration ?: 28} Days", color = Color.White,
                fontFamily = uxum,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "AED ${plan.price ?: 100}", color = Color.White,
                    fontFamily = uxum,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "",
                    tint = Color.White
                )
            }
        }

    }
}