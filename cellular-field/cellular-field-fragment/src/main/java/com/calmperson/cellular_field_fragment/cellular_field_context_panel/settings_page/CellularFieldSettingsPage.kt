package com.calmperson.cellular_field_fragment.cellular_field_context_panel.settings_page

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.findViewTreeViewModelStoreOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.resources.R
import com.calmperson.cellular_field_fragment.databinding.CellularFieldContextPanelSettingsPageBinding
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class CellularFieldSettingsPage @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : NestedScrollView(context, attrs) {

    companion object {
        private val TAG = CellularFieldSettingsPage::class.simpleName

        private const val FREQUENCY_RATE_SLIDER_VALUE_FROM = 1f
        private const val FREQUENCY_RATE_SLIDER_VALUE_TO = 10f
        private const val FREQUENCY_RATE_SLIDER_VALUE_STEP_SIZE = 1f
    }

    private val binding = CellularFieldContextPanelSettingsPageBinding.inflate(LayoutInflater.from(context), this)

    init {
        isFillViewport = true
        isVerticalScrollBarEnabled = true
        clipToPadding = false
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

        val top = context.resources.getDimensionPixelSize(R.dimen.spacing_section)
        val start = context.resources.getDimensionPixelSize(R.dimen.spacing_screen_horizontal)
        val end = context.resources.getDimensionPixelSize(R.dimen.spacing_screen_horizontal)
        val bottom = context.resources.getDimensionPixelSize(R.dimen.spacing_section)
        setPadding(start, top, end, bottom)

        binding.cellularFieldFrequencyRateSlider.valueFrom = FREQUENCY_RATE_SLIDER_VALUE_FROM
        binding.cellularFieldFrequencyRateSlider.valueTo = FREQUENCY_RATE_SLIDER_VALUE_TO
        binding.cellularFieldFrequencyRateSlider.stepSize = FREQUENCY_RATE_SLIDER_VALUE_STEP_SIZE
        binding.cellularFieldFrequencyRateSlider.value = FREQUENCY_RATE_SLIDER_VALUE_FROM
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        val lifecycleOwner = findViewTreeLifecycleOwner() ?: throw IllegalStateException()
        val viewModelStoreOwner = findViewTreeViewModelStoreOwner() ?: throw IllegalStateException()
        val viewModel = ViewModelProvider(viewModelStoreOwner)[CellularFieldSettingsPageViewModel::class.java]

        binding.cellularFieldFrequencyRateSlider.addOnChangeListener { _, _, _ ->
            val factor = binding.cellularFieldFrequencyRateSlider.value
            viewModel.setCellularFieldFrequencyScale(factor)
        }
        viewModel.cellularFieldFrequencyScaleFactor
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { value ->
                if (binding.cellularFieldFrequencyRateSlider.value == value) return@onEach
                binding.cellularFieldFrequencyRateSlider.value = value
            }.launchIn(lifecycleOwner.lifecycleScope)

        binding.showFramesSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.isSimulationFramesEnabled(isChecked)
        }
        viewModel.isSimulationFramesEnabled
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { value ->
                if (binding.showFramesSwitch.isChecked == value) return@onEach
                binding.showFramesSwitch.isChecked = value
            }.launchIn(lifecycleOwner.lifecycleScope)

        binding.showGridSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.isGridEnabled(isChecked)
        }
        viewModel.isGridEnabled
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { value ->
                if (binding.showGridSwitch.isChecked == value) return@onEach
                binding.showGridSwitch.isChecked = value
            }.launchIn(lifecycleOwner.lifecycleScope)

        binding.showDebugInfoSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.isDebugInformationEnabled(isChecked)
        }
        viewModel.isDebugInformationEnabled
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { value ->
                if (binding.showDebugInfoSwitch.isChecked == value) return@onEach
                binding.showDebugInfoSwitch.isChecked = value
            }.launchIn(lifecycleOwner.lifecycleScope)
    }

}