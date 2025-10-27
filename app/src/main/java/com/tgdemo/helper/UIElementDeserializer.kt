package com.tgdemo.helper


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.gson.JsonArray
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParseException
import com.tgdemo.model.BarGroup
import com.tgdemo.model.BarValue
import com.tgdemo.model.ChartAnimation
import java.lang.reflect.Type


/**
 * A custom [JsonDeserializer] for parsing a JSON representation into a tree of [UIElement] objects.
 *
 * This deserializer recursively parses a JSON structure, identifying UI components by a "type" field
 * and constructing the corresponding [UIElement] subclasses. It handles various components like
 * layouts (Column, Row), basic elements (Text, Button), and complex widgets (ColumnChart, HorizontalPager).
 *
 * It also includes helper functions to safely extract optional primitive values from a [JsonObject].
 */
class UIElementDeserializer : JsonDeserializer<UIElement> {


    private fun JsonObject.optString(name: String) =
        this[name]?.takeIf { !it.isJsonNull }?.asString

    private fun JsonObject.optBool(name: String) =
        this[name]?.takeIf { !it.isJsonNull }?.asBoolean

    private fun JsonObject.optFloat(name: String) =
        this[name]?.takeIf { !it.isJsonNull }?.asFloat

    private fun JsonObject.optDouble(name: String) =
        this[name]?.takeIf { !it.isJsonNull }?.asDouble

    private fun JsonObject.optModifier(context: JsonDeserializationContext): ModifierData? =
        this["modifier"]?.takeIf { it.isJsonObject }
            ?.let { context.deserialize(it, ModifierData::class.java) }

