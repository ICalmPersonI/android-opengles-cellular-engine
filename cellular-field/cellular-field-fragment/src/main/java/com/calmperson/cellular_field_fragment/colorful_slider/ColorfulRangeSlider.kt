package com.calmperson.cellular_field_fragment.colorful_slider

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.cellular_field_fragment.databinding.ColorfulRangeSliderBinding

class ColorfulRangeSlider @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val binding = ColorfulRangeSliderBinding.inflate(LayoutInflater.from(context), this)
    val slider = binding.slider

    fun setTrackBackground(color: Int) {
        binding.trackBackground.setBackgroundColor(color)
    }

    fun setTrackBackground(drawable: Drawable) {
        binding.trackBackground.setBackground(drawable)
    }
}