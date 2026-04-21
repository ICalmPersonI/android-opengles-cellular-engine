package com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.transition.TransitionManager
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.cellular_field_fragment.dialog_fragment.color_picker.ColorPickerDialogFragment
import com.calmperson.cellular_field_fragment.databinding.EditCreateSimulationDialogFragmentBinding
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.EditCreateSimulationDialogFragmentViewModel.Companion.AVAILABLE_SIMULATION_HEIGHTS
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.EditCreateSimulationDialogFragmentViewModel.Companion.AVAILABLE_SIMULATION_WIDTHS
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.EditCreateSimulationDialogFragmentViewModel.Companion.LINEAR_GRADIENT_VALUE_FROM
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.EditCreateSimulationDialogFragmentViewModel.Companion.LINEAR_GRADIENT_VALUE_STEP_SIZE
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.EditCreateSimulationDialogFragmentViewModel.Companion.LINEAR_GRADIENT_VALUE_TO
import com.calmperson.resources.R
import com.calmperson.spatial_grid.api.SpatialGridContent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AndroidEntryPoint
class EditCreateSimulationDialogFragment : DialogFragment() {

    object Args {
        const val TOUCH_X = "touch_x"
        const val TOUCH_Y = "touch_y"
    }

    companion object {
        val TAG = EditCreateSimulationDialogFragment::class.simpleName!!
    }

    private val viewmodel: EditCreateSimulationDialogFragmentViewModel by viewModels()
    private lateinit var binding: EditCreateSimulationDialogFragmentBinding

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = EditCreateSimulationDialogFragmentBinding.inflate(inflater, container, false)

        childFragmentManager.setFragmentResultListener(ColorPickerDialogFragment.TAG, viewLifecycleOwner) { _, bundle ->
            val colorId = bundle.getInt(ColorPickerDialogFragment.Args.COLOR_ID)
            val color = bundle.getInt(ColorPickerDialogFragment.Args.COLOR)
            viewmodel.updateCellStateTableAt(colorId, color)
        }

        observeName()
        observeHeight()
        observeWidth()
        observeFieldInitialContent()
        observeLinearGradientSliderFirstValue()
        observeLinearGradientSliderSecondValue()
        observeCellStateTable()
        observeRuleList()

        setupSimulationNameTextInputLayout()
        setupSimulationWidthSelector()
        setupSimulationHeightSelector()
        setupFieldInitialContentSelector()
        setupRuleSelector()
        setupLinearGradientRangeSlider()
        setupCellStatePicker()
        setupButtons()

