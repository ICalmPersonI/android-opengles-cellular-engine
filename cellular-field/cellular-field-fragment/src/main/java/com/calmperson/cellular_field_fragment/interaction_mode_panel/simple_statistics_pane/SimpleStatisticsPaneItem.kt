package com.calmperson.cellular_field_fragment.interaction_mode_panel.simple_statistics_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.calmperson.cellular_field_fragment.databinding.InteractionModePanelSimpleStatisticsPaneItemBinding
import com.google.android.material.card.MaterialCardView

class SimpleStatisticsPaneItem @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : MaterialCardView(context, attrs) {

    private val binding = InteractionModePanelSimpleStatisticsPaneItemBinding.inflate(LayoutInflater.from(context), this)

    fun setLabel(label: String) {
        binding.label.text = label
    }

    fun setValue(value: String) {
        binding.value.text = value
    }

}