    override fun deserialize(
        json: JsonElement, typeOfT: Type?, context: JsonDeserializationContext,
    ): UIElement {

        if (json == null || !json.isJsonObject)
            throw JsonParseException("Invalid JSON: expected object")

        val obj = json.asJsonObject

        val type = obj["type"]?.asString ?: ""

        return when (type.lowercase()) {
            "Screen".lowercase() -> {
                val contentElement = obj["content"]
                val nestedElement = if (contentElement != null && !contentElement.isJsonNull)
                // ✅ Manually call deserialize recursively instead of Gson context
                    deserialize(contentElement, typeOfT, context)
                else null

                UIElement.Screen(
                    title = obj["name"]?.asString,
                    content = nestedElement ?: throw JsonParseException("Screen missing content")
                )
            }

            "card" -> {
                val contentElement = obj["content"]

                val childrenList = mutableListOf<UIElement>()
                if (contentElement != null) {
                    when {
                        contentElement.isJsonArray -> {
                            contentElement.asJsonArray.forEach {
                                childrenList.add(deserialize(it, typeOfT, context))
                            }
                        }

                        contentElement.isJsonObject -> {
                            childrenList.add(deserialize(contentElement, typeOfT, context))
                        }
                    }
                }
                UIElement.Card(
                    children = childrenList,
                    elevation = obj["elevation"]?.asFloat ?: 2f,
                    cornerRadius = obj["cornerRadius"]?.asFloat ?: 8f,
                    padding = obj["padding"]?.asFloat ?: 0f,
                    animation = obj["animation"]?.asBoolean ?: false,
                    animationDelay = obj["animationDelay"]?.asLong ?: 0,
                    modifier = obj["modifier"]?.takeIf { it.isJsonObject }?.let {
                        context.deserialize(it, ModifierData::class.java)
                    },
                    backgroundColor = obj["backgroundColor"]?.asString ?: "#FFFFFF",
                )
            }


            "Column".lowercase() -> {
                val childrenArray = obj["children"]?.asJsonArray
                val childrenList = mutableListOf<UIElement>()
                childrenArray?.forEach {
                    childrenList.add(deserialize(it, typeOfT, context))
                }

                UIElement.Column(
                    modifier = obj["modifier"]?.takeIf { it.isJsonObject }?.let {
                        context.deserialize(it, ModifierData::class.java)
                    },
                    animation = obj["animation"]?.asBoolean ?: false,
                    animationDelay = obj["animationDelay"]?.asLong ?: 0,
                    horizontalAlignment = obj["horizontalAlignment"]?.asString,
                    verticalArrangement = obj["verticalArrangement"]?.asString,
                    alignment = obj["alignment"]?.asString,
                    arrangement = obj["arrangement"]?.asString,
                    children = childrenList
                )
            }

            "horizontalpager" -> {
                val childrenArray = obj["children"]?.asJsonArray
                val childrenList = mutableListOf<UIElement>()
                childrenArray?.forEach {
                    childrenList.add(deserialize(it, typeOfT, context))
                }
                UIElement.HorizontalPager(
                    children = childrenList,
                    animation = obj["animation"]?.asBoolean ?: false,
                    animationDelay = obj["animationDelay"]?.asLong ?: 0,
                    pageSpacing = obj["pageSpacing"]?.asFloat,
                    contentPaddingStart = (obj["paddingStart"]?.asFloat ?: 0f),
                    contentPaddingEnd = (obj["paddingEnd"]?.asFloat ?: 0f),
                    modifier = obj["modifier"]?.takeIf { it.isJsonObject }?.let {
                        context.deserialize(it, ModifierData::class.java)
                    }
                )
            }


            "columnchart" -> {
                val groupsArray = obj["data"]?.asJsonArray ?: JsonArray()
                val groups = buildList {
                    for (g in groupsArray) {
                        val gObj = g.asJsonObject
                        val valsArr = gObj["values"]?.asJsonArray ?: JsonArray()
                        val values = buildList {
                            for (v in valsArr) {
                                val vObj = v.asJsonObject
                                val grad = vObj["colorGradient"]?.asJsonArray?.map { it.asString }
                                    ?: emptyList()
                                add(
                                    BarValue(
                                        label = vObj.optString("label") ?: "",
                                        value = vObj.optDouble("value") ?: 0.0,
                                        solidColor = vObj.optString("color")
                                            ?: vObj.optString("solidColor")
                                    )
                                )
                            }
                        }
                        add(
                            BarGroup(
                                label = gObj.optString("label") ?: "",
                                values = values
                            )
                        )
                    }
                }

                val animObj = obj["animation"]?.takeIf { it.isJsonObject }?.asJsonObject
                val animation = animObj?.let {
                    ChartAnimation(
                        type = it.optString("type"),
                        dampingRatio = it.optString("dampingRatio"),
                        stiffness = it.optString("stiffness")
                    )
                }

                UIElement.ColumnChart(
                    data = groups,
                    maxValue = obj.optDouble("maxValue"),
                    barCornerRadius = obj.optFloat("barCornerRadius"),
                    barSpacing = obj.optFloat("barSpacing"),
                    barThickness = obj.optFloat("barThickness"),
                    indicatorEnabled = obj.optBool("indicatorEnabled"),
                    labelHelperEnabled = obj.optBool("labelHelperEnabled"),
                    labelEnabled = obj.optBool("labelEnabled"),
                    labelColor = obj.optString("labelColor"),
                    labelRotation = obj.optFloat("labelRotation"),
                    dividerEnabled = obj.optBool("dividerEnabled"),
                    animation = animation,
                    modifier = obj.optModifier(context)
                )
            }


            "row".lowercase() -> {
                val childrenArray = obj["children"]?.asJsonArray
                val childrenList = mutableListOf<UIElement>()
                childrenArray?.forEach {
                    childrenList.add(deserialize(it, typeOfT, context))
                }

                UIElement.Row(
                    children = childrenList,
                    spacing = obj["spacing"]?.asInt,
                    alignment = obj["alignment"]?.asString,
                    verticalAlignment = obj["verticalAlignment"]?.asString,
                    arrangement = obj["arrangement"]?.asString,
                    horizontalArrangement = obj["horizontalArrangement"]?.asString,
                    padding = obj["padding"]?.asFloat,
                    modifier = obj["modifier"]?.takeIf { it.isJsonObject }?.let {
                        context.deserialize(it, ModifierData::class.java)
                    },
                    animation = obj["animation"]?.asBoolean ?: false,
                    animationDelay = obj["animationDelay"]?.asLong ?: 0,
                )
            }

            "listview".lowercase() -> {
                val itemsArray = obj["items"]?.asJsonArray
                val itemsList = mutableListOf<UIElement>()
                itemsArray?.forEach {
                    itemsList.add(deserialize(it, typeOfT, context))
                }

                UIElement.ListView(
                    items = itemsList,
                    modifier = obj["modifier"]?.takeIf { it.isJsonObject }?.let {
                        context.deserialize(it, ModifierData::class.java)
                    }
                )
            }

            "progress".lowercase() -> UIElement.Progress(
                type = obj["type"]?.asString ?: "circular",
                progress = obj["progress"]?.asFloat,
                modifier = obj["modifier"]?.takeIf { it.isJsonObject }?.let {
                    context.deserialize(it, ModifierData::class.java)
                }
            )

            "divider".lowercase() -> UIElement.Divider(
                thickness = obj["thickness"]?.asFloat,
                color = obj["color"]?.asString,
                modifier = obj["modifier"]?.takeIf { it.isJsonObject }?.let {
                    context.deserialize(it, ModifierData::class.java)
                }
            )

            "box".lowercase(), "container".lowercase() -> {
                val childrenArray = obj["children"]?.asJsonArray
                val childrenList = mutableListOf<UIElement>()
                childrenArray?.forEach {
                    childrenList.add(deserialize(it, typeOfT, context))
                }

                UIElement.Box(
                    children = childrenList,
                    backgroundColor = obj["backgroundColor"]?.asString,
                    padding = obj["padding"]?.asFloat,
                    alignment = obj["alignment"]?.asString,
                    cornerRadius = obj["cornerRadius"]?.asFloat,
                    modifier = obj["modifier"]?.takeIf { it.isJsonObject }?.let {
                        context.deserialize(it, ModifierData::class.java)
                    },
                )
            }


            "Text".lowercase() -> UIElement.Text(
                value = obj["text"]?.asString ?: "",
                fontSize = obj["fontSize"]?.asFloat,
                fontWeight = obj["fontWeight"]?.asString,
                color = obj["color"]?.asString,
                modifier = context.deserialize(obj["modifier"], ModifierData::class.java)
            )

            "TextField".lowercase() -> UIElement.TextField(
                label = obj["label"]?.asString,
                placeholder = obj["placeholder"]?.asString,
                keyboardType = obj["keyboardType"]?.asString,
                isPassword = obj["isPassword"]?.asBoolean ?: false,
                modifier = context.deserialize(obj["modifier"], ModifierData::class.java)
            )

            "Button".lowercase() -> UIElement.Button(
                text = obj["text"]?.asString ?: "",
                action = obj["onClick"]?.asString,
                backgroundColor = obj["backgroundColor"]?.asString,
                textColor = obj["textColor"]?.asString,
                modifier = context.deserialize(obj["modifier"], ModifierData::class.java)
            )

            "Image".lowercase() -> UIElement.Image(
                url = obj["url"]?.asString ?: "",
                contentDescription = obj["contentDescription"]?.asString,
                width = obj["width"]?.asFloat ?: 100f,
                height = obj["height"]?.asFloat ?: 100f,
                shape = obj["shape"]?.asString ?: "rectangle",
                modifier = obj["modifier"]?.takeIf { it.isJsonObject }?.let {
                    context.deserialize(it, ModifierData::class.java)
                },
                cornerRadius = (obj["cornerRadius"]?.asFloat ?: 10f)
            )

            "Checkbox".lowercase() -> UIElement.Checkbox(
                label = obj["label"]?.asString ?: "",
                checked = obj["checked"]?.asBoolean ?: false,
                valueKey = obj["valueKey"]?.asString,
                modifier = obj["modifier"]?.takeIf { it.isJsonObject }?.let {
                    context.deserialize(it, ModifierData::class.java)
                }
            )

            "Switch".lowercase() -> UIElement.Switch(
                label = obj["label"]?.asString ?: "",
                checked = obj["checked"]?.asBoolean ?: false,
                valueKey = obj["valueKey"]?.asString,
                modifier = obj["modifier"]?.takeIf { it.isJsonObject }?.let {
                    context.deserialize(it, ModifierData::class.java)
                }
            )


            "statCard".lowercase() -> UIElement.StatCard(
                title = obj["title"]?.asString ?: "",
                value = obj["title"]?.asString ?: "",
                icon = obj["label"]?.asString ?: "",
                modifier = obj["modifier"]?.takeIf { it.isJsonObject }?.let {
                    context.deserialize(it, ModifierData::class.java)
                }
            )

            "Spacer".lowercase() -> UIElement.Spacer(
                height = obj["height"]?.asFloat ?: 0f,
                width = obj["width"]?.asFloat ?: 0f,
                modifier = context.deserialize(obj["modifier"], ModifierData::class.java)
            )

            else -> UIElement.Text(value = "Unknown type: $type")
        }
    }


}

