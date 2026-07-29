package com.calmperson.cellular_field_fragment.simulation_context_panel.draw_mode_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.findViewTreeViewModelStoreOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelDrawModePaneCellBrushSizeSliderBinding
import com.google.android.material.slider.Slider
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class CellBrushSizeSlider @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    companion object {
        private val TAG = CellBrushSizeSlider::class.simpleName

        private const val CELL_BRUSH_SIZE_SLIDER_VALUE_FROM = 1f
        private const val CELL_BRUSH_SIZE_SLIDER_VALUE_TO = 10f
        private const val CELL_BRUSH_SIZE_SLIDER_VALUE_STEP_SIZE = 1f
    }

    private val binding = SimulationContextPanelDrawModePaneCellBrushSizeSliderBinding.inflate(
        LayoutInflater.from(context),
        this
    )

    init {
        binding.cellBrushSizeSlider.valueFrom = CELL_BRUSH_SIZE_SLIDER_VALUE_FROM
        binding.cellBrushSizeSlider.valueTo = CELL_BRUSH_SIZE_SLIDER_VALUE_TO
        binding.cellBrushSizeSlider.stepSize = CELL_BRUSH_SIZE_SLIDER_VALUE_STEP_SIZE
        binding.cellBrushSizeSlider.value = CELL_BRUSH_SIZE_SLIDER_VALUE_FROM
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        val lifecycleOwner = findViewTreeLifecycleOwner() ?: throw IllegalStateException()
        val viewModelStoreOwner = findViewTreeViewModelStoreOwner() ?: throw IllegalStateException()
        val viewModel = ViewModelProvider(viewModelStoreOwner)[DrawModePaneViewModel::class.java]

        binding.cellBrushSizeSlider.addOnChangeListener { _: Slider?, value: Float, _: Boolean ->
            viewModel.setCellBrushSizeSliderValue(value)
        }
        viewModel.cellBrushSizeSliderValue
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { value ->
                scaleCellBrushSizeView()
                if (binding.cellBrushSizeSlider.value != value) {
                    binding.cellBrushSizeSlider.value = value
                }
            }.launchIn(lifecycleOwner.lifecycleScope)
    }

    fun cellBrushSizeViewColor(color: Int) {
        binding.cellBrushSizeView.setCardBackgroundColor(color)
    }

    private fun scaleCellBrushSizeView() {
        val min = binding.cellBrushSizeSlider.valueFrom - 1
        val max = binding.cellBrushSizeSlider.valueTo
        val scaleFactor = ((binding.cellBrushSizeSlider.value - min) / (max - min))
        binding.cellBrushSizeView.scaleX = scaleFactor
        binding.cellBrushSizeView.scaleY = scaleFactor
    }

}