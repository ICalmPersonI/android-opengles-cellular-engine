package com.calmperson.cellular_field_fragment.interaction_mode_panel

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.marginBottom
import androidx.core.view.marginTop
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.findViewTreeViewModelStoreOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_field_fragment.bottom_sheet_panel.BottomSheetPanel
import com.calmperson.cellular_field_fragment.databinding.InteractionModePanelBinding
import com.calmperson.resources.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class InteractionModePanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : BottomSheetPanel(context, attrs) {

    sealed interface PlayStopToggleButtonState {
        object Play : PlayStopToggleButtonState
        object Stop : PlayStopToggleButtonState
    }

    private val binding = InteractionModePanelBinding.inflate(LayoutInflater.from(context), this)

    val simpleStatisticsPane = binding.simpleStatisticsPane

    init {
        setupSimulationDelaySlider()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        val lifecycleOwner = findViewTreeLifecycleOwner() ?: throw IllegalStateException()
        val viewModelStoreOwner = findViewTreeViewModelStoreOwner() ?: throw IllegalStateException()
        val viewModel = ViewModelProvider(viewModelStoreOwner)[InteractionModePanelViewModel::class.java]

        binding.simulationDelaySlider.addOnChangeListener { _, value, _ ->
            viewModel.setSimulationDelay(value.toLong())
        }
        viewModel.simulationDelay
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { value ->
                val fValue = value.toFloat()
                if (binding.simulationDelaySlider.value != fValue) {
                    binding.simulationDelaySlider.value = fValue
                }
            }.launchIn(lifecycleOwner.lifecycleScope)

    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)

        val behavior = BottomSheetBehavior.from(this)
        behavior.peekHeight = binding.peekPane.height + binding.peekPane.marginTop + binding.peekPane.marginBottom
    }

    fun setOnPlayStopToggleButtonClickListener(listener: OnClickListener) {
        binding.playStopToggleButton.setOnClickListener(listener)
    }

    fun setOnStepForwardButtonClickListener(listener: OnClickListener) {
        binding.stepForwardButton.setOnClickListener(listener)
    }

    fun setOnResetButtonClickListener(listener: OnClickListener) {
        binding.resetButton.setOnClickListener(listener)
    }

    fun updatePlayStopToggleButtonState(state: PlayStopToggleButtonState) {
        when (state) {
            PlayStopToggleButtonState.Play -> {
                binding.playStopToggleButton.contentDescription = resources.getString(R.string.play_simulation_button_content_description)
                binding.playStopToggleButton.icon = ResourcesCompat.getDrawable(resources, R.drawable.play, context.theme)
            }

            PlayStopToggleButtonState.Stop -> {
                binding.playStopToggleButton.contentDescription = resources.getString(R.string.stop_simulation_button_content_description)
                binding.playStopToggleButton.icon = ResourcesCompat.getDrawable(resources, R.drawable.pause, context.theme)
            }
        }
    }

    private fun setupSimulationDelaySlider() {
        binding.simulationDelaySlider.setLabelFormatter { value ->
            resources.getString(R.string.delay, value.toInt())
        }

        binding.simulationDelaySlider.valueFrom = InteractionModePanelViewModel.SIMULATION_DELAY_SLIDER_VALUE_FROM.toFloat()
        binding.simulationDelaySlider.valueTo = InteractionModePanelViewModel.SIMULATION_DELAY_SLIDER_VALUE_TO.toFloat()
        binding.simulationDelaySlider.stepSize = InteractionModePanelViewModel.SIMULATION_DELAY_SLIDER_VALUE_STEP_SIZE.toFloat()
        binding.simulationDelaySlider.value = InteractionModePanelViewModel.SIMULATION_DELAY_SLIDER_VALUE_FROM.toFloat()
    }

}