        return binding.root
    }

    private fun observeName() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewmodel.name.onEach { name ->
                    if (name == binding.simulationNameTextInputEditText.text.toString()) return@onEach
                    binding.simulationNameTextInputEditText.setText(name)
                }.catch { Log.e(TAG, "", it) }.launchIn(this)
            }
        }
    }

    private fun observeWidth() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewmodel.width.onEach { width ->
                    val curr =
                        binding.simulationWidthSelectorAutoCompleteTextView.toString().toIntOrNull()
                    if (curr == null || curr != width) {
                        binding.simulationWidthSelectorAutoCompleteTextView.setText(
                            width.toString(),
                            false
                        )
                    }
                }.catch { Log.e(TAG, "", it) }.launchIn(this)
            }
        }
    }

    private fun observeHeight() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewmodel.height.onEach { height ->
                    val curr = binding.simulationHeightSelectorAutoCompleteTextView.toString()
                        .toIntOrNull()
                    if (curr == null || curr != height) {
                        binding.simulationHeightSelectorAutoCompleteTextView.setText(
                            height.toString(),
                            false
                        )
                    }
                }.catch { Log.e(TAG, "", it) }.launchIn(this)
            }
        }
    }

    private fun observeFieldInitialContent() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewmodel.fieldSpatialGridContent.onEach { content ->
                    val curr =
                        SpatialGridContent.findOrNull(binding.fieldInitialContentSelectorAutoCompleteTextView.toString())
                    if (curr == null || curr != content) {
                        binding.fieldInitialContentSelectorAutoCompleteTextView.setText(
                            content.toString(),
                            false
                        )
                    }
                }.catch { Log.e(TAG, "", it) }.launchIn(this)
            }
        }
    }

    private fun observeLinearGradientSliderFirstValue() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewmodel.linearGradientRangeSliderFirstValue.onEach { value ->
                    val first = binding.linearGradientRangeSlider.slider.values[0]
                    val second = binding.linearGradientRangeSlider.slider.values[1]

                    if (first != value) {
                        binding.linearGradientRangeSlider.slider.values[0] = value
                    }

                    val (startColor, endColor) = viewmodel.lerp(first, second)
                    binding.linearGradientRangeSlider.setTrackBackground(
                        GradientDrawable(
                            GradientDrawable.Orientation.LEFT_RIGHT,
                            intArrayOf(startColor, endColor)
                        )
                    )
                }.catch { Log.e(TAG, "", it) }.launchIn(this)
            }
        }
    }

    private fun observeLinearGradientSliderSecondValue() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewmodel.linearGradientRangeSliderSecondValue.onEach { value ->
                    val first = binding.linearGradientRangeSlider.slider.values[0]
                    val second = binding.linearGradientRangeSlider.slider.values[1]

                    if (second != value) {
                        binding.linearGradientRangeSlider.slider.values[1] = value
                    }

                    val (startColor, endColor) = viewmodel.lerp(first, second)
                    binding.linearGradientRangeSlider.setTrackBackground(
                        GradientDrawable(
                            GradientDrawable.Orientation.LEFT_RIGHT,
                            intArrayOf(startColor, endColor)
                        )
                    )
                }.catch { Log.e(TAG, "", it) }.launchIn(this)
            }
        }
    }

    private fun observeCellStateTable() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewmodel.cellStateTable.onEach { table ->
                    binding.cellStatePicker.update(table)
                }.catch { Log.e(TAG, "", it) }.launchIn(this)
            }
        }
    }

    private fun observeRuleList() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewmodel.ruleList.onEach { list ->
                    val adapter = NoFilterArrayAdapter(
                        requireContext(),
                        com.calmperson.cellular_field_fragment.R.layout.drop_down_menu_item,
                        list
                    )
                    binding.ruleSelectorAutoCompleteTextView.setAdapter(adapter)
                }.catch { Log.e(TAG, "", it) }.launchIn(this)
            }
        }
    }

    private fun setupSimulationNameTextInputLayout() {
        binding.simulationNameTextInputEditText.doOnTextChanged { text, _, _, _ ->
            viewmodel.setName(text.toString())

            if (!binding.simulationNameTextInputLayout.isErrorEnabled) return@doOnTextChanged
            if (text != null && text.isNotBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.simulationNameTextInputLayout.isErrorEnabled = false
                binding.simulationNameTextInputLayout.error = null
            }
        }
    }

    private fun setupSimulationWidthSelector() {
        val adapter = NoFilterArrayAdapter(
            requireContext(),
            com.calmperson.cellular_field_fragment.R.layout.drop_down_menu_item,
            AVAILABLE_SIMULATION_WIDTHS
        )
        binding.simulationWidthSelectorAutoCompleteTextView.setAdapter(adapter)
        binding.simulationWidthSelectorAutoCompleteTextView.doOnTextChanged { text, _, _, _ ->
            val width = text.toString().toInt()
            viewmodel.setWidth(width)
        }
    }

    private fun setupSimulationHeightSelector() {
        val adapter = NoFilterArrayAdapter(
            requireContext(),
            com.calmperson.cellular_field_fragment.R.layout.drop_down_menu_item,
            AVAILABLE_SIMULATION_HEIGHTS
        )
        binding.simulationHeightSelectorAutoCompleteTextView.setAdapter(adapter)
        binding.simulationHeightSelectorAutoCompleteTextView.doOnTextChanged { text, _, _, _ ->
            val height = text.toString().toInt()
            viewmodel.setHeight(height)
        }
    }

    private fun setupFieldInitialContentSelector() {
        binding.fieldInitialContentSelectorAutoCompleteTextView.doOnTextChanged { text, _, _, _ ->
            val value = SpatialGridContent.valueOf(text.toString())
            viewmodel.setInitialContent(value)

        }

        val items = SpatialGridContent.entries.map(SpatialGridContent::toString)
        val adapter = NoFilterArrayAdapter(
            requireContext(),
            com.calmperson.cellular_field_fragment.R.layout.drop_down_menu_item,
            items
        )
        binding.fieldInitialContentSelectorAutoCompleteTextView.setAdapter(adapter)
    }

    private fun setupRuleSelector() {
        binding.ruleSelectorAutoCompleteTextView.doOnTextChanged { text, _, _, _ ->
            viewmodel.setRule(text.toString())
        }
    }

    private fun setupLinearGradientRangeSlider() = with(binding.linearGradientRangeSlider.slider) {
        valueFrom = LINEAR_GRADIENT_VALUE_FROM
        valueTo = LINEAR_GRADIENT_VALUE_TO
        stepSize = LINEAR_GRADIENT_VALUE_STEP_SIZE
        values = listOf(LINEAR_GRADIENT_VALUE_FROM, LINEAR_GRADIENT_VALUE_TO)

        addOnChangeListener { _, _, fromUser ->
            if (!fromUser) return@addOnChangeListener

            val values = values
            val first = values[0]
            val second = values[1]
            viewmodel.setLinearGradientRangeSliderFirstValue(first)
            viewmodel.setLinearGradientRangeSliderSecondValue(second)

            val (startColor, endColor) = viewmodel.lerp(first, second)
            viewmodel.updateCellStateTable(startColor, endColor)
        }
    }

    private fun setupCellStatePicker() {
        binding.cellStatePicker.setOnItemClickListener { id, color ->
            val dialog = ColorPickerDialogFragment()
            dialog.arguments = Bundle().apply {
                putInt(ColorPickerDialogFragment.Args.COLOR_ID, id)
                putInt(ColorPickerDialogFragment.Args.COLOR, color)
            }
            dialog.show(childFragmentManager, ColorPickerDialogFragment.TAG)
        }
    }

    private fun setupButtons() {
        binding.confirmButton.setOnClickListener {
            val name = binding.simulationNameTextInputEditText.text
            if (name == null || name.isBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.simulationNameTextInputLayout.isErrorEnabled = true
                binding.simulationNameTextInputLayout.error = requireContext().resources.getString(R.string.empty_simulation_name_field_error)
                return@setOnClickListener
            }

            val args = requireArguments()
            val x = args.getInt(Args.TOUCH_X)
            val y = args.getInt(Args.TOUCH_Y)
            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                viewmodel.createSimulation(x, y)
            }

            dismiss()
        }

        binding.cancelButton.setOnClickListener {
            dismiss()
        }
    }

}