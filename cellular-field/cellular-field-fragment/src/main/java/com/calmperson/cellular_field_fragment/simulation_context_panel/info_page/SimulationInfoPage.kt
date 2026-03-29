package com.calmperson.cellular_field_fragment.simulation_context_panel.info_page

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelInfoPageBinding

class SimulationInfoPage @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {

    private val binding: SimulationContextPanelInfoPageBinding = SimulationContextPanelInfoPageBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    }

}