package com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.transition.TransitionManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_field_fragment.cell_state_picker.CellStatePicker
import com.calmperson.cellular_field_fragment.colorful_slider.ColorfulRangeSlider
import com.calmperson.cellular_field_fragment.no_filter_array_adapter.NoFilterArrayAdapter
import com.calmperson.cellular_field_fragment.dialog_fragment.color_picker.ColorPickerDialogFragment
import com.calmperson.cellular_field_fragment.databinding.EditCreateSimulationDialogFragmentBinding
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.EditCreateSimulationDialogFragmentViewModel.Companion.AVAILABLE_SIMULATION_HEIGHTS
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.EditCreateSimulationDialogFragmentViewModel.Companion.AVAILABLE_SIMULATION_WIDTHS
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.EditCreateSimulationDialogFragmentViewModel.Companion.SPATIAL_GRID_FIELD_CONTENTS
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.EditCreateSimulationDialogFragmentViewModel.Companion.LINEAR_GRADIENT_VALUE_FROM
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.EditCreateSimulationDialogFragmentViewModel.Companion.LINEAR_GRADIENT_VALUE_STEP_SIZE
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.EditCreateSimulationDialogFragmentViewModel.Companion.LINEAR_GRADIENT_VALUE_TO
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.selector_item.FieldInitialContentSelectorItem
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.selector_item.HeightSelectorItem
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.selector_item.RuleSelectorItem
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.selector_item.WidthSelectorItem
import com.calmperson.resources.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi

@AndroidEntryPoint
class EditCreateSimulationDialogFragment : DialogFragment() {

    object Args {
        const val TOUCH_X = "touch_x"
        const val TOUCH_Y = "touch_y"

        const val SIMULATION_ID = "simulation_id"
        const val RUN_AS_EDIT_SIMULATION = "run_as_edit_simulation"

        const val MAX_TEXTURE_SIZE = "max_texture_size"
    }

    companion object {
        val TAG = EditCreateSimulationDialogFragment::class.simpleName!!
    }

    private val viewmodel: EditCreateSimulationDialogFragmentViewModel by viewModels()
    private var _binding: EditCreateSimulationDialogFragmentBinding? = null
    private val binding: EditCreateSimulationDialogFragmentBinding
        get() = _binding ?: throw IllegalStateException()

    private var _maxTextureSize: Int? = null
    private val maxTextureSize: Int
        get() = _maxTextureSize ?: throw IllegalStateException()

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
        _binding = EditCreateSimulationDialogFragmentBinding.inflate(inflater, container, false)

        val args = requireArguments()

        _maxTextureSize = args.getInt(Args.MAX_TEXTURE_SIZE)

