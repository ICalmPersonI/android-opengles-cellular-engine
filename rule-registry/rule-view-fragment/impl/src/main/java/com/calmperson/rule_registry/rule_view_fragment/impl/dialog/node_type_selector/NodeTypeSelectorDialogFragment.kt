package com.calmperson.rule_registry.rule_view_fragment.impl.dialog.node_type_selector

import android.content.DialogInterface
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.DialogFragment
import com.calmperson.cellular_engine.rule.api.node.RuleNodeType
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleNodeTypeSelectorDialogBinding

class NodeTypeSelectorDialogFragment : DialogFragment() {

    companion object {
        val TAG = NodeTypeSelectorDialogFragment::class.simpleName!!
    }

    var onDismissCallback: ((RuleNodeType) -> Unit)? = null

    private var selectedType: RuleNodeType? = null

    private var _binding: RuleNodeTypeSelectorDialogBinding? = null
    private val binding: RuleNodeTypeSelectorDialogBinding
        get() = _binding ?: throw IllegalStateException()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = RuleNodeTypeSelectorDialogBinding.inflate(inflater, container, false)

        binding.setNodeButton.setOnClickListener {
            selectedType = RuleNodeType.Set
            dismiss()
        }

        binding.conditionNodeButton.setOnClickListener {
            selectedType = RuleNodeType.Condition
            dismiss()
        }

        binding.actionNodeButton.setOnClickListener {
            selectedType = RuleNodeType.Action
            dismiss()
        }

        binding
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.CENTER)
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        val type = selectedType
        if (type != null) {
            onDismissCallback?.invoke(type)
        }
        selectedType = null
        onDismissCallback = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}