package com.calmperson.cellular_field_fragment.simulation_context_panel.simple_statistics_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.cellular_field_fragment.R
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelSimpleStatisticsPaneItemBinding

class SimpleStatisticsPaneItem @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {
    private val binding = SimulationContextPanelSimpleStatisticsPaneItemBinding.inflate(LayoutInflater.from(context), this)

    init {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.SimpleStatisticsPaneItem)
        try {
            binding.label.text = typedArray.getString(R.styleable.SimpleStatisticsPaneItem_label)
            binding.value.text = typedArray.getString(R.styleable.SimpleStatisticsPaneItem_value)
        } finally {
            typedArray.recycle()
        }
    }

    fun setLabel(label: String?) {
        binding.label.text = label
    }

    fun setValue(value: String?) {
        binding.value.text = value
    }
}