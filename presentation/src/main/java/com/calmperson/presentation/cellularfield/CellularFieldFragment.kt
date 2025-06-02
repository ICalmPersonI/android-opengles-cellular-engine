package com.calmperson.presentation.cellularfield

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.badlogic.gdx.backends.android.AndroidFragmentApplication
import com.calmperson.arcfabmenu.ButtonConfig
import com.calmperson.presentation.R
import com.calmperson.presentation.databinding.CellularFieldFragmentBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CellularFieldFragment : Fragment(), AndroidFragmentApplication.Callbacks {

    companion object {
        private val TAG = this::class.simpleName
    }

    private lateinit var binding: CellularFieldFragmentBinding

    private val viewModel: CellularFieldFragmentViewModel by viewModels()

    private val fieldInteractionMenuIcons = listOf(
        R.drawable.move,
        R.drawable.pencil
    )
    private lateinit var fieldInteractionMenuButtons: List<ButtonConfig>

    private val toolsMenuIcons = listOf(
        R.drawable.pause,
        R.drawable.play
    )
    private lateinit var toolsMenuButtons: List<ButtonConfig>

    override fun onAttach(context: Context) {
        super.onAttach(context)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = CellularFieldFragmentBinding.inflate(inflater, container, false)

        setupFieldInteractionArcFabMenu()
        setupToolsArcFabMenu()
        observeIsRunning()

        binding.cellBrushSizeSlider.addOnChangeListener { _, value, _ ->
            viewModel.cellBrushSize = value.toInt()
        }

        return binding.root
    }

    private fun setupFieldInteractionArcFabMenu() {
        fieldInteractionMenuButtons = listOf(
            ButtonConfig(
                iconId = fieldInteractionMenuIcons[0],
                onClick = {
                    viewModel.fieldMode = FieldMode.MOVE
                    binding.fieldInteractionArcFabMenu.setRootButtonIcon(fieldInteractionMenuIcons[0])
                    binding.fieldInteractionArcFabMenu.close()
                }
            ),
            ButtonConfig(
                iconId = fieldInteractionMenuIcons[1],
                onClick = {
                    viewModel.fieldMode = FieldMode.DRAW
                    binding.fieldInteractionArcFabMenu.setRootButtonIcon(fieldInteractionMenuIcons[1])
                    binding.fieldInteractionArcFabMenu.close()
                }
            )
        )

        if (viewModel.fieldMode == FieldMode.MOVE) {
            binding.fieldInteractionArcFabMenu.setRootButtonIcon(fieldInteractionMenuIcons[0])
        } else {
            binding.fieldInteractionArcFabMenu.setRootButtonIcon(fieldInteractionMenuIcons[1])
        }

        binding.fieldInteractionArcFabMenu.setButtons(fieldInteractionMenuButtons)
    }

    private fun setupToolsArcFabMenu() {
        toolsMenuButtons = listOf(
            ButtonConfig(
                iconId = fieldInteractionMenuIcons[0],
                onClick = {
                    viewModel.fieldMode = FieldMode.DRAW
                    binding.fieldInteractionArcFabMenu.setRootButtonIcon(fieldInteractionMenuIcons[1])
                    binding.fieldInteractionArcFabMenu.close()
                }
            ),
            ButtonConfig(
                iconId = fieldInteractionMenuIcons[0],
                onClick = {
                    viewModel.fieldMode = FieldMode.DRAW
                    binding.fieldInteractionArcFabMenu.setRootButtonIcon(fieldInteractionMenuIcons[1])
                    binding.fieldInteractionArcFabMenu.close()
                }
            ),
            ButtonConfig(
                iconId = fieldInteractionMenuIcons[1],
                onClick = {
                    viewModel.fieldMode = FieldMode.DRAW
                    binding.fieldInteractionArcFabMenu.setRootButtonIcon(fieldInteractionMenuIcons[1])
                    binding.fieldInteractionArcFabMenu.close()
                }
            ),
            ButtonConfig(
                iconId = fieldInteractionMenuIcons[1],
                onClick = {
                    viewModel.fieldMode = FieldMode.DRAW
                    binding.fieldInteractionArcFabMenu.setRootButtonIcon(fieldInteractionMenuIcons[1])
                    binding.fieldInteractionArcFabMenu.close()
                }
            )
        )
        binding.toolsArcFabMenu.setButtons(toolsMenuButtons)
    }

    private fun observeIsRunning() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.isRunning
                    .onEach { isRunning ->
                        /*
                        binding.toolsArcFabMenu.edit(
                            index = 0,
                            config = toolsMenuButtons[0].copy(
                                iconId = if (isRunning) toolsMenuIcons[0] else toolsMenuIcons[1]
                            )
                        )

                         */
                    }.catch { Log.e(TAG, "", it) }
                    .launchIn(this)
            }
        }
    }

    override fun exit() {

    }
}