//fun ModifierData.toModifier(): Modifier {
//    var modifier = Modifier.padding() // ✅ note: this is a value, not the type
//    if (fillMaxSize == true) modifier = modifier.fillMaxSize()
//    if (fillMaxWidth == true) modifier = modifier.fillMaxWidth()
//    if (fillMaxHeight == true) modifier = modifier.fillMaxHeight()
////    padding?.let { modifier.padding(all =  (it?:4).dp) }
////    paddingBottom?.let { modifier = modifier.padding(bottom = it.dp) }
//    height?.let { modifier = modifier.height(it.dp) }
//    return modifier
//}


fun ModifierData.toModifier(): Modifier {
    var modifier = Modifier.padding()
    // --- Size ---
    if (fillMaxSize == true) modifier = modifier.fillMaxSize()
    if (fillMaxWidth == true) modifier = modifier.fillMaxWidth()
    if (fillMaxHeight == true) modifier = modifier.fillMaxHeight()

    if (borderColor != null && borderWidth != null) {
        modifier = Modifier.border(
            width = 1.dp,
            color = Color(android.graphics.Color.parseColor(borderColor)),
            shape = RoundedCornerShape(size = (borderRadius ?: 10).dp)
        )
    }

    width?.let { modifier = modifier.width(it.dp) }

    height?.let { modifier = modifier.height(it.dp) }

    // --- Padding ---
    val hasAnyPadding =
        listOfNotNull(
            padding,
            paddingStart,
            paddingEnd,
            paddingTop,
            paddingBottom,
            paddingVertical
        ).isNotEmpty()
    if (hasAnyPadding) {
        modifier = modifier.then(
            Modifier.padding(
                start = (paddingStart ?: padding ?: 0).dp,
                end = (paddingEnd ?: padding ?: 0).dp,
                top = (paddingTop ?: padding ?: paddingVertical ?: 0).dp,
                bottom = (paddingBottom ?: padding ?: paddingVertical ?: 0).dp
            )
        )
    }


    // --- Margin (simulated as extra padding for now) ---
    margin?.let { modifier = modifier.padding(it.dp) }

    // --- Background color + corner radius ---
    val color = backgroundColor?.takeIf { it.isNotBlank() }
        ?.let { Color(android.graphics.Color.parseColor(it)) }
    if (color != null) {
        cornerRadius?.let {
            modifier = modifier
                .clip(RoundedCornerShape(it.dp))
                .background(color)
        } ?: run {
            modifier = modifier.background(color)
        }
    }

    // --- Weight ---
//    weight?.let { modifier = modifier.weight(it) }

    // --- Alignment ---
//    align?.let {
//        modifier = when (it.lowercase()) {
//            "center" -> modifier.then(Modifier .align(Alignment.CenterHorizontally))
//            "start" -> modifier.then(Modifier.align(Alignment.Start))
//            "end" -> modifier.then(Modifier.align(Alignment.End))
//            "topcenter" -> modifier.then(Modifier.align(Alignment.TopCenter))
//            "bottomcenter" -> modifier.then(Modifier.align(Alignment.BottomCenter))
//            else -> modifier
//        }
//    }

    // --- Visibility ---
    if (visible == false) {
        modifier = modifier
            .height(0.dp)
            .width(0.dp)
    }

    return modifier
}

