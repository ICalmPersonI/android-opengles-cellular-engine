package com.calmperson.cellular_field_fragment.simulation_context_panel.info_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelInfoPaneBinding

class SimulationInfoPane @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private val binding = SimulationContextPanelInfoPaneBinding.inflate(LayoutInflater.from(context), this)

    init {
        isClickable = false
        isFocusable = false

        orientation = VERTICAL
    }

    fun set(
        id: String,
        name: String,
        width: String, height: String,
        ruleName: String
    ) {
        binding.simulationIdContainer.setTwoLineListItem_content(id)
        binding.simulationNameContainer.setTwoLineListItem_content(name)
        binding.sizeContainer.setTwoLineListItem_content("$width x $height")
        binding.ruleNameContainer.setTwoLineListItem_content(ruleName)
    }

}