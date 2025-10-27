package com.tgdemo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tgdemo.R
import com.tgdemo.model.CurrentPlanDetails
import com.tgdemo.ui.AnimatedItem
import com.tgdemo.ui.theme.uxum


/**
 * A composable that displays the usage summary for the current plan.
 * It shows two cards: one for data usage and one for voice usage.
 *
 * @param currentPlan The details of the current plan, including usage data.
 */
@Composable
fun UsageSummaryUI(currentPlan: CurrentPlanDetails) {
    AnimatedItem(0) {
        Column(
            modifier = Modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            AnimatedItem(index = 1) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    Text(
                        text = "Plan Usage",
                        color = Color.White,
                        fontFamily = uxum,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            Box(modifier = Modifier.height(20.dp))

            AnimatedItem(5) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Data Card
                    val bal = (currentPlan.currentPlan?.data ?: 1.0) - (currentPlan.dataUsed ?: 1.0)
                    val finalBal = "%.1f".format(bal)

                    val dataBal = ((currentPlan.dataUsed ?: 0.0) / (currentPlan.currentPlan?.data
                        ?: 1.0)) * 1
                    val voiceBal =
                        ((currentPlan.minutesUsed ?: 0.0f) / (currentPlan.currentPlan?.minutes
                            ?: 1.0f)) * 1


                    UsageCard(
                        title = "Data",
                        used = "${finalBal} GB",
                        total = "${currentPlan.currentPlan?.data ?: 1} GB",
                        Modifier.weight(1f),
                        dataBal,
                        voiceBal
                    )

                    // Voice Card
                    UsageCard(
                        title = "Voice",
                        used = "${((currentPlan.currentPlan?.minutes ?: 100f) - (currentPlan.minutesUsed ?: 100f))} min",
                        total = "${currentPlan.currentPlan?.minutes ?: 100} min",
                        Modifier.weight(1f),
                        dataBal,
                        voiceBal
                    )

                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            /*AnimatedItem(7) {
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { *//* TODO: handle click *//* },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    border = BorderStroke(1.dp, Color.White),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    )
                ) {
                    AnimatedItem(1) {
                        Text("View Extra Charges", fontFamily = clashDisplay, color = Color.White)
                    }
                }
            }*/

        }
    }
}

@Composable
fun UsageCard(
    title: String,
    used: String,
    total: String,
    modifier: Modifier,
    dataVal: Double,
    voiceData: Float,
) {
    val gradientBrush = Brush.horizontalGradient(
        colors = listOf(Color(0xFFFFBDFB), Color(0xFFC850C0))
    )

    Card(
        modifier = modifier.height(160.dp),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(width = 1.dp, color = Color.White),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Image(
                    painter = painterResource(if (title == "Data") R.drawable.ic_network else R.drawable.ic_phone),
                    contentDescription = "Clear text"
                )
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    tint = Color.White,
                    contentDescription = "Clear text"
                )


            }
            Spacer(Modifier.height(5.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                fontFamily = uxum,
                fontWeight = FontWeight.Normal
            )
            Text(
                text = used,
                color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                fontFamily = uxum,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Left of $total", color = Color.White, fontSize = 13.sp, fontFamily = uxum,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = Color.White.copy(alpha = 0.24f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(
                            (if (title == "Data") dataVal.toFloat() else voiceData.toFloat())
                        )
                        .fillMaxHeight()
                        .background(gradientBrush, shape = CircleShape)
                )
            }
        }
    }
}