fun ColumnScope.toModifier(data: ModifierData): Modifier {
    var modifier = Modifier.padding() // ✅ note: this is a value, not the type

    // --- Size ---
    if (data.fillMaxSize == true) modifier = modifier.fillMaxSize()
    if (data.fillMaxWidth == true) modifier = modifier.fillMaxWidth()
    if (data.fillMaxHeight == true) modifier = modifier.fillMaxHeight()
    data.width?.let { modifier = modifier.width(it.dp) }
    data.height?.let { modifier = modifier.height(it.dp) }

    if (data.weight != null) {
        modifier = modifier.weight(data.weight)
    }

    if (data.borderColor != null && data.borderWidth != null) {
        modifier = Modifier.border(
            width = 1.dp,
            color = Color(android.graphics.Color.parseColor(data.borderColor)),
            shape = RoundedCornerShape(size = (data.borderRadius ?: 10).dp)
        )
    }

    // --- Padding ---
    data.apply {
        val hasAnyPadding =
            listOfNotNull(
                padding,
                paddingStart,
                paddingEnd,
                paddingTop,
                paddingBottom,
                paddingVertical
            ).isNotEmpty()
        if (hasAnyPadding) {
            modifier = modifier.then(
                Modifier.padding(
                    start = (paddingStart ?: padding ?: 0).dp,
                    end = (paddingEnd ?: padding ?: 0).dp,
                    top = (paddingTop ?: padding ?: paddingVertical ?: 0).dp,
                    bottom = (paddingBottom ?: padding ?: paddingVertical ?: 0).dp
                )
            )
        }
    }
    // --- Margin (simulated as extra padding for now) ---
    data.margin?.let { modifier = modifier.padding(it.dp) }

    // --- Background color + corner radius ---
    val color = data.backgroundColor?.takeIf { it.isNotBlank() }
        ?.let { Color(android.graphics.Color.parseColor(it)) }
    if (color != null) {
        data.cornerRadius?.let {
            modifier = modifier
                .clip(RoundedCornerShape(it.dp))
                .background(color)
        } ?: run {
            modifier = modifier.background(color)
        }
    }

    // --- Weight ---
//    weight?.let { modifier = modifier.weight(it) }

    // --- Alignment ---
//    align?.let {
//        modifier = when (it.lowercase()) {
//            "center" -> modifier.then(Modifier .align(Alignment.CenterHorizontally))
//            "start" -> modifier.then(Modifier.align(Alignment.Start))
//            "end" -> modifier.then(Modifier.align(Alignment.End))
//            "topcenter" -> modifier.then(Modifier.align(Alignment.TopCenter))
//            "bottomcenter" -> modifier.then(Modifier.align(Alignment.BottomCenter))
//            else -> modifier
//        }
//    }

    // --- Visibility ---
    if (data.visible == false) {
        modifier = modifier
            .height(0.dp)
            .width(0.dp)
    }

    return modifier
}

