package com.calmperson.cellular_field_fragment.top_panel

import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.databinding.TopPanelDrawModeSlidersPaneBinding

class DrawModeSlidersPane(private val binding: TopPanelDrawModeSlidersPaneBinding) {

    fun setupCellBrushSize(viewModel: CellularFieldFragmentViewModel) {
        binding.cellBrushSize = viewModel.cellBrushSize
        binding.cellBrushSizeSlider.valueFrom = 1f
        binding.cellBrushSizeSlider.valueTo = 10f
        binding.cellBrushSizeSlider.stepSize = 1f
    }

    fun setupCellBrushStateId(viewModel: CellularFieldFragmentViewModel) {
        binding.cellBrushStateId = viewModel.cellBrushStateId
        binding.cellStateIdSlider.valueFrom = 0f
        binding.cellStateIdSlider.valueTo = 255f
        binding.cellStateIdSlider.stepSize = 1f
    }

}