package com.calmperson.rule_registry.rule_view_fragment.impl.colorful_slider

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.ColorfulSilderBinding

open class ColorfulSlider @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null)
    : ConstraintLayout(context, attrs) {

    private val binding = ColorfulSilderBinding.inflate(LayoutInflater.from(context), this)

    private val slider = binding.slider

    val value: Float
        get() = slider.value

    fun setValue(value: Float) {
        slider.value = value
    }

    fun setBounds(valueFrom: Float, valueTo: Float, stepSize: Float) {
        slider.valueFrom = valueFrom
        slider.valueTo = valueTo
        slider.stepSize = stepSize
    }

    fun addOnChangeListener(listener: (value: Float, fromUser: Boolean) -> Unit) {
        slider.addOnChangeListener { _, value, fromUser ->
            listener.invoke(value, fromUser)
        }
    }

    fun setLabelFormatter(formatter: (Float) -> String) {
        slider.setLabelFormatter(formatter)
    }

    fun setTrackBackground(color: Int) {
        binding.trackBackground.setBackgroundColor(color)
    }

    fun setTrackBackground(drawable: Drawable) {
        binding.trackBackground.setBackground(drawable)
    }

}