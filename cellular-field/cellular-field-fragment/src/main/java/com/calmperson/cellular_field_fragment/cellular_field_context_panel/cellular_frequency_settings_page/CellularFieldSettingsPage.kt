package com.calmperson.cellular_field_fragment.cellular_field_context_panel.cellular_frequency_settings_page

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import com.calmperson.cellular_field_fragment.databinding.CellularFieldContextPanelSettingsPageBindingImpl
import kotlinx.coroutines.flow.MutableStateFlow

class CellularFieldSettingsPage @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : LinearLayout(context, attrs) {

    private val binding = CellularFieldContextPanelSettingsPageBindingImpl.inflate(LayoutInflater.from(context), this, true)

    init {
        orientation = VERTICAL
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

        binding.slider.valueFrom = 1f
        binding.slider.valueTo = 10f
        binding.slider.stepSize = 1f
        binding.slider.value = 1f
    }

    fun setStateFlow(flow: MutableStateFlow<Float>) {
        binding.frequency = flow
    }

}