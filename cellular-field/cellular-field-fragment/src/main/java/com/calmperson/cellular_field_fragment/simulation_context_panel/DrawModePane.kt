package com.calmperson.cellular_field_fragment.simulation_context_panel

import androidx.fragment.app.findFragment
import com.calmperson.cellular_field_fragment.CellularFieldFragment
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.cell_state_picker.CellStatePickerDialogFragment
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelDrawModePaneBinding

class DrawModePane(private val binding: SimulationContextPanelDrawModePaneBinding) {

    fun setup(viewModel: CellularFieldFragmentViewModel) {
        binding.cellStateId.root.setOnClickListener { v ->
            val dialog = CellStatePickerDialogFragment()
            val fragment = v.findFragment<CellularFieldFragment>()
            dialog.show(fragment.childFragmentManager, "MyDialog")
        }
        setupCellBrushSize(viewModel)
    }

    fun setSelectedStateId(id: Int, color: Int) {
        binding.cellStateId.cellStateIdTextView.text = id.toString()
        binding.cellStateId.root.setCardBackgroundColor(color)
    }

    private fun setupCellBrushSize(viewModel: CellularFieldFragmentViewModel) {
        binding.cellBrushSize = viewModel.cellBrushSize
        binding.cellBrushSizeSlider.valueFrom = 1f
        binding.cellBrushSizeSlider.valueTo = 10f
        binding.cellBrushSizeSlider.stepSize = 1f
    }

}