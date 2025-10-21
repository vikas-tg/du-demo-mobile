package com.tgdemo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tgdemo.R
import com.tgdemo.ui.theme.clashDisplay
import com.tgdemo.ui.theme.primaryColor
import com.tgdemo.ui.theme.uxum

@Composable
fun UsageSummaryUI() {
    _root_ide_package_.com.tgdemo.ui.AnimatedItem(0) {
        Column(
            modifier = Modifier
                .defaultMinSize(minHeight = 300.dp)
//                .background(Color(0xFFF9F9F9))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            _root_ide_package_.com.tgdemo.ui.AnimatedItem(index = 1) {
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

            _root_ide_package_.com.tgdemo.ui.AnimatedItem(5) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Data Card

                    UsageCard(
                        title = "Data", used = "49 GB", total = "55 GB", Modifier.weight(1f)
                    )


                    // Voice Card

                    UsageCard(
                        title = "Voice", used = "404 min", total = "499 min", Modifier.weight(1f)
                    )

                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            _root_ide_package_.com.tgdemo.ui.AnimatedItem(7) {
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { /* TODO: handle click */ },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    border = BorderStroke(1.dp, Color.White),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    )
                ) {
                    _root_ide_package_.com.tgdemo.ui.AnimatedItem(1) {
                        Text("View Extra Charges", fontFamily = clashDisplay, color = Color.White)
                    }
                }
            }

        }
    }
}

@Composable
fun UsageCard(title: String, used: String, total: String, modifier: Modifier) {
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
            LinearProgressIndicator(
                gapSize = 0.dp,
                progress = { if (title == "Data") 0.89f else 0.8096f },
                drawStopIndicator = {},
                strokeCap = StrokeCap.Square,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = primaryColor, // progress color
                trackColor = MaterialTheme.colorScheme.surfaceVariant // background
            )
        }
    }
}
