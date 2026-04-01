package com.calmperson.cellular_field_fragment.cellular_field_context_panel.cellular_frequency_slider_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import com.calmperson.cellular_field_fragment.databinding.CellularFieldContextPanelFrequencySliderPaneBinding
import kotlinx.coroutines.flow.MutableStateFlow

class CellularFieldFrequencySliderPane @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : LinearLayout(context, attrs) {

    private val binding = CellularFieldContextPanelFrequencySliderPaneBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        orientation = VERTICAL
        setBackgroundColor(context.getColor(com.calmperson.resources.R.color.surface))

        binding.slider.valueFrom = 1f
        binding.slider.valueTo = 10f
        binding.slider.stepSize = 1f
        binding.slider.value = 1f
    }

    fun setStateFlow(flow: MutableStateFlow<Int>) {
        binding.frequency = flow
    }

}