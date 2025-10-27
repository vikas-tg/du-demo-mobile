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
import androidx.compose.material3.HorizontalDivider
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


/**
 * A composable function that safely parses a hex color string into a Jetpack Compose [Color].
 * It remembers the result to avoid re-parsing on recomposition if the hex string hasn't changed.
 *
 * @param hex The hex color string to parse (e.g., "#FFFFFF"). Can be null.
 * @return A [Color] object if parsing is successful, or `null` if the hex string is null or invalid.
 */
@Composable
fun parseColorOrNull(hex: String?): Color? =
    remember(hex) { runCatching { hex?.let { Color(android.graphics.Color.parseColor(it)) } }.getOrNull() }

/**
 * Recursively renders a tree of [UIElement] objects into Jetpack Compose UI.
 * This function acts as a dispatcher, calling the appropriate composable for each element type.
 *
 * @param element The [UIElement] to render.
 * @param onAction A callback function to be invoked when an action (like a button click) occurs. The string parameter is the action identifier.
 * @param inputValues A mutable map to store the current values of input elements like [UIElement.TextField],
 *                    [UIElement.Checkbox], and [UIElement.Switch]. The key is the `valueKey` or `label` of the element.
 * @param columnScope The [ColumnScope] of the parent if the element is being rendered inside a [UIElement.Column]. Used for applying modifiers like `weight`.
 * @param rowScope The [RowScope] of the parent if the element is being rendered inside a [UIElement.Row]. Used for applying modifiers like `weight`.
 */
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
        /**
         * Renders a `Text` composable.
         * Parses properties like color, font size, weight, and text alignment from the [UIElement.Text] model.
         */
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

        /**
         * Renders a `Spacer` with zero height. This can be used as a placeholder
         * or a no-op element in a layout.
         */
        is UIElement.EmptyBox -> {
            Spacer(Modifier.height(0.dp))
        }

        /**
         * Renders an `OutlinedTextField`.
         * It manages its own state and updates the `inputValues` map on value change.
         * The key in the map is derived from `valueKey` or `label`.
         * It supports password masking and different keyboard types (`number`, `email`).
         */
        is UIElement.TextField -> {
            // State for the text field's current value.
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

        /**
         * Renders a `Button` composable.
         * It triggers the provided `onAction` callback with the button's `action` string.
         * The button's colors, enabled state, and text properties are parsed from the [UIElement.Button] model.
         * It defaults to the primary theme color if the specified color is invalid.
         * The button fills the maximum available width by default.
         */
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

        /**
         * Renders a `Spacer` composable.
         * The height and width are determined by the properties of the [UIElement.Spacer] model.
         * If height or width is not provided, it defaults to 0.dp.
         */
        is UIElement.Spacer -> {
            Spacer(
                modifier = Modifier
                    .height((element.height ?: 0f).dp)
                    .width((element.width ?: 0f).dp)
            )
        }

        /**
         * Renders an `AsyncImage` for displaying an image from a URL.
         * It uses the Coil library for asynchronous image loading.
         * Supports different shapes like "circle" and "rounded" corners.
         * The size (width and height) and shape properties are configured from the [UIElement.Image] model.
         * It applies a default size of 100x100 dp if not specified.
         * The content scale is set to `Crop` to fill the bounds.
         */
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


        /**
         * Renders a `Checkbox` with a `Text` label in a `Row`.
         * It manages its own checked state, initialized with the `checked` property from the model.
         * When the state changes, it updates the `inputValues` map using the `valueKey` or `label` as the key.
         */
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

        /**
         * Renders a `Switch` with a `Text` label in a `Row`.
         * The label takes up remaining space, pushing the switch to the end.
         * It manages its own checked state, initialized with the `checked` property from the model.
         * When the state changes, it updates the `inputValues` map using the `valueKey` or `label` as the key.
         */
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

        /**
         * Renders a `Row` composable, arranging its children horizontally.
         * It parses properties for vertical alignment (`alignment`, `verticalAlignment`) and
         * horizontal arrangement (`arrangement`, `horizontalArrangement`).
         * Supported alignments: "center", "bottom", "top" (default).
         * Supported arrangements: "spacebetween", "spacearound", "spacedby", "center", "start" (default).
         * It recursively calls `RenderElement` for each child, passing down the `RowScope`.
         * Optionally wraps the `Row` in a `ZoomInWrapper` if `animation` is true.
         */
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

        /**
         * Renders a `Column` composable, arranging its children vertically.
         * It parses properties for horizontal alignment (`alignment`, `horizontalAlignment`) and
         * vertical arrangement (`arrangement`, `verticalArrangement`).
         * Supported alignments: "center", "start" (default).
         * Supported arrangements: "center", "spacebetween", "top" (default).
         * It recursively calls `RenderElement` for each child, passing down the `ColumnScope`.
         * Optionally wraps the `Column` in a `ZoomInWrapper` if `animation` is true.
         */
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

        /**
         * Renders a `Card` composable, providing a material design surface for content.
         * The container color is determined by `backgroundColor` on the element itself,
         * falling back to the modifier's `backgroundColor`, and finally to the theme's surface color.
         * It supports elevation, corner radius, and border properties.
         * The card's content is rendered recursively inside a padded `Column`.
         * It is wrapped in an `AnimatedItem` for a fade-in effect.
         */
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

        /**
         * Renders a `LazyColumn`, which is a vertically scrolling list that only composes and lays out
         * the currently visible items.
         * It iterates through the `items` list of the [UIElement.ListView] model and recursively calls
         * `RenderElement` for each item.
         */
        is UIElement.ListView -> {
            LazyColumn {
                items(element.items.size) { index ->
                    RenderElement(element.items[index], onAction, inputValues)
                }
            }
        }

        /**
         * Renders a progress indicator.
         * If `type` is "linear", it renders a `LinearProgressIndicator` with a determinate progress value.
         * Otherwise, it defaults to a `CircularProgressIndicator`.
         * If a `progress` value is provided, it's a determinate circular indicator; otherwise, it's an indeterminate one.
         */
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

        /**
         * Renders a `HorizontalPager`, allowing users to swipe left and right through a series of pages.
         * The pages are the `children` of the [UIElement.HorizontalPager] model.
         * It supports content padding and page spacing.
         * If `animation` is true, the pager is wrapped in a `ZoomInWrapper` for a simple entrance animation.
         * It recursively calls `RenderElement` to display the content of the current page.
         */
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

        /**
         * Renders a `HorizontalDivider`.
         * The thickness and color can be customized via the [UIElement.Divider] model.
         * Defaults to a 1dp thickness and a semi-transparent version of the on-surface color.
         */
        is UIElement.Divider -> {
            HorizontalDivider(
                thickness = (element.thickness ?: 1f).dp,
                color = element.color?.let { Color(android.graphics.Color.parseColor(it)) }
                    ?: MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
        }

        /**
         * Renders a `Box` composable, a layout that places its children on top of each other.
         * The background color can be specified on the element itself or its modifier.
         * It supports `cornerRadius`, `padding`, and content `alignment`.
         * The `alignment` property controls where the children are positioned within the box.
         * Supported alignments: "center", "bottomcenter", "bottomstart", and "topstart" (default).
         */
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

        /**
         * Renders a `ColumnChart` using the `compose-charts` library.
         * It converts the `UIElement.ColumnChart` data model into the `Bars` model required by the library.
         *
         * - **Data Mapping**: Maps `element.data` to a list of `Bars`, setting up labels, values, and a default vertical gradient color for each bar.
         * - **Bar Properties**: Configures bar properties like corner radius, spacing, and thickness from the element model.
         * - **Animation**: Sets up a `spring` animation. It can be customized with `dampingRatio` and `stiffness` from `element.animation`. If no animation is specified or the type is not "spring", it uses default "no bouncy" and "low stiffness" spring values.
         * - **Empty State**: Displays a "No Data Available" text if the chart data is empty.
         * - **Chart Configuration**: Disables indicators, label helpers, and dividers for a clean look. Enables labels at the bottom of the chart.
         * - **Layout**: The chart is given a fixed height of 260.dp and fills the available width with horizontal padding.
         */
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

        /**
         * Renders a full-screen container (`Box`).
         * It acts as the root of a UI hierarchy defined within its `content` property.
         * It recursively calls `RenderElement` to render the content of the screen.
         * Currently, it does not apply any specific padding or modifiers, serving as a basic container.
         */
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

