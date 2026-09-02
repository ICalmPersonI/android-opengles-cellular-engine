package com.calmperson.settings_fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.settings_fragment.databinding.SettingsFragmentBinding
import com.google.android.material.slider.Slider
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    private val viewmodel: SettingsFragmentViewModel by viewModels()

    private var _binding: SettingsFragmentBinding? = null
    private val binding: SettingsFragmentBinding
        get() = _binding ?: throw IllegalStateException()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = SettingsFragmentBinding.inflate(inflater, container, false)

        binding.showDebugInfoSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewmodel.setDebugInfo(isChecked)
        }
        viewmodel.isDebugInfoEnabled
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isChecked -> binding.showDebugInfoSwitch.isChecked = isChecked }
            .launchIn(viewLifecycleOwner.lifecycleScope)

        binding.showGridSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewmodel.setGrid(isChecked)
        }
        viewmodel.isGridEnabled
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isChecked -> binding.showGridSwitch.isChecked = isChecked }
            .launchIn(viewLifecycleOwner.lifecycleScope)

        binding.showFramesSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewmodel.setSimulationFrames(isChecked)
        }
        viewmodel.isSimulationFramesEnabled
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isChecked -> binding.showFramesSwitch.isChecked = isChecked }
            .launchIn(viewLifecycleOwner.lifecycleScope)


        binding.simulationProcessorFrequencyScaleFactorSlider.valueFrom = 0f
        binding.simulationProcessorFrequencyScaleFactorSlider.valueTo = 10f
        binding.simulationProcessorFrequencyScaleFactorSlider.stepSize = 1f
        binding.simulationProcessorFrequencyScaleFactorSlider.addOnSliderTouchListener(
            object : Slider.OnSliderTouchListener {
                override fun onStartTrackingTouch(slider: Slider) {}

                override fun onStopTrackingTouch(slider: Slider) {
                    viewmodel.setSimulationProcessorFrequencyScaleFactor(slider.value)
                }
            }
        )
        binding.simulationProcessorFrequencyScaleFactorSlider.setLabelFormatter { value ->
            value.toInt().toString()
        }
        viewmodel.simulationProcessorFrequencyScaleFactor
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { value -> binding.simulationProcessorFrequencyScaleFactorSlider.value = value }
            .launchIn(viewLifecycleOwner.lifecycleScope)

        return binding.root
    }

    override fun onDestroyView()  {
        super.onDestroyView()
        _binding = null
    }

}