package com.tgdemo.model

/**
 * Represents a group of bars in a chart. For example, a group could represent a specific year
 * in a multi-year comparison chart.
 *
 * @property label The label for this group of bars, displayed on the chart's axis.
 * @property values The list of individual [BarValue]s that make up this group.
 */
data class BarGroup(
        val label: String,
        val values: List<BarValue>
    )

    /**
     * Represents a single bar within a [BarGroup].
     *
     * @property label The label for this specific bar, often shown in a legend or tooltip.
     * @property value The numerical value that determines the height of the bar.
     * @property colorGradient An optional list of hex color strings to create a top-to-bottom gradient. If present, this overrides [solidColor].
     * @property solidColor An optional hex color string for a solid-colored bar. Used if [colorGradient] is null.
     */
    data class BarValue(
        val label: String,
        val value: Double,
        val solidColor: String? = null
    )

    data class ChartAnimation(
        val type: String? = null,         // "spring" (supported), others fallback to default spring
        val dampingRatio: String? = null, // "noBouncy" | "lowBouncy" | "mediumBouncy" | "highBouncy"
        val stiffness: String? = null     // "veryLow" | "low" | "medium" | "high" | "veryHigh"
    )