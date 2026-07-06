package com.calmperson.rule_registry.rule_view_fragment.impl.edit_name_dialog

import android.os.Bundle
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
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view_fragment.impl.RuleViewFragmentViewModel
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.EditRuleNameDialogFragmentBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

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

        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.name.onEach { name ->
                    if (name == binding.ruleNameTextInputEditText.text.toString()) return@onEach
                    binding.ruleNameTextInputEditText.setText(name)
                }.catch { Log.e(TAG, "", it) }.launchIn(this)
            }
        }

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

        binding.cancelButton.setOnClickListener {
            dismiss()
        }

        return binding.root
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

}