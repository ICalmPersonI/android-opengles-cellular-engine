package com.example.reveallayout

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.util.Log
import android.view.animation.Interpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
import androidx.core.animation.doOnEnd
import androidx.core.animation.doOnStart
import androidx.core.content.withStyledAttributes

class RevealLayout @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    companion object {
        private const val DEFAULT_ORIENTATION_ID = 3
    }

    private var orientation: Orientation = Orientation.get(DEFAULT_ORIENTATION_ID)

    private var isOpen = true

    private var openAnimation: ValueAnimator? = null

    init {
        attrs?.let {
            context.withStyledAttributes(it, R.styleable.RevealLayout) {
                orientation = Orientation.get(
                    getInt(R.styleable.RevealLayout_layout_orientation, DEFAULT_ORIENTATION_ID)
                )
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        val parentCL = parent as? ConstraintLayout
        if (parentCL == null) {
            Log.e("RevealLayout", "RevealLayout is intended to be used inside ConstraintLayout only.")
            return
        }

        layoutParams = when (orientation) {
            Orientation.TOP -> (layoutParams as LayoutParams).apply {
                topToTop = PARENT_ID
                endToEnd = PARENT_ID
                startToStart = PARENT_ID
            }
            Orientation.LEFT -> (layoutParams as LayoutParams).apply {
                startToStart = PARENT_ID
                topToTop = PARENT_ID
                bottomToBottom = PARENT_ID
            }
            Orientation.RIGHT -> (layoutParams as LayoutParams).apply {
                endToEnd = PARENT_ID
                bottomToBottom = PARENT_ID
                topToTop = PARENT_ID
            }
            Orientation.BOTTOM -> (layoutParams as LayoutParams).apply {
                bottomToBottom = PARENT_ID
                endToEnd = PARENT_ID
                startToStart = PARENT_ID
            }
        }
    }

    fun open() {
        startOpenAnimation(
            reverse = true,
            start = 0f,
            end = run {
                if (orientation == Orientation.LEFT || orientation ==  Orientation.RIGHT) {
                    width.toFloat()
                } else {
                    height.toFloat()
                }
            },
            onStart = { isOpen = true },
            onValueChange = { value ->
                when (orientation) {
                    Orientation.TOP -> translationY = -value
                    Orientation.LEFT -> translationX = -value
                    Orientation.RIGHT -> translationX = value
                    Orientation.BOTTOM -> translationY = value
                }
            }
        )
    }

    fun close() {
        startOpenAnimation(
            reverse = false,
            start = 0f,
            end = run {
                if (orientation == Orientation.LEFT || orientation ==  Orientation.RIGHT) {
                    width.toFloat()
                } else {
                    height.toFloat()
                }
            },
            onEnd = { isOpen = false },
            onValueChange = { value ->
                when (orientation) {
                    Orientation.TOP -> translationY = -value
                    Orientation.LEFT -> translationX = -value
                    Orientation.RIGHT -> translationX = value
                    Orientation.BOTTOM -> translationY = value
                }
            }
        )
    }

    fun isOpen(): Boolean = isOpen

    fun startOpenAnimation(
        reverse: Boolean,
        start: Float,
        end: Float,
        onStart: (() -> Unit)? = null,
        onEnd: (() -> Unit)? = null,
        onValueChange: ((Float) -> Unit)
    ) {
        openAnimation?.cancel()
        openAnimation = ValueAnimator.ofFloat(start, end).apply {
            duration = 250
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
        }
        openAnimation?.start()
    }

    private class ReverseInterpolator(private val base: Interpolator) : Interpolator {
        override fun getInterpolation(input: Float): Float {
            return base.getInterpolation(1f - input)
        }
    }
}