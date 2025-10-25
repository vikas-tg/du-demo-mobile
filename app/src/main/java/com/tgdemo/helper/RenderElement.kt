package com.tgdemo.helper

import android.annotation.SuppressLint
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tgdemo.ui.AnimatedItem
import com.tgdemo.ui.theme.uxum
import ir.ehsannarmani.compose_charts.ColumnChart
import ir.ehsannarmani.compose_charts.models.BarProperties
import ir.ehsannarmani.compose_charts.models.Bars
import ir.ehsannarmani.compose_charts.models.DividerProperties
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.models.LabelProperties
import java.util.Locale


@Composable
fun parseColorOrNull(hex: String?): Color? =
    remember(hex) { runCatching { hex?.let { Color(android.graphics.Color.parseColor(it)) } }.getOrNull() }

@SuppressLint("UseKtx")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenderElement(
    element: UIElement,
    onAction: (String) -> Unit,
    inputValues: MutableMap<String, String> = mutableMapOf(),
    columnScope: ColumnScope? = null,
    rowScope: RowScope? = null,
) {
//    val scrollState = rememberScrollState() // Remember the scroll state
//    Log.e("TAG", "RenderElement: ${element} ")
    when (element) {
        is UIElement.Text -> {
            Text(
                text = element.value,
                color = element.color?.let { Color(android.graphics.Color.parseColor(it)) }
                    ?: Color.Unspecified,
                fontSize = element.fontSize?.sp ?: TextUnit.Unspecified,
                fontWeight = when (element.fontWeight?.lowercase()) {
                    "bold" -> FontWeight.Bold
                    "medium" -> FontWeight.Medium
                    else -> FontWeight.Normal
                },
                textAlign = when (element.textAlign?.lowercase()) {
                    "center" -> TextAlign.Center
                    "end" -> TextAlign.End
                    else -> TextAlign.Start
                },
                modifier = element.modifier?.toModifier() ?: Modifier
//                modifier = Modifier.fillMaxWidth()
            )
        }

        is UIElement.EmptyBox -> {
            Spacer(Modifier.height(0.dp))
        }

        is UIElement.TextField -> {
            var text by remember { mutableStateOf("") }
            inputValues[(element.valueKey ?: element.label) ?: ""] = text
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it; inputValues[(element.valueKey ?: element.label) ?: ""] = it
                },
                label = { Text((element.label) ?: "") },
                placeholder = { element.hint?.let { Text(it) } },
                visualTransformation = if (element.isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = when (element.keyboardType) {
                    "number" -> KeyboardOptions(keyboardType = KeyboardType.Number)
                    "email" -> KeyboardOptions(keyboardType = KeyboardType.Email)
                    else -> KeyboardOptions.Default
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }

        is UIElement.Button -> {
            Button(
                onClick = { element.action?.let(onAction) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = parseColorOrNull(element.color)
                        ?: MaterialTheme.colorScheme.primary
                ),
                enabled = element.enabled ?: true,
                modifier = (element.modifier?.toModifier() ?: Modifier).fillMaxWidth()
            ) {
                Text(
                    text = element.text,
                    color = parseColorOrNull(element.textColor) ?: Color.Unspecified,
                    fontSize = element.fontSize?.sp ?: TextUnit.Unspecified
                )
            }
        }


        is UIElement.Spacer -> {
            Spacer(
                modifier = Modifier
                    .height((element.height ?: 0f).dp)
                    .width((element.width ?: 0f).dp)
            )
        }

        is UIElement.Image -> {
            val shapeMod = when (element.shape?.lowercase(Locale.ROOT)) {
                "circle" -> Modifier.clip(CircleShape)
                "rounded" -> Modifier.clip(RoundedCornerShape((element.cornerRadius ?: 12f).dp))
                else -> Modifier
            }
            AsyncImage(
                model = element.url,
                contentDescription = element.contentDescription,
                contentScale = ContentScale.Crop,
                modifier = (element.modifier?.toModifier() ?: Modifier)
                    .width(
                        (element.width ?: 100f).dp
                    )
                    .height((element.height ?: 100f).dp)
                    .then(shapeMod)
            )
        }


        is UIElement.Checkbox -> {
            var checked by remember { mutableStateOf(element.checked) }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Checkbox(
                    checked = checked, onCheckedChange = {
                        checked = it
                        inputValues[element.valueKey ?: element.label] = it.toString()
                    })
                Text(element.label)
            }
        }

        is UIElement.Switch -> {
            var checked by remember { mutableStateOf(element.checked) }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(element.label, modifier = Modifier.weight(1f))
                Switch(
                    checked = checked, onCheckedChange = {
                        checked = it
                        inputValues[element.valueKey ?: element.label] = it.toString()
                    })
            }
        }

        /*is UIElement.Row -> {

            if (element.arrangement == null) {
                element.arrangement = element.horizontalArrangement
            }

            if (element.alignment == null) {
                element.alignment = element.verticalAlignment
            }

            Row(
                modifier = element.modifier?.toModifier() ?: Modifier,
                verticalAlignment = when (element.alignment?.lowercase()) {
                    "center" -> Alignment.CenterVertically
                    "bottom" -> Alignment.Bottom
                    else -> Alignment.Top
                },
                horizontalArrangement = when (element.arrangement?.lowercase()) {
                    "spacebetween" -> Arrangement.SpaceBetween
                    "spacearound" -> Arrangement.SpaceAround
                    "center" -> Arrangement.Center
                    else -> Arrangement.Start
                }
            ) {
                element.children.forEach {
                    RenderElement(it, onAction, inputValues)
                }
            }
        }

        is UIElement.Column -> {

            if (element.horizontalAlignment == null) {
                element.horizontalAlignment = element.alignment
            }

            if (element.verticalArrangement == null) {
                element.verticalArrangement = element.arrangement
            }

            Column(
                modifier = element.modifier?.toModifier() ?: Modifier,
                horizontalAlignment = when (element.horizontalAlignment?.lowercase()) {
                    "center" -> Alignment.CenterHorizontally
                    else -> Alignment.Start
                },
                verticalArrangement = when (element.verticalArrangement?.lowercase()) {
                    "center" -> Arrangement.Center
                    "spacebetween" -> Arrangement.SpaceBetween
                    else -> Arrangement.Top
                }
            ) {
                element.children.forEach {
                    RenderElement(it, onAction, inputValues)
                }
            }
        }*/

        is UIElement.Row -> {
            val vAlign =
                when ((element.alignment ?: element.verticalAlignment)?.lowercase(Locale.ROOT)) {
                    "center" -> Alignment.CenterVertically
                    "bottom" -> Alignment.Bottom
                    else -> Alignment.Top
                }
            val hArr = when ((element.arrangement ?: element.horizontalArrangement)?.lowercase(
                Locale.ROOT
            )) {
                "spacebetween" -> Arrangement.SpaceBetween
                "spacearound" -> Arrangement.SpaceAround
                "spacedby" -> Arrangement.spacedBy((element.spacing ?: 0).dp)
                "center" -> Arrangement.Center
                else -> Arrangement.Start
            }
            val modifier = if (element.modifier == null)
                Modifier
            else columnScope?.toModifier(element.modifier)
                ?: (rowScope?.toModifier(element.modifier) ?: element.modifier.toModifier())
            if (element.animation) {
                ZoomInWrapper(delayMillis = element.animationDelay ?: 0) {
                    Row(
                        modifier = modifier,
                        verticalAlignment = vAlign,
                        horizontalArrangement = hArr
                    ) {
                        element.children.forEach {
                            RenderElement(it, onAction, inputValues, rowScope = this)
                        }
                    }
                }
            } else {
                Row(
                    modifier = modifier,
                    verticalAlignment = vAlign,
                    horizontalArrangement = hArr
                ) {
                    element.children.forEach {
                        RenderElement(it, onAction, inputValues, rowScope = this)
                    }
                }
            }
        }

        is UIElement.Column -> {
            val hAlign =
                when ((element.horizontalAlignment ?: element.alignment)?.lowercase(Locale.ROOT)) {
                    "center" -> Alignment.CenterHorizontally
                    else -> Alignment.Start
                }
            val vArr = when ((element.verticalArrangement
                ?: element.arrangement)?.lowercase(Locale.ROOT)) {
                "center" -> Arrangement.Center
                "spacebetween" -> Arrangement.SpaceBetween
                else -> Arrangement.Top
            }
            val modifier = if (element.modifier == null)
                Modifier
            else columnScope?.toModifier(element.modifier)
                ?: (rowScope?.toModifier(element.modifier) ?: element.modifier.toModifier())

            if (element.animation) {
                ZoomInWrapper(delayMillis = element.animationDelay ?: 0) {
                    Column(
                        modifier = modifier,
                        horizontalAlignment = hAlign,
                        verticalArrangement = vArr
                    ) {
                        element.children.forEach { it ->
                            RenderElement(
                                it,
                                onAction,
                                inputValues,
                                columnScope = this
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = modifier,
                    horizontalAlignment = hAlign,
                    verticalArrangement = vArr
                ) {
                    element.children.forEach { it ->
                        RenderElement(
                            it,
                            onAction,
                            inputValues,
                            columnScope = this
                        )
                    }
                }
            }
        }


        /*is UIElement.Box -> {
            Box(
                contentAlignment = when (element.alignment?.lowercase()) {
                    "center" -> Alignment.Center
                    "bottomcenter" -> Alignment.BottomCenter
                    else -> Alignment.TopStart
                },
                modifier = element.modifier?.toModifier() ?: Modifier
            ) {
                element.children.forEach {
                    RenderElement(it, onAction, inputValues)
                }
            }
        }*/

        /* is UIElement.Card -> {
             AnimatedItem(index = Random(10).nextInt()) {
                 Card(
                     modifier = element.modifier?.toModifier() ?: Modifier,
                     elevation = CardDefaults.cardElevation(element.elevation?.dp ?: 2.dp),
                     shape = RoundedCornerShape((element.cornerRadius ?: 8f).dp),
                     colors = CardDefaults.cardColors(
                         containerColor = Color(
                             android.graphics.Color.parseColor(
                                 element.modifier?.backgroundColor ?: "#FFFFFF"
                             )
                         )
                     )

                 ) {
                     Column(modifier = Modifier.padding(8.dp)) {
                         element.children.forEach {
                             RenderElement(it, onAction, inputValues)
                         }
                     }
                 }
             }
         }*/

        is UIElement.Card -> {
            // Prefer element-level background if present; fall back to modifier.backgroundColor
            val containerColor = parseColorOrNull(element.backgroundColor) ?: parseColorOrNull(
                element.modifier?.backgroundColor
            ) ?: MaterialTheme.colorScheme.surface

            val borderStroke = runCatching {
                val c = parseColorOrNull(element.modifier?.borderColor)
                val w = element.modifier?.borderWidth
                if (c != null && w != null && w > 0) BorderStroke(w.dp, c) else null
            }.getOrNull()

            AnimatedItem(index = 1) {
                Card(
                    modifier = element.modifier?.toModifier() ?: Modifier,
                    elevation = CardDefaults.cardElevation(element.elevation?.dp ?: 0.dp),
                    shape = RoundedCornerShape((element.cornerRadius ?: 8f).dp),
                    border = borderStroke,
                    colors = CardDefaults.cardColors(containerColor = containerColor)
                ) {
                    Column(modifier = Modifier.padding((element.padding ?: 0f).dp)) {
                        element.children.forEach { RenderElement(it, onAction, inputValues) }
                    }
                }
            }
        }


        is UIElement.ListView -> {
            LazyColumn {
                items(element.items.size) { index ->
                    RenderElement(element.items[index], onAction, inputValues)
                }
            }
        }


        is UIElement.Progress -> {
            when (element.type.lowercase(Locale.ROOT)) {
                "linear" -> {
                    val p = (element.progress ?: 0f).coerceIn(0f, 1f)
                    LinearProgressIndicator(progress = p, modifier = Modifier.fillMaxWidth())
                }

                else -> {
                    val p = element.progress
                    if (p == null) CircularProgressIndicator(modifier = Modifier.size(48.dp))
                    else CircularProgressIndicator(
                        progress = { p.coerceIn(0f, 1f) },
                        modifier = Modifier.size(48.dp),
                        color = ProgressIndicatorDefaults.circularColor,
                        strokeWidth = ProgressIndicatorDefaults.CircularStrokeWidth,
                        trackColor = ProgressIndicatorDefaults.circularTrackColor,
                        strokeCap = ProgressIndicatorDefaults.CircularDeterminateStrokeCap,
                    )
                }
            }
        }

        is UIElement.HorizontalPager -> {
            val pageCount = element.children.size
            val pagerState = rememberPagerState(pageCount = { pageCount })

            if (element.animation) {
                ZoomInWrapper(delayMillis = element.animationDelay ?: 10) {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(
                            start = (element.contentPaddingStart ?: 0f).dp,
                            end = (element.contentPaddingEnd ?: 0f).dp
                        ),
                        pageSpacing = (element.pageSpacing ?: 0f).dp,
                        modifier = element.modifier?.toModifier() ?: Modifier
                    ) { page ->
                        RenderElement(element.children[page], onAction, inputValues)
                    }
                }
            } else {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(
                        start = (element.contentPaddingStart ?: 0f).dp,
                        end = (element.contentPaddingEnd ?: 0f).dp
                    ),
                    pageSpacing = (element.pageSpacing ?: 0f).dp,
                    modifier = element.modifier?.toModifier() ?: Modifier
                ) { page ->
                    RenderElement(element.children[page], onAction, inputValues)
                }
            }
        }


        /*is UIElement.Progress -> {
            when (element.type.lowercase()) {
                "linear" -> LinearProgressIndicator(
                    progress = element.progress ?: 0f, modifier = Modifier.fillMaxWidth()
                )

                else -> CircularProgressIndicator(
                    progress = 50f, modifier = Modifier.size(48.dp)
                )
            }
        }*/

        is UIElement.Divider -> {
            Divider(
                thickness = (element.thickness ?: 1f).dp,
                color = element.color?.let { Color(android.graphics.Color.parseColor(it)) }
                    ?: MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
        }

        is UIElement.Box -> {
            val bg = parseColorOrNull(element.backgroundColor)
                ?: parseColorOrNull(element.modifier?.backgroundColor)
            val shape = RoundedCornerShape((element.cornerRadius ?: 0f).dp)
            val base = element.modifier?.toModifier() ?: Modifier
            val withBg = if (bg != null) base
                .clip(shape)
                .background(bg) else base
            val withPad = withBg.padding((element.padding ?: 0f).dp)
            Box(
                modifier = withPad,
                contentAlignment = when (element.alignment?.lowercase()) {
                    "center" -> Alignment.Center
                    "bottomcenter" -> Alignment.BottomCenter
                    "bottomstart" -> Alignment.BottomStart
                    else -> Alignment.TopStart
                },
            ) {
                element.children.forEach {
                    RenderElement(it, onAction, inputValues)
                }
            }
        }


        /*is UIElement.Container -> {
            Box(
                modifier = element.modifier?.toModifier() ?: Modifier
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .background(
//                        element.backgroundColor?.let { Color(android.graphics.Color.parseColor(it)) }
//                            ?: Color.Transparent,
//                        shape = RoundedCornerShape((element.cornerRadius ?: 0f).dp)
//                    )
//                    .padding((element.padding ?: 0f).dp)
            ) {
                RenderElement(element.child, onAction, inputValues)
            }
        }*/

        is UIElement.StatCard -> {
            Card(
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                ), modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = element.title)
                    Text(text = element.value ?: "")
                    element.icon?.let {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = Color.Red
                        )
                    }
                }
            }
        }

        is UIElement.ColumnChart -> {
            // Convert UI model → chart library model
            val bars: List<Bars> = remember(element.data) {
                element.data.map { group ->
                    Bars(
                        label = group.label,
                        values = group.values.map { v ->
                            Bars.Data(
                                label = v.label,
                                value = v.value,
                                color = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF4C57CF),
                                        Color(0xFFC850C0),
                                        Color(0xFFFFCC70)
                                    )
                                )
                            )
                        }
                    )
                }
            }
            val barProps = BarProperties(
                cornerRadius = Bars.Data.Radius.Rectangle(
                    topRight = (element.barCornerRadius ?: 0f).dp,
                    topLeft = (element.barCornerRadius ?: 0f).dp
                ),
                spacing = (element.barSpacing ?: 0f).dp,
                thickness = (element.barThickness ?: 0f).dp
            )

            val animSpec = remember(element.animation) {
                if (element.animation?.type?.equals("spring", ignoreCase = true) == true) {
                    spring<Float>(
                        dampingRatio = mapDampingRatio(element.animation.dampingRatio),
                        stiffness = mapStiffness(element.animation.stiffness)
                    )
                } else {
                    spring<Float>(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (bars.isEmpty()) {
                    Text(
                        "No Data Available",
                        fontSize = 14.sp,
                        fontFamily = uxum,
                        color = Color.White,
                        modifier = Modifier.padding(12.dp)
                    )
                } else {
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
                        dividerProperties = DividerProperties(enabled = false),
                        maxValue = element.maxValue ?: 700.0,
                        data = bars,
                        barProperties = barProps,
                        animationSpec = animSpec
                    )
                }
            }
        }


        is UIElement.Screen -> {

            Box(
                modifier = Modifier

//                        .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {

                RenderElement(element.content, onAction, inputValues)

//                    RenderElement(element.content, onAction, inputValues)
            }
        }
    }

}


@Composable
private fun verticalGradientOrSolid(): Brush {
    return Brush.verticalGradient(
        colors = listOf(Color(0xFF4C57CF), Color(0xFFC850C0), Color(0xFFFFCC70))
    )
}

private fun mapDampingRatio(name: String?): Float = when (name?.lowercase(Locale.ROOT)) {
    "nobouncy" -> Spring.DampingRatioNoBouncy
    "lowbouncy" -> Spring.DampingRatioLowBouncy
    "mediumbouncy" -> Spring.DampingRatioMediumBouncy
    "highbouncy" -> Spring.DampingRatioHighBouncy
    else -> Spring.DampingRatioNoBouncy
}

private fun mapStiffness(name: String?): Float = when (name?.lowercase(Locale.ROOT)) {
    "verylow" -> Spring.StiffnessVeryLow
    "low" -> Spring.StiffnessLow
    "medium" -> Spring.StiffnessMedium
    "high" -> Spring.StiffnessHigh
    else -> Spring.StiffnessLow
}

