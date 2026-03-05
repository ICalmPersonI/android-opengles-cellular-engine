package com.calmperson.arc_fab_menu

sealed class ArcPosition(
    val startAngleDeg: Float
) {
    data object Right : ArcPosition(0f)
    data object Left : ArcPosition(90f)

    companion object {
        fun get(id: Int): ArcPosition {
            return when (id) {
                0 -> Right
                else -> Left
            }
        }
    }
}