package com.calmperson.directional_slider.metrics

data class Bounds(
    val start: Float,
    val top: Float,
    val end: Float,
    val bottom: Float
) {
    val height: Float = bottom - top
    val width: Float = end - start
}