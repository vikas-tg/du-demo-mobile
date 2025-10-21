package com.tgdemo.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tgdemo.ui.theme.uxum
import ir.ehsannarmani.compose_charts.ColumnChart
import ir.ehsannarmani.compose_charts.models.BarProperties
import ir.ehsannarmani.compose_charts.models.Bars
import ir.ehsannarmani.compose_charts.models.DividerProperties
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.models.LabelProperties


//@Preview(showBackground = true, backgroundColor = 0xfffff, widthDp = 400, heightDp = 700)
@Composable
fun BillingDashboardUI(modifier: Modifier = Modifier) {
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF4C57CF), Color(0xFFC850C0), Color(0xFFFFCC70))
    )
    Card(
        modifier = modifier
            .padding(12.dp)
            .fillMaxWidth(),
        border = BorderStroke(1.dp, Color.White),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.2f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Analytics",
                    fontSize = 18.sp,
                    fontFamily = uxum,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AsyncImage(
                        model = "https://ecommercemedia.s3.ap-south-1.amazonaws.com/Frame+1000004323.png",
                        contentDescription = "",
                        modifier = Modifier.size(20.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AsyncImage(
                            model = "https://ecommercemedia.s3.ap-south-1.amazonaws.com/fi_15092442.png",
                            contentDescription = ""
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("2025", fontSize = 12.sp, color = Color.White, fontFamily = uxum)
                    }
                    AsyncImage(
                        model = "https://ecommercemedia.s3.ap-south-1.amazonaws.com/Frame+1000004322.png",
                        contentDescription = "",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                "You have AED 0 of unbilled charges since your last bill cycle.",
                fontFamily = uxum,
                color = Color.White
            )

            ColumnChart(
                indicatorProperties = HorizontalIndicatorProperties(enabled = false),
                labelHelperProperties = LabelHelperProperties(enabled = false),
                labelProperties = LabelProperties(
                    enabled = true,
                    textStyle = TextStyle(color = Color.White, fontFamily = uxum),
                    rotation = LabelProperties.Rotation(degree = 0f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .padding(horizontal = 22.dp),
                maxValue = 100.0,
                dividerProperties = DividerProperties(enabled = false),

                data = remember {
                    listOf(
                        Bars(
                            label = "J",
                            values = listOf(
                                Bars.Data(
                                    label = "Jan", value = 0.0, color = gradientBrush
                                ),
                            ),
                        ),
                        Bars(
                            label = "F",
                            values = listOf(
                                Bars.Data(
                                    label = "Feb", value = 90.0, color = gradientBrush
                                ),
                            ),
                        ),
                        Bars(
                            label = "M",
                            values = listOf(
                                Bars.Data(
                                    label = "Mar", value = 0.0, color = gradientBrush
                                ),
                            ),
                        ),
                        Bars(
                            label = "A",
                            values = listOf(
                                Bars.Data(
                                    label = "Apr", value = 0.0, color = gradientBrush
                                ),
                            ),
                        ),
                        Bars(
                            label = "M",
                            values = listOf(
                                Bars.Data(
                                    label = "May", value = 0.0, color = gradientBrush
                                ),
                            ),
                        ),
                        Bars(
                            label = "J",
                            values = listOf(
                                Bars.Data(
                                    label = "Jun", value = 0.0, color = gradientBrush
                                ),
                            ),
                        ),
                        Bars(
                            label = "J",
                            values = listOf(
                                Bars.Data(
                                    label = "July", value = 0.0, color = gradientBrush
                                ),
                            ),
                        ),
                        Bars(
                            label = "A",
                            values = listOf(
                                Bars.Data(
                                    label = "Aug", value = 0.0, color = gradientBrush
                                ),
                            ),
                        ),
                        Bars(
                            label = "S",
                            values = listOf(
                                Bars.Data(
                                    label = "Sep", value = 0.0, color = gradientBrush
                                ),
                            ),
                        ),
                        Bars(
                            label = "O",
                            values = listOf(
                                Bars.Data(
                                    label = "Oct", value = 0.0, color = gradientBrush
                                ),
                            ),
                        ),
                        Bars(
                            label = "N",
                            values = listOf(
                                Bars.Data(
                                    label = "Nov", value = 0.0, color = gradientBrush
                                ),
                            ),
                        ),
                        Bars(
                            label = "D",
                            values = listOf(
                                Bars.Data(
                                    label = "Dec", value = 0.0, color = gradientBrush
                                ),
                            ),
                        ),
                    )
                },
                barProperties = BarProperties(

                    cornerRadius = Bars.Data.Radius.Rectangle(topRight = 6.dp, topLeft = 6.dp),
                    spacing = 3.dp,
                    thickness = 14.dp
                ),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow
                ),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.5f)
                        .border(
                            color = Color(0xFFffffff),
                            width = 1.dp,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clip(RoundedCornerShape(8.dp))
                        .background(color = Color(0x33FFFFFF))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            "Total Spending",
                            fontFamily = uxum,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Text(
                            "AED 2,300.25",
                            fontFamily = uxum,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(0.5f)
                        .border(
                            color = Color(0xFFffffff),
                            width = 1.dp,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clip(RoundedCornerShape(8.dp))
                        .background(color = Color(0x33FFFFFF))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            "Avg per month this year",
                            fontFamily = uxum,
                            maxLines = 1,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Text(
                            "AED 525.05",
                            fontFamily = uxum,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}