package com.tgdemo.helper

import androidx.compose.ui.unit.Dp
import com.tgdemo.model.BarGroup
import com.tgdemo.model.ChartAnimation


//import com.tgUI.datamodel.ModifierData

sealed class UIElement {

    // 🔹 Basic text
    data class Text(
        val value: String,
        val color: String? = null,
        val fontSize: Float? = null,
        val modifier: ModifierData? = null,
        val fontWeight: String? = null, // e.g., "bold", "medium"
        val textAlign: String? = null, // e.g., "center", "start"
    ) : UIElement()

    data class EmptyBox(
        val value: String,
    ) : UIElement()

    // 🔹 Input field
    data class TextField(
        val label: String? = null,
        val placeholder: String? = null,
        val hint: String? = null,
        val isPassword: Boolean = false,
        val modifier: ModifierData? = null,
        val keyboardType: String? = null, // e.g., "number", "email"
        val valueKey: String? = null, // key to store input
    ) : UIElement()

    // 🔹 Button
    data class Button(
        val text: String,
        val action: String? = null,
        val color: String? = null,
        val fontSize: Int? = null,
        val backgroundColor: String? = null,
        val textColor: String? = null,
        val modifier: ModifierData? = null,
        val enabled: Boolean = true,
    ) : UIElement()

    // 🔹 Image
    data class Image(
        val url: String,
        val contentDescription: String? = null,
        val width: Float? = null,
        val height: Float? = null,
        val modifier: ModifierData? = null,
        val shape: String? = null,
        val cornerRadius: Float?, // e.g., "circle", "rounded"
    ) : UIElement()

    // 🔹 Spacer
    data class Spacer(
        val height: Float? = null,
        val width: Float? = null,
        val modifier: ModifierData? = null,
    ) : UIElement()

    // 🔹 Checkbox / Switch
    data class Checkbox(
        val label: String,
        val checked: Boolean = false,
        val modifier: ModifierData? = null,
        val valueKey: String? = null,
    ) : UIElement()

    data class Switch(
        val label: String,
        val checked: Boolean = false,
        val valueKey: String? = null,
        val modifier: ModifierData? = null,
    ) : UIElement()

    // 🔹 Row / Column / Box
    data class Column(
        val children: List<UIElement>,
        var horizontalAlignment: String? = null,
        var verticalArrangement: String? = null,
        var alignment: String? = null,
        val animation: Boolean = false,
        val animationDelay: Long? = null,
        var arrangement: String? = null,
        val padding: Float? = null,
        val modifier: ModifierData? = null,
    ) : UIElement()

    data class Row(
        val children: List<UIElement>,
        var alignment: String? = null,
        val verticalAlignment: String? = null,
        var arrangement: String? = null,
        val horizontalArrangement: String? = null,
        val padding: Float? = null,
        val modifier: ModifierData? = null,
        val animation: Boolean = false,
        val animationDelay: Long? = null,
        val spacing: Int?= null,
    ) : UIElement()

    data class Box(
        val children: List<UIElement>,
        val backgroundColor: String? = null,
        val padding: Float? = null,
        val cornerRadius: Float? = null,
        val modifier: ModifierData? = null,
        val alignment: String? = null,
    ) : UIElement()

    data class StatCard(
        val title: String,
        val value: String? = null,
        val icon: String? = null,
        val modifier: ModifierData? = null,
    ) : UIElement()

//    data class PieChart(
//        val title: String,
//        val value: String? = null,
//        val icon: String? = null,
//        val modifier: ModifierData? = null,
//    ) : UIElement()

    // 🔹 Card
    data class Card(
        val children: List<UIElement>,
        val elevation: Float? = 2f,
        val cornerRadius: Float? = 8f,
        val padding: Float? = 8f,
        val animation: Boolean = false,
        val animationDelay: Long? = null,
        val modifier: ModifierData? = null,
        val backgroundColor: String?,
    ) : UIElement()

    data class ColumnChart(
        val data: List<BarGroup>,
        val maxValue: Double? = null,
        val barCornerRadius: Float? = null,   // dp
        val barSpacing: Float? = null,        // dp
        val barThickness: Float? = null,      // dp

        val indicatorEnabled: Boolean? = null,
        val labelHelperEnabled: Boolean? = null,

        val labelEnabled: Boolean? = null,
        val labelColor: String? = null,       // hex "#AARRGGBB" or "#RRGGBB"
        val labelRotation: Float? = null,     // degrees

        val dividerEnabled: Boolean? = null,

        val animation: ChartAnimation? = null,

        val modifier: ModifierData? = null
    ) : UIElement()


    // 🔹 List (e.g., RecyclerView equivalent)
    data class ListView(
        val items: List<UIElement>,
        val modifier: ModifierData? = null,
    ) : UIElement()

    // 🔹 Progress indicator
    data class Progress(
        val type: String = "circular", // or "linear"
        val progress: Float? = null,
        val modifier: ModifierData? = null,
    ) : UIElement()


    data class HorizontalPager(
        val children: List<UIElement>,           // Pages inside the pager
        val pageSpacing: Float? = null,          // Space between pages (dp)
        val animation: Boolean = false,
        val animationDelay: Long? = null,
        val contentPaddingStart: Float? = null,  // Padding start (dp)
        val contentPaddingEnd: Float? = null,    // Padding end (dp)
        val modifier: ModifierData? = null       // Layout modifiers
    ) : UIElement()

    // 🔹 Divider
    data class Divider(
        val thickness: Float? = 1f,
        val color: String? = null,
        val modifier: ModifierData? = null,
    ) : UIElement()

    // 🔹 Container with background
//    data class Container(
//        val child: UIElement,
//        val backgroundColor: String? = null,
//        val padding: Float? = null,
//        val cornerRadius: Float? = null,
//        val modifier: ModifierData? = null,
//        val alignment: String? = null,
//    ) : UIElement()

    // 🔹 Dynamic Navigation (optional)
    data class Screen(
        val title: String? = null,
//        val body: UIElement,
        val content: UIElement,
    ) : UIElement()
}


// Modifier structure
//data class ModifierData(
//    val fillMaxSize: Boolean? = null,
//    val fillMaxWidth: Boolean? = null,
//    val fillMaxHeight: Boolean? = null,
//    val padding: Int? = null,
//    val paddingBottom: Int? = null,
//    val height: Int? = null,
//)
//
