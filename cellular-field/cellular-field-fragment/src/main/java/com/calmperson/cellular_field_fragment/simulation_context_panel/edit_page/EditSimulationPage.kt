package com.calmperson.cellular_field_fragment.simulation_context_panel.edit_page

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelEditPageBinding
import com.google.android.material.slider.RangeSlider

class EditSimulationPage @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {

    private val binding: SimulationContextPanelEditPageBinding = SimulationContextPanelEditPageBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

        with(binding) {
            gradientSlider.valueFrom = 0f
            gradientSlider.valueTo = 1f
            gradientSlider.stepSize = 0.01f
            gradientSlider.values = listOf(0f, 1f)

            applyBackgroundForGradientSlider(true)

            gradientSlider.addOnSliderTouchListener(object : RangeSlider.OnSliderTouchListener {
                override fun onStartTrackingTouch(slider: RangeSlider) {}
                override fun onStopTrackingTouch(slider: RangeSlider) {
                    applyBackgroundForGradientSlider(true)
                }
            })

            gradientSlider.addOnChangeListener { _, _, _ ->
                applyBackgroundForGradientSlider(false)
            }

        }
    }

    private fun SimulationContextPanelEditPageBinding.applyBackgroundForGradientSlider(updateCellStatePicker: Boolean) {
        val values = gradientSlider.values
        val startFraction = values[0]
        val endFraction   = values[1]

        val (startColor, endColor) = lerp(startFraction, endFraction)
        gradientSliderBackground.background = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(startColor, endColor)
        )

        if (updateCellStatePicker) {
            cellStatePicker.setColors(startColor, endColor)
        }
    }

    private fun lerp(startFraction: Float, endFraction: Float): Pair<Int, Int> {
        val startColor = Color.HSVToColor(floatArrayOf(startFraction * 360f, 1f, 1f))
        val endColor = Color.HSVToColor(floatArrayOf(endFraction * 360f, 1f, 1f))

        return Pair(startColor, endColor)
    }
}