package com.calmperson.arcfabmenu

import android.animation.ValueAnimator
import android.view.animation.Interpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import androidx.core.animation.doOnEnd
import androidx.core.animation.doOnStart
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin


internal class ArcFabMenuLayoutHelper {

    companion object {
        private val TAG = ArcFabMenuLayoutHelper::class.simpleName
    }

    internal fun calculatePoints(
        left: Int, top: Int, right: Int, bottom: Int,
        buttonsNumber: Int, arcPosition: ArcPosition, buttonRadius: Int, currentArcRadius: Float
    ): List<Pair<Float, Float>> {
        if (buttonsNumber == 0 || right - left <= 0 || bottom - top <= 0 || currentArcRadius == 0f) return emptyList()

        val centerX = if (arcPosition == ArcPosition.Right) left + buttonRadius else right - buttonRadius
        val centerY = bottom - buttonRadius
        val sweepAngle = 90f
        val stepAngle = sweepAngle / (buttonsNumber - 1)

        return List(buttonsNumber) { i ->
            val angle = arcPosition.startAngleDeg + i * stepAngle
            val theta = Math.toRadians(angle.toDouble()).toFloat()
            val x = centerX + currentArcRadius * cos(theta)
            val y = centerY - currentArcRadius * sin(theta)
            Pair(x, y)
        }
    }

    internal fun calculateArcRadius(w: Int, h: Int, buttonSize: Int): Float {
        return (min(w, h).toFloat() - buttonSize) * 0.9f
    }

    internal fun startOpenAnimation(
        reverse: Boolean,
        start: Float,
        end: Float,
        onStart: (() -> Unit)? = null,
        onEnd: (() -> Unit)? = null,
        onValueChange: ((Float) -> Unit)
    ) {
        ValueAnimator.ofFloat(start, end).apply {
            duration = 300
            interpolator = if (reverse) {
                ReverseInterpolator(LinearInterpolator())
            } else {
                OvershootInterpolator()
            }

            onStart?.let { action ->
                doOnStart { action.invoke() }
            }

            addUpdateListener { animator -> onValueChange(animator.animatedValue as Float) }

            onEnd?.let { action ->
                doOnEnd { action.invoke() }
            }

            start()
        }
    }

    private class ReverseInterpolator(private val base: Interpolator) : Interpolator {
        override fun getInterpolation(input: Float): Float {
            return base.getInterpolation(1f - input)
        }
    }

}