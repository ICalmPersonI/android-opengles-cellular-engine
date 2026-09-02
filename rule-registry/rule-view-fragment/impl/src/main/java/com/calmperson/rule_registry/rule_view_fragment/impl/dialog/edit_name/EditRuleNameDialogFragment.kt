package com.calmperson.rule_registry.rule_view_fragment.impl.dialog.edit_name

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view_fragment.impl.RuleViewFragmentViewModel
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.EditRuleNameDialogFragmentBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class EditRuleNameDialogFragment : DialogFragment() {

    companion object {
        val TAG = EditRuleNameDialogFragment::class.simpleName!!
    }

    private val viewmodel: EditRuleNameDialogFragmentViewModel by viewModels()
    private val parentViewModel: RuleViewFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })

    private var _binding: EditRuleNameDialogFragmentBinding? = null
    private val binding: EditRuleNameDialogFragmentBinding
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
        _binding = EditRuleNameDialogFragmentBinding.inflate(inflater, container, false)

        viewmodel.setName(parentViewModel.rule.value?.name ?: throw IllegalStateException())

        viewmodel.name
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { name ->
                if (name == binding.ruleNameTextInputEditText.text.toString()) return@onEach
                binding.ruleNameTextInputEditText.setText(name)
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        binding.ruleNameTextInputEditText.doOnTextChanged { text, _, _, _ ->
            viewmodel.setName(text.toString())

            if (!binding.ruleNameTextInputLayout.isErrorEnabled) return@doOnTextChanged
            if (text != null && text.isNotBlank()) {
                binding.ruleNameTextInputLayout.isErrorEnabled = false
                binding.ruleNameTextInputLayout.error = null
            }
        }

        binding.confirmButton.setOnClickListener {
            if (viewmodel.name.value.isBlank()) {
                binding.ruleNameTextInputLayout.isErrorEnabled = true
                binding.ruleNameTextInputLayout.error = requireContext().resources.getString(R.string.empty_field_error)
                return@setOnClickListener
            }
            parentViewModel.setName(viewmodel.name.value)
            dismiss()
        }

        return binding.root
    }

    override fun onDestroyView()  {
        super.onDestroyView()
        _binding = null
    }

}