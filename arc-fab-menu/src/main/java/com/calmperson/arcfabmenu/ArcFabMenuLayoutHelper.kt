package com.calmperson.arcfabmenu

import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt


internal class ArcFabMenuLayoutHelper {

    companion object {
        private val TAG = ArcFabMenuLayoutHelper::class.simpleName
    }

    fun calculatePoints(
        left: Int, top: Int, right: Int, bottom: Int,
        buttonsNumber: Int, arcPosition: ArcPosition, buttonRadius: Int,
        arcRadius: Float, currentArcRadius: Float
    ): List<Pair<Float, Float>> {
        val width = right - left
        val height = bottom - top

        if (width <= 0) throw IllegalArgumentException("Width must be greater than zero.")
        if (height <= 0) throw IllegalArgumentException("Height must be greater than zero.")
        if (arcRadius > width || arcRadius > height) throw IllegalArgumentException("Arc radius can't be greater than width or height.")
        if (buttonsNumber == 0 || currentArcRadius == 0f) return emptyList()

        val centerX = if (arcPosition == ArcPosition.Right) left + buttonRadius else right - buttonRadius
        val centerY = bottom - buttonRadius

        val sweepAngle = 90f
        val centerAngle = arcPosition.startAngleDeg + sweepAngle / 2f

        // Minimum angle between the centers of square buttons on an arc,
        // calculated based on their diagonal to avoid overlap.
        val overlapPercent = currentArcRadius / arcRadius // Animation progress from 0 (maximum overlap) to 1 (no overlap)
        val diagonal = sqrt(2f) * (buttonRadius * 2) * overlapPercent
        val stepAngle = ((diagonal / currentArcRadius) * (180f / Math.PI).toFloat())

        return List(buttonsNumber) { i ->
            val angleOffset = if (buttonsNumber % 2 == 1) {
                (i - buttonsNumber / 2) * stepAngle
            } else {
                (i - (buttonsNumber - 1) / 2f) * stepAngle
            }.toFloat()

            val angle = centerAngle + angleOffset
            val theta = Math.toRadians(angle.toDouble()).toFloat()
            val x = centerX + currentArcRadius * cos(theta)
            val y = centerY - currentArcRadius * sin(theta)
            Pair(x, y)
        }
    }

    fun calculateArcRadius(w: Int, h: Int, buttonSize: Int): Float {
        if (w <= 0) throw IllegalArgumentException("Width must be greater than zero.")
        if (h <= 0) throw IllegalArgumentException("Height must be greater than zero.")
        if (buttonSize <= 0) throw IllegalArgumentException("Button size must be greater than zero.")
        return (min(w, h).toFloat() - buttonSize) * 0.9f
    }

}