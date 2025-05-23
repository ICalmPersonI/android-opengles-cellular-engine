package com.calmperson.arcfabmenu

sealed class ArcDirection(
    val centerX: Float, // Relative to width (0f = left, 1f = right)
    val centerY: Float, // Relative to height (0f = top, 1f = bottom)
    val startAngleDeg: Float
) {
    data object LeftToRight : ArcDirection(0f, 1f, 0f)
    data object RightToLeft : ArcDirection(1f, 1f, 90f)

    companion object {
        fun get(id: Int): ArcDirection {
            return when (id) {
                0 -> LeftToRight
                else -> RightToLeft
            }
        }
    }
}