fun RowScope.toModifier(data: ModifierData): Modifier {
    var modifier = Modifier.padding() // ✅ note: this is a value, not the type

    // --- Size ---
    if (data.fillMaxSize == true) modifier = modifier.fillMaxSize()
    if (data.fillMaxWidth == true) modifier = modifier.fillMaxWidth()
    if (data.fillMaxHeight == true) modifier = modifier.fillMaxHeight()
    data.width?.let { modifier = modifier.width(it.dp) }
    data.height?.let { modifier = modifier.height(it.dp) }

    if (data.weight != null) {
        modifier = modifier.weight(data.weight)
    }
    if (data.borderColor != null && data.borderWidth != null) {
        modifier = Modifier.border(
            width = 1.dp,
            color = Color(android.graphics.Color.parseColor(data.borderColor)),
            shape = RoundedCornerShape(size = (data.borderRadius ?: 10).dp)
        )
    }

    // --- Padding ---
    data.apply {
        val hasAnyPadding =
            listOfNotNull(
                padding,
                paddingStart,
                paddingEnd,
                paddingTop,
                paddingBottom,
                paddingVertical
            ).isNotEmpty()
        if (hasAnyPadding) {
            modifier = modifier.then(
                Modifier.padding(
                    start = (paddingStart ?: padding ?: 0).dp,
                    end = (paddingEnd ?: padding ?: 0).dp,
                    top = (paddingTop ?: padding ?: paddingVertical ?: 0).dp,
                    bottom = (paddingBottom ?: padding ?: paddingVertical ?: 0).dp
                )
            )
        }
    }
    // --- Margin (simulated as extra padding for now) ---
    data.margin?.let { modifier = modifier.padding(it.dp) }

    if (data.borderColor != null && data.borderWidth != null) {
        modifier = Modifier.border(
            width = 1.dp,
            color = Color(android.graphics.Color.parseColor(data.borderColor)),
            shape = RoundedCornerShape(size = (data.borderRadius ?: 10).dp)
        )
    }

    // --- Background color + corner radius ---
    val color = data.backgroundColor?.takeIf { it.isNotBlank() }
        ?.let { Color(android.graphics.Color.parseColor(it)) }
    if (color != null) {
        data.cornerRadius?.let {
            modifier = modifier
                .clip(RoundedCornerShape(it.dp))
                .background(color)
        } ?: run {
            modifier = modifier.background(color)
        }
    }

    // --- Weight ---
//    weight?.let { modifier = modifier.weight(it) }

    // --- Alignment ---
//    align?.let {
//        modifier = when (it.lowercase()) {
//            "center" -> modifier.then(Modifier .align(Alignment.CenterHorizontally))
//            "start" -> modifier.then(Modifier.align(Alignment.Start))
//            "end" -> modifier.then(Modifier.align(Alignment.End))
//            "topcenter" -> modifier.then(Modifier.align(Alignment.TopCenter))
//            "bottomcenter" -> modifier.then(Modifier.align(Alignment.BottomCenter))
//            else -> modifier
//        }
//    }

    // --- Visibility ---
    if (data.visible == false) {
        modifier = modifier
            .height(0.dp)
            .width(0.dp)
    }

    return modifier
}


