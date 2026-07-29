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

    sealed interface PlayState {
        object Play : PlayState
        object Stop : PlayState
    }

    sealed interface DrawState {
        object Enable : DrawState
        object Disable : DrawState
    }

    fun setOnPlayStopButtonClickListener(listener: (View) -> Unit) {
        binding.playStopButton.setOnClickListener(listener)
    }

    fun setOnStepForwardButtonClickListener(listener: (View) -> Unit) {
        binding.stepForwardButton.setOnClickListener(listener)
    }

    fun setOnDrawModeButtonClickListener(listener: (View) -> Unit) {
        binding.drawModeButton.setOnClickListener(listener)
    }

    fun setDrawState(state: DrawState) {
        binding.drawModeButton.isChecked = when (state) {
            DrawState.Enable -> false
            DrawState.Disable -> true
        }
    }

    fun setPlayState(state: PlayState) {
        when (state) {
            PlayState.Play -> {
                binding.playStopButton.contentDescription = resources.getString(R.string.play_simulation_button_content_description)
                binding.playStopButton.icon = ResourcesCompat.getDrawable(resources, R.drawable.play, null)
            }

            PlayState.Stop -> {
                binding.playStopButton.contentDescription = resources.getString(R.string.stop_simulation_button_content_description)
                binding.playStopButton.icon = ResourcesCompat.getDrawable(resources, R.drawable.pause, null)
            }
        }
    }

}