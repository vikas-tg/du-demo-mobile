package com.tgdemo.model

data class BarGroup(
        val label: String,
        val values: List<BarValue>
    )

    data class BarValue(
        val label: String,
        val value: Double,
        // Either provide a gradient or a solid color; gradient wins if present
        val colorGradient: List<String>? = null, // list of hex colors (top -> bottom)
        val solidColor: String? = null
    )

    data class ChartAnimation(
        val type: String? = null,         // "spring" (supported), others fallback to default spring
        val dampingRatio: String? = null, // "noBouncy" | "lowBouncy" | "mediumBouncy" | "highBouncy"
        val stiffness: String? = null     // "veryLow" | "low" | "medium" | "high" | "veryHigh"
    )