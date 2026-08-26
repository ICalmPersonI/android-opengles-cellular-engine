package com.calmperson.rule_registry.rule_view_fragment.impl.constant_context_dialog

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.transition.TransitionManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.core.view.marginBottom
import androidx.core.view.marginTop
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view_fragment.impl.RuleViewFragmentViewModel
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.ConstantContextDialogBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlin.text.toIntOrNull
import kotlin.toString

class ConstantContextDialog : BottomSheetDialogFragment() {

    companion object {
        val TAG = ConstantContextDialog::class.simpleName!!
    }

    var onDismissCallback: (() -> Unit)? = null

    private val viewmodel: ConstantContextDialogViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private val parentViewmodel: RuleViewFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })

    private var _binding: ConstantContextDialogBinding? = null
    private val binding: ConstantContextDialogBinding
        get() = _binding ?: throw IllegalStateException()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            dismissAllowingStateLoss()
        }
    }

    override fun onStart() {
        super.onStart()

        fun View.totalHeight(): Int = height + marginTop + marginBottom

        val dialog = dialog as? BottomSheetDialog ?: return
        val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet) ?: return
        val behavior = BottomSheetBehavior.from(bottomSheet)

        binding.root.post {
            val desiredPeekHeight = binding.root.totalHeight()

            behavior.peekHeight = desiredPeekHeight

            behavior.state = BottomSheetBehavior.STATE_COLLAPSED
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ConstantContextDialogBinding.inflate(inflater, container, false)

        observeName()
        observeValue()

        setupNameTextInputLayout()
        setupValueTextInputLayout()

        binding.confirmButton.setOnClickListener {
            if (binding.constantNameInputEditText.text.toString().isBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.constantNameInputLayout.error = requireContext().getString(R.string.empty_field_error)
                return@setOnClickListener
            }

            parentViewmodel.putConstant(
                name = viewmodel.name.value,
                value = viewmodel.value.value
            )

            dismiss()
        }

        return binding.root
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog

        dialog.window?.apply {
            clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }

        return dialog
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismissCallback?.invoke()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    private fun setupNameTextInputLayout() {
        binding.constantNameInputEditText.doOnTextChanged { name, _, _, _ ->
            viewmodel.setName(name.toString())

            if (binding.constantNameInputLayout.isErrorEnabled) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.constantNameInputLayout.error = null
            }
        }
    }

    private fun setupValueTextInputLayout() {
        binding.constantValueInputEditText.doOnTextChanged { value, _, _, _ ->
            val int = value.toString().toIntOrNull() ?: return@doOnTextChanged
            viewmodel.setValue(int)
        }
    }

    private fun observeName() {
        viewmodel.name
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { name ->
                val fieldValue = binding.constantNameInputEditText.text.toString()
                if (name == fieldValue) return@onEach
                binding.constantNameInputEditText.setText(name)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeValue() {
        viewmodel.value
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { value ->
                val fieldValue = binding.constantValueInputEditText.text.toString().toIntOrNull()?.toUByte()
                if (value == fieldValue) return@onEach
                binding.constantValueInputEditText.setText(value.toString())
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

}