package com.tgdemo.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tgdemo.R
import com.tgdemo.model.Plan
import com.tgdemo.ui.AnimatedItem
import com.tgdemo.ui.theme.blue
import com.tgdemo.ui.theme.pink
import com.tgdemo.ui.theme.uxum
import com.tgdemo.ui.theme.yellow

/**
 * A composable function that displays a horizontal list of plans.
 *
 * @param planList The list of [Plan] objects to display.
 * @param title The title for the list section.
 * @param modifier The modifier to be applied to the component.
 */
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
            Text(
                text = title, fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White, fontFamily = uxum,
                modifier = Modifier.padding(vertical = 16.dp)
            )
            Image(painter = painterResource(R.drawable.ic_price), contentDescription = "")
        }
        LazyRow(horizontalArrangement = Arrangement.Start, modifier = Modifier.fillMaxWidth()) {
            items(planList.size) { index ->
                Box(modifier = Modifier.padding(end = 10.dp)) {
                    AnimatedItem(index + 1) {
                        PlanItem(planList[index])
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))

    }

}

/**
 * A composable function that displays a single plan item card.
 *
 * @param plan The [Plan] object to display.
 */
@Composable
fun PlanItem(plan: Plan) {
    AnimatedColumn(
        delayBetweenItems = 200,
        modifier = Modifier
            .width(300.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, Color.White, shape = RoundedCornerShape(8.dp))
            .background(color = Color.White.copy(alpha = 0.2f)),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .background(brush = Brush.linearGradient(colors = listOf(blue, pink, yellow)))
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                Text(
                    text = plan.name ?: "SuperNova",
                    color = Color.White,
                    fontFamily = uxum,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(12.dp))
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