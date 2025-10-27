package com.tgdemo.ui.components

import android.icu.text.DecimalFormat
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tgdemo.model.CurrentPlanDetails
import com.tgdemo.model.Usage
import com.tgdemo.ui.AnimatedItem
import com.tgdemo.ui.theme.uxum

/**
 * A composable that displays a card with a summary of the current plan and a detailed list of usages.
 *
 * @param usageList A list of [Usage] objects, each representing a specific type of usage (e.g., data, calls).
 * @param currentPlan An optional [CurrentPlanDetails] object containing information about the user's current plan.
 * @param modifier The modifier to be applied to the component.
 */
@Composable
fun UsageCard(
    usageList: List<Usage>,
    currentPlan: CurrentPlanDetails?,
    modifier: Modifier = Modifier,
) {
    AnimatedColumn(delayBetweenItems = 200, modifier = modifier.padding(horizontal = 12.dp)) {
        if (currentPlan != null)
            UsageSummaryUI(currentPlan)
        AnimatedItem(index = 10) {
            Text(
                "Usage Details",
                fontSize = 18.sp,
                fontFamily = uxum,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
        AnimatedItem(index = 10) {
            Card(
                modifier = modifier
                    .fillMaxWidth()
                    .heightIn(max = 350.dp),
                border = BorderStroke(1.dp, Color.White),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.2f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                LazyColumn(userScrollEnabled = false, modifier = Modifier.fillMaxWidth()) {
                    items(usageList.size) { index ->

                        AnimatedItem(index) {
                            UsageCard(usageList[index], currentPlan?.currentPlan?.data ?: 30.0)
                        }
                    }
                }
            }

        }
    }
}


/**
 * A composable that displays a single usage item (e.g., Data, Calls) with a progress bar.
 * It shows the amount used against the total available amount.
 *
 * @param usage The [Usage] object containing details about the specific usage type.
 * @param total The total amount available for this usage type (e.g., total data in GB).
 */
@Composable
fun UsageCard(
    usage: Usage,
    total: Double,
) {

    val progress = ((usage.used ?: 0.0) / total) * 10

    Log.e("TAG", "UsageCard:  ${progress}")

    val gradientBrush = Brush.horizontalGradient(
        colors = listOf(Color(0xFF4C57CF), Color(0xFFC850C0), Color(0xFFFFCC70))
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AsyncImage(
                model = usage.icon
                    ?: "https://ecommercemedia.s3.ap-south-1.amazonaws.com/Attachments/1760707154645.png",
                contentScale = ContentScale.Crop,
                contentDescription = usage.name,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))

            // 🌐 Internet Icon
            Column {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(7f)) {
                        Text(
                            text = usage.name ?: "Internet",
                            color = Color.White,
                            fontFamily = uxum,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${
                                    DecimalFormat(
                                        "#.0",
                                    ).format(
                                        (usage.used ?: 5.0)
                                    )
                                } GB Available",
                                color = Color.White,
                                fontFamily = uxum,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = " / ${total} GB",
                                color = Color.White,
                                fontFamily = uxum,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))


                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        // 1. Draw the background track
                        .background(Color.LightGray.copy(alpha = 0.3f), shape = CircleShape)
                ) {
                    // 2. Draw the progress indicator on top
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(
                                (progress / 10).toFloat()
                            ) // Control width by progress
                            .fillMaxHeight()
                            .background(gradientBrush, shape = CircleShape)
                    )
                }
            }


        }
    }
}
