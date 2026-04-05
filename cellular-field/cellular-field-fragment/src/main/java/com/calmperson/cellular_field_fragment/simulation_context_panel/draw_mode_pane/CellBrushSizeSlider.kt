package com.calmperson.cellular_field_fragment.simulation_context_panel.draw_mode_pane

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelDrawModePaneCellBrushSizeSliderBinding
import com.google.android.material.slider.Slider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class CellBrushSizeSlider @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    companion object {
        private val TAG = CellBrushSizeSlider::class.simpleName
    }

    private val binding = SimulationContextPanelDrawModePaneCellBrushSizeSliderBinding.inflate(
        LayoutInflater.from(context),
        this
    )

    init {
        binding.cellBrushSizeSlider.valueFrom = 1f
        binding.cellBrushSizeSlider.valueTo = 10f
        binding.cellBrushSizeSlider.stepSize = 1f
        binding.cellBrushSizeSlider.value = 1f
    }

    fun bindCellBrushSizeStateFlow(stateFlow: MutableStateFlow<Float>) {
        val slider = binding.cellBrushSizeSlider
        slider.addOnChangeListener { _: Slider?, value: Float, _: Boolean ->
            stateFlow.value = value
        }

        post {
            val viewLifecycleOwner = slider.findViewTreeLifecycleOwner()?.lifecycleScope
            viewLifecycleOwner?.let { owner ->
                stateFlow.onEach { value ->
                    scaleCellBrushSizeView()
                    if (slider.value != value) {
                        slider.value = value
                    }
                }.catch {
                    Log.e(TAG, "", it)
                }.launchIn(owner)
            } ?: run {
                throw IllegalStateException("ViewLifecycleOwner is null")
            }
        }
    }

    private fun scaleCellBrushSizeView() {
        val min = binding.cellBrushSizeSlider.valueFrom - 1
        val max = binding.cellBrushSizeSlider.valueTo
        val scaleFactor = ((binding.cellBrushSizeSlider.value - min) / (max - min))
        binding.cellBrushSizeSliderView.scaleX = scaleFactor
        binding.cellBrushSizeSliderView.scaleY = scaleFactor
    }

    fun setValue(value: Float) {
        binding.cellBrushSizeSlider.value = value
    }

    fun cellBrushSizeViewColor(color: Int) {
        binding.cellBrushSizeSliderView.setBackgroundColor(color)
    }

}