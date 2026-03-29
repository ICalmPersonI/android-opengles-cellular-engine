package com.calmperson.cellular_field_fragment

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.core.content.res.ResourcesCompat
import com.calmperson.cellular_field_fragment.databinding.SimulationActionBarBinding

class SimulationActionBar @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {

    private val binding = SimulationActionBarBinding.inflate(LayoutInflater.from(context), this, true)

    init {
    }

    fun setOnPausePlayButtonClickListener(listener: (View) -> Unit) {
        binding.playPauseButton.setOnClickListener(listener)
    }

    fun updatePlayPauseIcon(play: Boolean) = with(binding.playPauseButton) {
        icon = if (play) {
            ResourcesCompat.getDrawable(resources, R.drawable.play, null)
        } else {
            ResourcesCompat.getDrawable(resources, R.drawable.pause, null)
        }
    }


}