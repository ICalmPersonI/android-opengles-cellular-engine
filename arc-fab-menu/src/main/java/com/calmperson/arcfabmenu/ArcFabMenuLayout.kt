package com.calmperson.arcfabmenu

import android.animation.ValueAnimator
import android.content.Context
import android.view.ViewGroup
import android.view.animation.Interpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import androidx.core.animation.doOnEnd
import com.calmperson.arcfabmenu.ArcFabMenu.Companion.DEFAULT_ARC_DIRECTION
import com.calmperson.arcfabmenu.ArcFabMenu.Companion.DEFAULT_BUTTON_SIZE
import com.calmperson.arcfabmenu.ArcFabMenu.Companion.MIN_SIZE
import com.calmperson.arcfabmenu.Utils.dpToPx
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin


internal class ArcFabMenuLayout(context: Context) : ViewGroup(context) {

    companion object {
        private val TAG = this::class.simpleName
    }

    private var radius: Float = 0f
    private var currentRadius: Float = 0f

    internal var buttonSize: Int = DEFAULT_BUTTON_SIZE.dpToPx(context)
    internal var buttons: Array<FloatingActionButton> = emptyArray()
    internal var arcDirection: ArcDirection = DEFAULT_ARC_DIRECTION

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = resolveSize(MIN_SIZE.dpToPx(context), widthMeasureSpec)
        val height = resolveSize(MIN_SIZE.dpToPx(context), heightMeasureSpec)

        radius = (min(height, width).toFloat() - buttonSize) * 0.9f

        setMeasuredDimension(width, height)

        val fabSpec = MeasureSpec.makeMeasureSpec(buttonSize, MeasureSpec.EXACTLY)
        buttons.forEach { it.measure(fabSpec, fabSpec) }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        calculatePoints().forEachIndexed { i, (x, y) ->
            val buttonRadius = buttonSize / 2f
            buttons[i].layout(
                (x - buttonRadius).toInt(),
                (y - buttonRadius).toInt(),
                (x + buttonRadius).toInt(),
                (y + buttonRadius).toInt()
            )
        }
    }

    internal fun open() {
        visibility = VISIBLE
        animateRadius(reverse = false)
    }

    internal fun close() {
        animateRadius(reverse = true, onEnd = { visibility = GONE })
    }

    private fun calculatePoints(): List<Pair<Float, Float>> {
        if (buttons.isEmpty() || width == 0 || height == 0) return emptyList()

        val layoutWidth = width.toFloat()
        val layoutHeight = height.toFloat()
        val buttonPadding = buttonSize / 2f
        val sweepAngleDeg = 90f

        val centerX = arcDirection.centerX * layoutWidth + buttonPadding * (1f - 2 * arcDirection.centerX)
        val centerY = arcDirection.centerY * layoutHeight + buttonPadding * (1f - 2 * arcDirection.centerY)
        val deltaAngle = if (buttons.size > 1) sweepAngleDeg / (buttons.size - 1) else 0f

        return List(buttons.size) { i ->
            val angle = arcDirection.startAngleDeg + i * deltaAngle
            val theta = Math.toRadians(angle.toDouble()).toFloat()
            val x = centerX + currentRadius * cos(theta)
            val y = centerY - currentRadius * sin(theta)
            Pair(x, y)
        }
    }

    private fun animateRadius(reverse: Boolean, onEnd: (() -> Unit)? = null) {
        ValueAnimator.ofFloat(0f, radius).apply {
            duration = 300
            interpolator = if (reverse) {
                ReverseInterpolator(LinearInterpolator())
            } else {
                OvershootInterpolator()
            }

            addUpdateListener { animator ->
                currentRadius = animator.animatedValue as Float
                requestLayout()
            }


            onEnd?.let { action ->
                doOnEnd { action.invoke() }
            }

            start()
        }
    }

    class ReverseInterpolator(private val base: Interpolator) : Interpolator {
        override fun getInterpolation(input: Float): Float {
            return base.getInterpolation(1f - input)
        }
    }

}