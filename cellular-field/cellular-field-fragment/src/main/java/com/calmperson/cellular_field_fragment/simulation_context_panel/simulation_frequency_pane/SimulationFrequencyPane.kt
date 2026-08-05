package com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_frequency_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelSimulationFrequencyPaneBinding
import com.google.android.material.slider.Slider
import java.util.Locale
import kotlin.math.roundToInt

class SimulationFrequencyPane @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    companion object {
        private const val FREQUENCY_RATE_SLIDER_VALUE_FROM = 0.0f
        private const val FREQUENCY_RATE_SLIDER_VALUE_TO = 1.0f
        private const val FREQUENCY_RATE_SLIDER_VALUE_STEP_SIZE = 0.1f

        private const val SLIDER_VALUE_FORMATTER = "%d%%"
    }

    private val locale: Locale? = context.resources.configuration.locales.get(0)

    private val binding = SimulationContextPanelSimulationFrequencyPaneBinding.inflate(LayoutInflater.from(context), this)

    private var onChangeListener: Slider.OnChangeListener? = null

    init {
        binding.simulationFrequencyRateSlider.valueFrom = FREQUENCY_RATE_SLIDER_VALUE_FROM
        binding.simulationFrequencyRateSlider.valueTo = FREQUENCY_RATE_SLIDER_VALUE_TO
        binding.simulationFrequencyRateSlider.stepSize = FREQUENCY_RATE_SLIDER_VALUE_STEP_SIZE
        binding.simulationFrequencyRateSlider.value = FREQUENCY_RATE_SLIDER_VALUE_FROM

        binding.simulationFrequencyRateSlider.setLabelFormatter { value: Float ->
            String.format(locale, SLIDER_VALUE_FORMATTER, (value * 100f).toInt())
        }
    }

    fun setValue(value: Float) {
        binding.simulationFrequencyRateSlider.value = value.roundToStep(FREQUENCY_RATE_SLIDER_VALUE_STEP_SIZE)
    }

    fun setOnChangeListener(listener: Slider.OnChangeListener) {
        onChangeListener?.let(binding.simulationFrequencyRateSlider::removeOnChangeListener)
        onChangeListener = listener
        binding.simulationFrequencyRateSlider.addOnChangeListener(listener)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        onChangeListener?.let(binding.simulationFrequencyRateSlider::removeOnChangeListener)
        onChangeListener = null
    }

    private fun Float.roundToStep(step: Float): Float {
        if (step <= 0f) return this
        val inverseStep = 1.0f / step
        return (this * inverseStep).roundToInt() / inverseStep
    }

}