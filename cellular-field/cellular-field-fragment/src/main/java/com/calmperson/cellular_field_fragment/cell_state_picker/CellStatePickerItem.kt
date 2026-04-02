package com.calmperson.cellular_field_fragment.cell_state_picker

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.calmperson.cellular_field_fragment.databinding.CellStatePickerItemBinding
import com.google.android.material.card.MaterialCardView

class CellStatePickerItem @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : MaterialCardView(context, attrs) {

    private val binding = CellStatePickerItemBinding.inflate(LayoutInflater.from(context), this)

    init {
        radius = 0f
    }

    fun setValue(value: Int) {
        binding.textView.text = value.toString()
    }

    fun setColor(color: Int) {
        this.setCardBackgroundColor(color)
    }

}