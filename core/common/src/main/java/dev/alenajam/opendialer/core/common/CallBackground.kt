package dev.alenajam.opendialer.core.common

enum class CallBackgroundType {
    DEFAULT,
    COLOR,
    IMAGE
}

data class CallBackgroundConfig(
    val type: CallBackgroundType = CallBackgroundType.DEFAULT,
    val color: Int? = null,
    val imagePath: String? = null
)

val CallBackgroundPresets: List<Int> = listOf(
    0xFF1E293B.toInt(), // Slate
    0xFF1E3A8A.toInt(), // Deep Blue
    0xFF0F766E.toInt(), // Ocean Teal
    0xFF14532D.toInt(), // Forest Green
    0xFF4C1D95.toInt(), // Purple
    0xFF831843.toInt(), // Berry
    0xFF991B1B.toInt(), // Crimson Red
    0xFF9A3412.toInt(), // Burnt Orange
    0xFF451A03.toInt(), // Warm Brown
    0xFF18181B.toInt(), // Charcoal Black
)
