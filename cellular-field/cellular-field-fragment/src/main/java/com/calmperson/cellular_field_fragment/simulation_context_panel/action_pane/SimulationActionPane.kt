package com.calmperson.cellular_field_fragment.simulation_context_panel.action_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.core.content.res.ResourcesCompat
import com.calmperson.cellular_field_fragment.R
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelActionPaneBinding

class SimulationActionPane @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {

    private val binding = SimulationContextPanelActionPaneBinding.inflate(LayoutInflater.from(context), this, true)

    fun setOnPausePlayButtonClickListener(listener: (View) -> Unit) {
        binding.playPauseButton.setOnClickListener(listener)
    }

    fun setOnStepForwardButtonClickListener(listener: (View) -> Unit) {
        binding.stepForwardButton.setOnClickListener(listener)
    }

    fun setOnDrawModeButtonClickListener(listener: (View) -> Unit) {
        binding.drawModeButton.setOnClickListener(listener)
    }

    fun setOnResetSimulationButtonClickListener(listener: (View) -> Unit) {
        binding.resetButton.setOnClickListener(listener)
    }

    fun setOnSaveSimulationButtonClickListener(listener: (View) -> Unit) {
        binding.saveButton.setOnClickListener(listener)
    }

    fun setOnDeleteButtonClickListener(listener: (View) -> Unit) {
        binding.deleteButton.setOnClickListener(listener)
    }

    fun updatePlayPauseIcon(play: Boolean) = with(binding.playPauseButton) {
        icon = if (play) {
            ResourcesCompat.getDrawable(resources, R.drawable.play, null)
        } else {
            ResourcesCompat.getDrawable(resources, R.drawable.pause, null)
        }
    }

    fun isDrawModeChecked(checked: Boolean) {
        binding.drawModeButton.isChecked = !checked
    }


}