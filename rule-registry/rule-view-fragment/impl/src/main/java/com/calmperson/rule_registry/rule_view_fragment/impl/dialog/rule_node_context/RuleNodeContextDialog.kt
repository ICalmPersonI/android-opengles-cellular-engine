package com.calmperson.rule_registry.rule_view_fragment.impl.dialog.rule_node_context

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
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
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.resources.R
import com.calmperson.resources.no_filter_array_adapter.NoFilterArrayAdapter
import com.calmperson.rule_registry.rule_view_fragment.impl.RuleViewFragmentViewModel
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleNodeContextDialogBinding
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.rule_node_context.RuleNodeContextDialogViewModel.Companion.ACTION_NODE_OPERATIONS
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlin.uuid.ExperimentalUuidApi

class RuleNodeContextDialog : BottomSheetDialogFragment() {

    companion object {
        val TAG = RuleNodeContextDialog::class.simpleName
    }

    var onDismissCallback: (() -> Unit)? = null

    private val viewmodel: RuleNodeContextDialogViewModel by viewModels({ requireParentFragment() })
    private val parentViewmodel: RuleViewFragmentViewModel by viewModels({ requireParentFragment() })

    private var _binding: RuleNodeContextDialogBinding? = null
    private val binding: RuleNodeContextDialogBinding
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

        binding.peekPanel.post {
            val desiredPeekHeight = binding.dragHandle.totalHeight() + binding.peekPanel.totalHeight()

            behavior.peekHeight = desiredPeekHeight

            behavior.state = BottomSheetBehavior.STATE_COLLAPSED
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = RuleNodeContextDialogBinding.inflate(inflater, container, false)

        val nodeId = viewmodel.nodeId.value ?: throw IllegalStateException()
        val type = viewmodel.nodeType.value ?: throw IllegalStateException()

        when (type) {
            RuleNodeType.Action -> {
                binding.actionNodeOperationSelectorLabel.visibility = View.VISIBLE
                binding.actionNodeOperationSelector.visibility = View.VISIBLE
                binding.expressionInputLayoutLabel.text = requireContext().getString(R.string.expression)
            }

            RuleNodeType.Condition -> {
                binding.actionNodeOperationSelectorLabel.visibility = View.GONE
                binding.actionNodeOperationSelector.visibility = View.GONE
                binding.expressionInputLayoutLabel.text = requireContext().getString(R.string.condition)
            }

            RuleNodeType.Set -> {
                binding.actionNodeOperationSelectorLabel.visibility = View.GONE
                binding.actionNodeOperationSelector.visibility = View.GONE
                binding.expressionInputLayoutLabel.text = requireContext().getString(R.string.expression)
            }

        }


        binding.confirmButton.setOnClickListener {
            parentViewmodel.replace(
                targetId = nodeId,
                nodeType = type,
                expression = viewmodel.expression.value,
                op = viewmodel.actionNodeOpItem.value?.value
            )
            dismiss()
        }

        setupExpressionTextInputLayout()
        setupActionNodeOperationSelector()

        observeExpression()
        observeActionNodeOpItem()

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

    private fun setupExpressionTextInputLayout() {
        binding.expressionTextInputEditText.doOnTextChanged { expression, _, _, _ ->
            viewmodel.setExpression(expression.toString())
        }
    }

    private fun setupActionNodeOperationSelector() {
        binding.actionNodeOperationAutoCompleteTextView.setOnItemClickListener { parent, _, position, _ ->
            val item = parent.adapter.getItem(position) as ActionNodeOperationSelectorItem
            viewmodel.setActionNodeOp(item.value)
            binding.actionNodeOperationAutoCompleteTextView.setText(item.text.asString(requireContext()))
        }

        val adapter = NoFilterArrayAdapter(
            requireContext(),
            R.layout.drop_down_menu_item,
            ACTION_NODE_OPERATIONS
        )
        binding.actionNodeOperationAutoCompleteTextView.setAdapter(adapter)
    }

    private fun observeExpression() {
        viewmodel.expression
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { expression ->
                val fieldValue = binding.expressionTextInputEditText.text.toString()
                if (expression == fieldValue) return@onEach
                binding.expressionTextInputEditText.setText(expression)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeActionNodeOpItem() {
        viewmodel.actionNodeOpItem
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .filterNotNull()
            .map { item -> item.text.asString(requireContext()) }
            .onEach { text ->
                if (binding.actionNodeOperationAutoCompleteTextView.text.toString() == text) return@onEach
                binding.actionNodeOperationAutoCompleteTextView.setText(text)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

}