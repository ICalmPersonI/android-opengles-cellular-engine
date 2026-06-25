package com.calmperson.rule_registry.rule_view_fragment.impl

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.rule_registry.rule_view.RuleViewClickEvent
import com.calmperson.rule_registry.rule_view_fragment.api.RuleViewFragmentLauncher.Companion.RULE_ID
import com.calmperson.rule_registry.rule_view_fragment.impl.RuleViewFragmentViewModel.Companion.MAX_NODES_LIMIT
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleViewFragmentBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import com.calmperson.resources.R

@AndroidEntryPoint
class RuleViewFragment : Fragment() {

    private val viewmodel: RuleViewFragmentViewModel by viewModels()

    private var _binding: RuleViewFragmentBinding? = null
    private val binding: RuleViewFragmentBinding
        get() = _binding ?: throw IllegalStateException()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = RuleViewFragmentBinding.inflate(inflater, container, false)

        arguments?.getLong(RULE_ID)?.let { id -> viewmodel.setRule(id) } ?: throw IllegalStateException()

        binding.ruleView.setOnClickListener { event ->
            when (event) {
                is RuleViewClickEvent.Delete -> {
                    if (event.isConditionNode) {
                        openDeleteConditionNodeDialog(event)
                        return@setOnClickListener
                    }
                    viewmodel.remove(event.nodeId, true)
                }
                is RuleViewClickEvent.SwapBranches -> viewmodel.swapBranches(event.nodeId)
                else -> viewmodel.captureEvent(event)
            }
        }

        binding.nodeSelector.setOnHideBottomSheetListener { viewmodel.captureEvent(null) }
        binding.nodeSelector.setOnConfirmButtonClickListener { type, value ->
            val capturedEvent = viewmodel.ruleViewClickEvent.value ?: return@setOnConfirmButtonClickListener
            if (type is RuleNodeType.Condition) {
                openInsertConditionNodeDialog(capturedEvent, type, value)
            } else {
                handleRuleViewClickEvent(capturedEvent, type, value, true)
                viewmodel.captureEvent(null)
            }
        }

        binding.undoButton.setOnClickListener {
            viewmodel.snapshotHolder.undo()
        }
        binding.redoButton.setOnClickListener {
            viewmodel.snapshotHolder.redo()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.snapshotHolder.canRedo.onEach {
                    binding.redoButton.visibility = if (it) View.VISIBLE else View.GONE
                }.launchIn(this)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.snapshotHolder.canUndo.onEach {
                    binding.undoButton.visibility = if (it) View.VISIBLE else View.GONE
                }.launchIn(this)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.ruleViewClickEvent.onEach {
                    binding.nodeSelector.hide()
                }.filterNotNull().onEach {
                    binding.nodeSelector.show()
                }.launchIn(this)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.rule.onEach { rule ->
                    binding.ruleView.update(rule)
                }.filterNotNull().onEach { rule ->
                    binding.contextPanel.setName(rule.name)
                    binding.contextPanel.setNodeMaxLimit(MAX_NODES_LIMIT)
                    binding.contextPanel.setCurrNodeCount(rule.nodeCount)
                }.launchIn(this)
            }
        }

        return binding.root
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private fun openDeleteConditionNodeDialog(event: RuleViewClickEvent) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(resources.getString(R.string.delete_condition_node_dialog_title))
            .setMessage(resources.getString(R.string.delete_condition_node_dialog_message))
            .setNeutralButton(resources.getString(R.string.cancel)) { _, _ ->  }
            .setNegativeButton(resources.getString(R.string.capitalized_then_branch)) { _, _ ->
                viewmodel.remove(event.nodeId, true)
                binding.nodeSelector.hide()
            }
            .setPositiveButton(resources.getString(R.string.capitalized_else_branch)) { _, _ ->
                viewmodel.remove(event.nodeId, false)
                binding.nodeSelector.hide()
            }
            .show()
    }

    private fun openInsertConditionNodeDialog(event: RuleViewClickEvent, type: RuleNodeType, value: List<UByte>) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(resources.getString(R.string.insert_condition_node_dialog_title))
            .setMessage(resources.getString(R.string.insert_condition_node_dialog_message))
            .setNeutralButton(resources.getString(R.string.cancel)) { _, _ -> }
            .setNegativeButton(resources.getString(R.string.capitalized_then_branch)) { _, _ ->
                handleRuleViewClickEvent(event, type, value, true)
                viewmodel.captureEvent(null)
            }
            .setPositiveButton(resources.getString(R.string.capitalized_else_branch)) { _, _ ->
                handleRuleViewClickEvent(event, type, value, false)
                viewmodel.captureEvent(null)
            }
            .show()
    }

    private fun handleRuleViewClickEvent(event: RuleViewClickEvent, type: RuleNodeType, value: List<UByte>, left: Boolean) {
        when (event) {

            is RuleViewClickEvent.AddLeft -> {
                viewmodel.insertFront(event.nodeId, type, value, left)
            }

            is RuleViewClickEvent.RootAddRight -> {
                viewmodel.setRoot(type, value, left)
            }

            is RuleViewClickEvent.ActionNodeAddRight -> {
                viewmodel.insertLeft(event.nodeId, type, value, left)
            }

            is RuleViewClickEvent.ConditionNodeThenBranchAddRight -> {
                viewmodel.insertLeft(event.nodeId, type, value, left)
            }

            is RuleViewClickEvent.ConditionNodeElseBranchAddRight -> {
                viewmodel.insertRight(event.nodeId, type, value, left)
            }

            is RuleViewClickEvent.Edit -> {
                viewmodel.replaceWith(event.nodeId, type, value, left)
            }

            else -> { }

        }
    }

}