// Modifier structure
//data class ModifierData(
//    val fillMaxSize: Boolean? = false,
//    val fillMaxWidth: Boolean? = false,
//    val fillMaxHeight: Boolean? = false,
//    val padding: Int? = 0,
//    val paddingBottom: Int? = 0,
//    val height: Int? = null,
//)


data class ModifierData(
    val fillMaxSize: Boolean? = false,
    val fillMaxWidth: Boolean? = false,
    val fillMaxHeight: Boolean? = false,

    val width: Int? = null,
    val height: Int? = null,

    val padding: Int? = null,
    val paddingStart: Int? = null,
    val paddingVertical: Int? = null,
    val paddingEnd: Int? = null,
    val paddingTop: Int? = null,
    val paddingBottom: Int? = null,

    val margin: Int? = null, // optional: maps to extra padding for simplicity

    val backgroundColor: String? = null, // e.g. "#FF0000"
    val cornerRadius: Int? = null,

    val weight: Float? = null,
    val align: String? = null, // e.g. "center", "start", "end", "topCenter"
    val visible: Boolean? = true,
    val borderRadius: Int? = 10,
    val borderColor: String?,
    val borderWidth: Int? = 1,
)


data class PaddingValuesData(
    val start: Float? = null,
    val end: Float? = null,
)