        if (args.getBoolean(Args.RUN_AS_EDIT_SIMULATION)) {
            val simulationId = args.getLong(Args.SIMULATION_ID)
            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                viewmodel.setAll(simulationId)
            }
            binding.simulationWidthSelector.isEnabled = false
            binding.simulationHeightSelector.isEnabled = false
        }

        childFragmentManager.setFragmentResultListener(ColorPickerDialogFragment.TAG, viewLifecycleOwner) { _, bundle ->
            val colorId = bundle.getInt(ColorPickerDialogFragment.Args.COLOR_ID)
            val color = bundle.getInt(ColorPickerDialogFragment.Args.COLOR)
            viewmodel.updateCellStateTableAt(colorId, color)
        }

        observeName()
        observeHeightSelectorItem()
        observeWidthSelectorItem()
        observeFieldInitialContentSelectorItem()
        observeLinearGradientSliderLeftValue()
        observeLinearGradientSliderRightValue()
        observeCellStateTable()
        observeRuleSelectorItemList()
        observeRuleSelectorItem()

        setupSimulationNameTextInputLayout()
        setupSimulationWidthSelector()
        setupSimulationHeightSelector()
        setupFieldInitialContentSelector()
        setupRuleSelector()
        binding.linearGradientRangeSlider.setup()
        binding.cellStatePicker.setup()
        setupButtons()

        return binding.root
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    private fun observeName() {
        viewmodel.name
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { name ->
                if (name == binding.simulationNameTextInputEditText.text.toString()) return@onEach
                binding.simulationNameTextInputEditText.setText(name)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeWidthSelectorItem() {
        viewmodel.widthSelectorItem
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .map { item -> item.text.asString(requireContext()) }
            .onEach { text ->
                if (binding.simulationWidthSelectorAutoCompleteTextView.text.toString() == text) return@onEach
                binding.simulationWidthSelectorAutoCompleteTextView.setText(text)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeHeightSelectorItem() {
        viewmodel.heightSelectorItem
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .map { item -> item.text.asString(requireContext()) }
            .onEach { text ->
                if (binding.simulationHeightSelectorAutoCompleteTextView.text.toString() == text) return@onEach
                binding.simulationHeightSelectorAutoCompleteTextView.setText(text)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeFieldInitialContentSelectorItem() {
        viewmodel.fieldInitialContentSelectorItem
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .map { item -> item.text.asString(requireContext()) }
            .onEach { text ->
                if (binding.fieldInitialContentSelectorAutoCompleteTextView.text.toString() == text) return@onEach
                binding.fieldInitialContentSelectorAutoCompleteTextView.setText(text)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeRuleSelectorItem() {
        viewmodel.ruleSelectorCurrentItem
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .filterNotNull()
            .map { item -> item.text.asString(requireContext()) }
            .onEach { text ->
                if (binding.ruleSelectorAutoCompleteTextView.text.toString() == text) return@onEach
                binding.ruleSelectorAutoCompleteTextView.setText(text)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeLinearGradientSliderLeftValue() {
        viewmodel.linearGradientRangeSliderLeftValue
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { value ->
                val (left, right) = binding.linearGradientRangeSlider.values

                if (left != value) {
                    binding.linearGradientRangeSlider.setLeftValue(value)
                }

                val (startColor, endColor) = viewmodel.lerp(left, right)
                binding.linearGradientRangeSlider.setTrackBackground(
                    GradientDrawable(
                        GradientDrawable.Orientation.LEFT_RIGHT,
                        intArrayOf(startColor, endColor)
                    )
                )
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeLinearGradientSliderRightValue() {
        viewmodel.linearGradientRangeSliderRightValue
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { value ->
                val (left, right) = binding.linearGradientRangeSlider.values

                if (right != value) {
                    binding.linearGradientRangeSlider.setRightValue(value)
                }

                val (startColor, endColor) =  viewmodel.lerp(left, right)
                binding.linearGradientRangeSlider.setTrackBackground(
                    GradientDrawable(
                        GradientDrawable.Orientation.LEFT_RIGHT,
                        intArrayOf(startColor, endColor)
                    )
                )
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeCellStateTable() {
        viewmodel.cellStateTable
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { table ->
                binding.cellStatePicker.update(table)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeRuleSelectorItemList() {
        viewmodel.rules
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { list ->
                val adapter = NoFilterArrayAdapter(
                    requireContext(),
                    R.layout.drop_down_menu_item,
                    list
                )
                binding.ruleSelectorAutoCompleteTextView.setAdapter(adapter)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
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
        binding.simulationWidthSelectorAutoCompleteTextView.setOnItemClickListener { parent, _, position, _ ->
            val item = parent.adapter.getItem(position) as WidthSelectorItem
            viewmodel.setWidthSelectorItem(item)
            binding.simulationWidthSelectorAutoCompleteTextView.setText(item.text.asString(requireContext()))
        }
        val adapter = NoFilterArrayAdapter(
            requireContext(),
            R.layout.drop_down_menu_item,
            AVAILABLE_SIMULATION_WIDTHS.takeLastWhile { it.value <= maxTextureSize }
        )
        binding.simulationWidthSelectorAutoCompleteTextView.setAdapter(adapter)
    }

    private fun setupSimulationHeightSelector() {
        binding.simulationHeightSelectorAutoCompleteTextView.setOnItemClickListener { parent, _, position, _ ->
            val item = parent.adapter.getItem(position) as HeightSelectorItem
            viewmodel.setHeightSelectorItem(item)
            binding.simulationHeightSelectorAutoCompleteTextView.setText(item.text.asString(requireContext()))
        }
        val adapter = NoFilterArrayAdapter(
            requireContext(),
            R.layout.drop_down_menu_item,
            AVAILABLE_SIMULATION_HEIGHTS.takeLastWhile { it.value <= maxTextureSize }
        )
        binding.simulationHeightSelectorAutoCompleteTextView.setAdapter(adapter)
    }

    private fun setupFieldInitialContentSelector() {
        binding.fieldInitialContentSelectorAutoCompleteTextView.setOnItemClickListener { parent, _, position, _ ->
            val item = parent.adapter.getItem(position) as FieldInitialContentSelectorItem
            viewmodel.setFieldInitialContentSelectorItem(item)
            binding.fieldInitialContentSelectorAutoCompleteTextView.setText(item.text.asString(requireContext()))
        }

        val adapter = NoFilterArrayAdapter(
            requireContext(),
            R.layout.drop_down_menu_item,
            SPATIAL_GRID_FIELD_CONTENTS
        )
        binding.fieldInitialContentSelectorAutoCompleteTextView.setAdapter(adapter)
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun setupRuleSelector() {
        binding.ruleSelectorAutoCompleteTextView.setOnItemClickListener { parent, _, position, _ ->
            if (binding.ruleSelector.isErrorEnabled) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.ruleSelector.isErrorEnabled = false
                binding.ruleSelector.error = null
            }

            val item = parent.adapter.getItem(position) as RuleSelectorItem
            viewmodel.setRuleSelectorItem(item)
            binding.ruleSelectorAutoCompleteTextView.setText(item.text.asString(requireContext()))
        }
    }

    private fun ColorfulRangeSlider.setup(){
        setBounds(
            valueFrom = LINEAR_GRADIENT_VALUE_FROM,
            valueTo = LINEAR_GRADIENT_VALUE_TO,
            stepSize = LINEAR_GRADIENT_VALUE_STEP_SIZE
        )

        setLeftValue(LINEAR_GRADIENT_VALUE_FROM)
        setRightValue(LINEAR_GRADIENT_VALUE_TO)

        addOnChangeListener { _, fromUser ->
            if (!fromUser) return@addOnChangeListener

            val (left, right) = values
            viewmodel.setLinearGradientRangeSliderLeftValue(left)
            viewmodel.setLinearGradientRangeSliderRightValue(right)

            val (startColor, endColor) = viewmodel.lerp(left, right)
            viewmodel.updateCellStateTable(startColor, endColor)
        }
    }

    private fun CellStatePicker.setup() {
        setOnItemClickListener { id, color ->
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
            val name = viewmodel.name.value
            if (name.isBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.simulationNameTextInputLayout.isErrorEnabled = true
                binding.simulationNameTextInputLayout.error = resources.getString(R.string.empty_field_error)
                return@setOnClickListener
            }

            val rule = viewmodel.ruleSelectorCurrentItem.value
            if (rule == null) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.ruleSelector.isErrorEnabled = true
                binding.ruleSelector.error = resources.getString(R.string.empty_field_error)
                return@setOnClickListener
            }

            val args = requireArguments()

            if (args.getBoolean(Args.RUN_AS_EDIT_SIMULATION)) {
                val simId = args.getLong(Args.SIMULATION_ID)
                viewLifecycleOwner.lifecycle.coroutineScope.launch {
                    viewmodel.updateSimulation(simId)
                }
            } else {
                val x = args.getInt(Args.TOUCH_X)
                val y = args.getInt(Args.TOUCH_Y)
                viewLifecycleOwner.lifecycle.coroutineScope.launch {
                    viewmodel.createSimulation(x, y)
                }
            }

            dismiss()
        }

        binding.cancelButton.setOnClickListener {
            dismiss()
        }
    }

}