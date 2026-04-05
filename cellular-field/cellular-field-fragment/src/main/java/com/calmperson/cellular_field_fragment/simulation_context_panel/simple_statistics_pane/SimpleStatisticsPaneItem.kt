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
            binding.titleTextView.text = typedArray.getString(R.styleable.SimpleStatisticsPaneItem_simpleStatisticsPaneItem_title)
            binding.contentTextView.text = typedArray.getString(R.styleable.SimpleStatisticsPaneItem_simpleStatisticsPaneItem_content)
        } finally {
            typedArray.recycle()
        }

        val top = context.resources.getDimensionPixelSize(com.calmperson.resources.R.dimen.spacing_2xs)
        val bottom = context.resources.getDimensionPixelSize(com.calmperson.resources.R.dimen.spacing_2xs)
        val start = context.resources.getDimensionPixelSize(com.calmperson.resources.R.dimen.spacing_m)
        val end = context.resources.getDimensionPixelSize(com.calmperson.resources.R.dimen.spacing_m)
        setPadding(start, top, end, bottom)
    }

    fun setSimpleStatisticsPaneItem_title(label: String?) {
        binding.titleTextView.text = label
    }

    fun setSimpleStatisticsPaneItem_content(value: String?) {
        binding.contentTextView.text = value
    }
}