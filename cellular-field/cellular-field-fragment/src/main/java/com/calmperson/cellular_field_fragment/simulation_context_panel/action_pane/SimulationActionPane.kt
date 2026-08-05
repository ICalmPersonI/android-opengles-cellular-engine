package com.calmperson.cellular_field_fragment.simulation_context_panel.action_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.core.content.res.ResourcesCompat
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelActionPaneBinding
import com.calmperson.resources.R

class SimulationActionPane @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private val binding = SimulationContextPanelActionPaneBinding.inflate(LayoutInflater.from(context), this, true)

    sealed interface PlayStopToggleButtonState {
        object Play : PlayStopToggleButtonState
        object Stop : PlayStopToggleButtonState
    }

    sealed interface DrawingModeToggleButtonState {
        object Enable : DrawingModeToggleButtonState
        object Disable : DrawingModeToggleButtonState
    }

    sealed interface SimulationFrequencyPaneToggleButtonState {
        object Open : SimulationFrequencyPaneToggleButtonState
        object Close : SimulationFrequencyPaneToggleButtonState
    }

    fun setOnPlayStopToggleButtonClickListener(listener: (View) -> Unit) {
        binding.playStopToggleButton.setOnClickListener(listener)
    }

    fun setOnStepForwardButtonClickListener(listener: (View) -> Unit) {
        binding.stepForwardButton.setOnClickListener(listener)
    }

    fun setOnDrawModeToggleButtoClickListener(listener: (View) -> Unit) {
        binding.drawModeToggleButton.setOnClickListener(listener)
    }

    fun setOnSimulationFrequencyPaneToggleButtonClickListener(listener: (View) -> Unit) {
        binding.simulationFrequencyPaneToggleButton.setOnClickListener(listener)
    }

    fun setSimulationFrequencyPaneState(state: SimulationFrequencyPaneToggleButtonState) {
        binding.simulationFrequencyPaneToggleButton.isChecked = when (state) {
            SimulationFrequencyPaneToggleButtonState.Open -> false
            SimulationFrequencyPaneToggleButtonState.Close -> true
        }
    }

    fun setDrawModeToggleButtonState(state: DrawingModeToggleButtonState) {
        binding.drawModeToggleButton.isChecked = when (state) {
            DrawingModeToggleButtonState.Enable -> false
            DrawingModeToggleButtonState.Disable -> true
        }
    }

    fun setPlayStopToggleButtonState(state: PlayStopToggleButtonState) {
        when (state) {
            PlayStopToggleButtonState.Play -> {
                binding.playStopToggleButton.contentDescription = resources.getString(R.string.play_simulation_button_content_description)
                binding.playStopToggleButton.icon = ResourcesCompat.getDrawable(resources, R.drawable.play, null)
            }

            PlayStopToggleButtonState.Stop -> {
                binding.playStopToggleButton.contentDescription = resources.getString(R.string.stop_simulation_button_content_description)
                binding.playStopToggleButton.icon = ResourcesCompat.getDrawable(resources, R.drawable.pause, null)
            }
        }
    }

}