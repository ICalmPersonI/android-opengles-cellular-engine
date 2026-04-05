package com.calmperson.cellular_field_fragment.cell_state_picker

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.core.graphics.ColorUtils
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
        setCardBackgroundColor(color)
        val isDark = ColorUtils.calculateLuminance(color) < 0.5
        val textColor = if (!isDark || color == Color.TRANSPARENT) Color.BLACK else Color.WHITE
        binding.textView.setTextColor(textColor)
    }
}