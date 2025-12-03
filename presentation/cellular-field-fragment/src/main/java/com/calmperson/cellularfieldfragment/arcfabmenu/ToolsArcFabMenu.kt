package com.calmperson.cellularfieldfragment.arcfabmenu

import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.arcfabmenu.ButtonConfig
import com.calmperson.cellularfieldfragment.CellularFieldFragment
import com.calmperson.cellularfieldfragment.CellularFieldFragmentViewModel
import com.calmperson.cellularfieldfragment.R
import com.calmperson.cellularfieldfragment.databinding.CellularFieldFragmentBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch


public class ToolsArcFabMenu(
    fragment: CellularFieldFragment,
    binding: CellularFieldFragmentBinding,
    viewModel: CellularFieldFragmentViewModel
)  {

    public companion object {
        private val TAG = ToolsArcFabMenu::class.simpleName
    }

    public val pauseResumeButton: ButtonConfig = ButtonConfig(
        iconId = if (viewModel.isRunning.value) R.drawable.pause else R.drawable.play,
        onClick = {
            with(viewModel) {
                //if (isRunning.value) stop() else start()
            }
        }
    )

    public val openCellSizeBrushSliderPanelButton: ButtonConfig = ButtonConfig(
        iconId = R.drawable.cell_size_brush,
        onClick = {
            with(binding.cellBrushSizeSliderPanel) {
                if (isOpen()) close() else open()
            }
        }
    )

    public val openUpdateRateSliderPanelButton: ButtonConfig = ButtonConfig(
        iconId = R.drawable.speed,
        onClick = {
            with(binding.updateRateSliderPanel) {
                if (isOpen()) close() else open()
            }
        }
    )

    public val observeIsRunning: () -> Job = {
        fragment.viewLifecycleOwner.lifecycleScope.launch {
            fragment.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.isRunning
                    .onEach { isRunning ->
                        binding.toolsArcFabMenu.edit(
                            index = 0,
                            config = pauseResumeButton.copy(
                                iconId = if (isRunning) R.drawable.pause else R.drawable.play,
                                onClick = pauseResumeButton.onClick
                            )
                        )
                    }.catch { Log.e(TAG, "", it) }
                    .launchIn(this)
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
