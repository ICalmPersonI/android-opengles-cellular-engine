package com.calmperson.cellular_field_fragment.draw_mode_panel.cell_state_struct

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.calmperson.cellular_field_fragment.databinding.DrawModePanelCellStateFieldValueSelectorBinding
import com.google.android.material.listitem.ListItemLayout
import com.google.android.material.slider.Slider

class CellStateStructItem @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ListItemLayout(context, attrs, com.google.android.material.R.style.Widget_Material3_ListItemLayout) {

    private val binding = DrawModePanelCellStateFieldValueSelectorBinding.inflate(LayoutInflater.from(context), this)

    private var onValueChangeListener: Slider.OnChangeListener? = null

    init {
        binding.valueView.text = "0"

        binding.slider.stepSize = 1f
        binding.slider.addOnChangeListener { slider, value, fromUser ->
            binding.valueView.text = value.toInt().toString()
        }

        binding.minusButton.setOnClickListener {
            binding.slider.value = (binding.slider.value - 1).coerceIn(binding.slider.valueFrom, binding.slider.valueTo)
        }
        binding.plusButton.setOnClickListener {
            binding.slider.value = (binding.slider.value + 1).coerceIn(binding.slider.valueFrom, binding.slider.valueTo)
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        onValueChangeListener?.let { l -> binding.slider.removeOnChangeListener(l) }
        onValueChangeListener = null
    }

    fun setName(name: String) {
        binding.name.text = name
    }

    fun setRange(range: IntRange) {
        binding.slider.valueFrom = range.first.toFloat()
        binding.slider.valueTo = range.last.toFloat()
    }

    fun setValue(value: Int) {
        binding.slider.value = value.toFloat()
    }

    fun setOnValueChangeListener(listener: Slider.OnChangeListener) {
        onValueChangeListener?.let { l -> binding.slider.removeOnChangeListener(l) }
        binding.slider.addOnChangeListener(listener)
        onValueChangeListener = listener
    }

}