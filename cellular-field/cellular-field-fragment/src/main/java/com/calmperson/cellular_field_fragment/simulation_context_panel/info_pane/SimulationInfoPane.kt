package com.calmperson.cellular_field_fragment.simulation_context_panel.info_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelInfoPaneBinding

class SimulationInfoPane @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val binding = SimulationContextPanelInfoPaneBinding.inflate(LayoutInflater.from(context), this, true)

    init {
    }

}