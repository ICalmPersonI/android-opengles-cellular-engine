package com.calmperson.cellular_field_fragment.simulation_context_panel.edit_page

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelEditPageBinding

class EditSimulationPageController() {

    private var binding: SimulationContextPanelEditPageBinding? = null
    fun setup(binding: SimulationContextPanelEditPageBinding) {
        this.binding = binding

        binding.gradientSlider.valueFrom = 0f
        binding.gradientSlider.valueTo = 1f
        binding.gradientSlider.stepSize = 0.01f
        binding.gradientSlider.values = listOf(0f, 1f)
        binding.gradientSliderBackground.background = lerp(0f, 1f)

        binding.gradientSlider.addOnChangeListener { slider, _, _ ->
            val values = slider.values
            val startFraction = values[0]
            val endFraction   = values[1]
            binding.gradientSliderBackground.background = lerp(startFraction, endFraction)
        }
    }

    private fun lerp(startFraction: Float, endFraction: Float): Drawable {
        val startColor = Color.HSVToColor(floatArrayOf(startFraction * 360f, 1f, 1f))
        val endColor = Color.HSVToColor(floatArrayOf(endFraction * 360f, 1f, 1f))

        return GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(startColor, endColor)
        )
    }
}