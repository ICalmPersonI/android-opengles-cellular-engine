package com.calmperson.cellular_field_fragment.arc_fab_menu

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.arc_fab_menu.ButtonConfig
import com.calmperson.cellular_field_fragment.CellularFieldFragment
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.R
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch


class ToolsArcFabMenu(
    fragment: CellularFieldFragment,
    binding: CellularFieldFragmentBinding,
    viewModel: CellularFieldFragmentViewModel
)  {

    companion object {
        private val TAG = ToolsArcFabMenu::class.simpleName
    }

    val pauseResumeButton: ButtonConfig = ButtonConfig(
        iconId =  R.drawable.pause,
        onClick = {
            with(viewModel) {
                //if (isRunning.value) stop() else start()
            }
        }
    )

    val openCellSizeBrushSliderPanelButton: ButtonConfig = ButtonConfig(
        iconId = R.drawable.cell_size_brush,
        onClick = {
            with(binding.cellBrushSizeSliderPanel) {
                if (isOpen()) close() else open()
            }
        }
    )

    val openUpdateRateSliderPanelButton: ButtonConfig = ButtonConfig(
        iconId = R.drawable.speed,
        onClick = {
            with(binding.updateRateSliderPanel) {
                if (isOpen()) close() else open()
            }
        }
    )

    val observeIsRunning: () -> Job = {
        fragment.viewLifecycleOwner.lifecycleScope.launch {
            fragment.repeatOnLifecycle(Lifecycle.State.STARTED) {

            }
        }
    }

    init {
        binding.toolsArcFabMenu.setButtons(
            listOf(
                pauseResumeButton,
                openCellSizeBrushSliderPanelButton,
                openUpdateRateSliderPanelButton
            )
        )
    }
}
