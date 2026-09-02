package com.calmperson.rule_registry.rule_list_fragment.create_rule_dialog

import android.os.Bundle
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
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_list_fragment.RuleListItem
import com.calmperson.rule_registry.rule_list_fragment.databinding.CreateRuleDialogFragmentBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.getValue
import kotlin.text.isNotBlank
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@AndroidEntryPoint
class CreateRuleDialogFragment : DialogFragment() {

    companion object {
        val TAG = CreateRuleDialogFragment::class.simpleName!!
    }

    private val viewmodel: CreateRuleDialogFragmentViewModel by viewModels()

    private var _binding: CreateRuleDialogFragmentBinding? = null
    private val binding: CreateRuleDialogFragmentBinding
        get() = _binding ?: throw IllegalStateException()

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
        _binding = CreateRuleDialogFragmentBinding.inflate(inflater, container, false)

        observeRuleName()
        setupRuleNameTextInputLayout()

        observeRuleList()
        setupRuleSelector()

        binding.confirmButton.setOnClickListener {
            if (viewmodel.name.value.isBlank()) {
                binding.ruleNameTextInputLayout.isErrorEnabled = true
                binding.ruleNameTextInputLayout.error = requireContext().resources.getString(R.string.empty_field_error)
                return@setOnClickListener
            }
            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                viewmodel.create()
            }
            dismiss()
        }

        binding.cancelButton.setOnClickListener {
            dismiss()
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun observeRuleName() {
        viewmodel.name
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { name ->
                if (name == binding.ruleNameTextInputEditText.text.toString()) return@onEach
                binding.ruleNameTextInputEditText.setText(name)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun setupRuleNameTextInputLayout() {
        binding.ruleNameTextInputEditText.doOnTextChanged { text, _, _, _ ->
            viewmodel.setName(text.toString())

            if (!binding.ruleNameTextInputLayout.isErrorEnabled) return@doOnTextChanged
            if (text != null && text.isNotBlank()) {
                binding.ruleNameTextInputLayout.isErrorEnabled = false
                binding.ruleNameTextInputLayout.error = null
            }
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    private val noBaseItem by lazy {
        RuleListItem(
            id = Uuid.random(),
            name = requireContext().resources.getString(R.string.blank_rule),
            isValid = true
        )
    }

    private fun observeRuleList() {
        viewmodel.ruleList
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { list ->
                val adapter = RuleListItemArrayAdapter(
                    requireContext(),
                    R.layout.drop_down_menu_item,
                    listOf(noBaseItem) + list
                )
                binding.baseOnRuleAutoCompleteTextView.setAdapter(adapter)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun setupRuleSelector() {
        binding.baseOnRuleAutoCompleteTextView.setOnItemClickListener { parent, view, position, id ->
            val selectedItem = parent.getItemAtPosition(position) as RuleListItem
            if (selectedItem === noBaseItem) {
                viewmodel.setItem(null)
            } else {
                viewmodel.setItem(selectedItem)
            }
        }
    }

}