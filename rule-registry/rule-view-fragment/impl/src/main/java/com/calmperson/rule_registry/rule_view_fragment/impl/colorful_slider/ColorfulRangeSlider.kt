package com.calmperson.rule_registry.rule_view_fragment.impl.colorful_slider

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.ColorfulRangeSliderBinding

class ColorfulRangeSlider @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = ColorfulRangeSliderBinding.inflate(LayoutInflater.from(context), this)

    private val rangeSlider = binding.slider

    val values: ColorfulRangeSliderValue
        get() = rangeSlider.values.let { values ->
            ColorfulRangeSliderValue(
                left = values[0],
                right = values[1]
            )
        }

    fun setLeftValue(value: Float) {
        val (_, right) = values
        rangeSlider.setValues(value, right)
    }

    fun setRightValue(value: Float) {
        val (left, _) = values
        rangeSlider.setValues(left, value)
    }

    fun setBounds(valueFrom: Float, valueTo: Float, stepSize: Float) {
        rangeSlider.valueFrom = valueFrom
        rangeSlider.valueTo = valueTo
        rangeSlider.stepSize = stepSize

        rangeSlider.setValues(valueFrom, valueTo)
    }

    fun addOnChangeListener(listener: (value: Float, fromUser: Boolean) -> Unit) {
        rangeSlider.addOnChangeListener { _, value, fromUser ->
            listener.invoke(value, fromUser)
        }
    }

    fun setLabelFormatter(formatter: (Float) -> String) {
        rangeSlider.setLabelFormatter(formatter)
    }

    fun setTrackBackground(color: Int) {
        binding.trackBackground.setBackgroundColor(color)
    }

    fun setTrackBackground(drawable: Drawable) {
        binding.trackBackground.setBackground(drawable)
    }
}