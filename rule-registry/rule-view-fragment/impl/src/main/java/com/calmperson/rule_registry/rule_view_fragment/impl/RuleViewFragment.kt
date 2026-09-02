package com.calmperson.rule_registry.rule_view_fragment.impl

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_engine.rule.api.action_op.ActionOp
import com.calmperson.cellular_engine.rule.api.node.RuleNodeType
import com.calmperson.rule_registry.rule_view.RuleViewClickEvent
import com.calmperson.rule_registry.rule_view_fragment.impl.RuleViewFragmentViewModel.Companion.MAX_NODES_LIMIT
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleViewFragmentBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.RuleView
import com.calmperson.rule_registry.rule_view_fragment.api.RuleViewFragmentLauncher
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.cell_state_color_picker.CellStateColorPickerDialog
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.constant_context.ConstantContextDialog
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.constant_context.ConstantContextDialogViewModel
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.edit_name.EditRuleNameDialogFragment
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.node_type_selector.NodeTypeSelectorDialogFragment
import com.calmperson.rule_registry.rule_view_fragment.impl.panel.RuleConstantsPanel
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.rule_node_context.RuleNodeContextDialog
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.rule_node_context.RuleNodeContextDialogViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@AndroidEntryPoint
class RuleViewFragment : Fragment() {

    private val viewmodel: RuleViewFragmentViewModel by viewModels()
    private val constantContextDialogViewModel: ConstantContextDialogViewModel by viewModels()
    private val nodeContextDialogViewModel: RuleNodeContextDialogViewModel by viewModels()

    private var _binding: RuleViewFragmentBinding? = null
    private val binding: RuleViewFragmentBinding
        get() = _binding ?: throw IllegalStateException()

    private var lastToast: Toast? = null

    private val backCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            showApplyChangesDialog()
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = RuleViewFragmentBinding.inflate(inflater, container, false)

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backCallback)

        arguments?.getString(RuleViewFragmentLauncher.Args.RULE_ID)?.let { stringUUID ->
            val ruleId = Uuid.parse(stringUUID)
            viewLifecycleOwner.lifecycleScope.launch {
                viewmodel.setRule(ruleId)
            }
        } ?: throw IllegalStateException()

        if (!isWithinNodeLimit()) {
            viewmodel.setStatus(RuleStatus.LimitReached())
        }

        binding.ruleContextPanel.setOnEditButtonClickListener {
            openEditRuleNameDialog()
        }

        binding.ruleContextPanel.setOnOpenCellStateColorTableButton {
            openCellStateColorTableDialog()
        }

        binding.ruleView.setOnClickListener { event ->
            cancelLastToast()
            when (event) {
                is RuleViewClickEvent.Modification -> event.handle()
                is RuleViewClickEvent.Expansion -> event.handle()
            }
        }

        binding.ruleSnapshotControlPanel.setOnUndoClickListener {
            cancelLastToast()
            viewmodel.undo()
        }
        binding.ruleSnapshotControlPanel.setOnRedoClickListener {
            cancelLastToast()
            viewmodel.redo()
        }

        binding.ruleConstantsPanel.setOnConstantClickListener { name, bounds ->
            val value = viewmodel.getConstatValue(name).toInt()
            openConstantContextDialog(name, value, bounds)
        }
        binding.ruleConstantsPanel.setOnRemoveIconClickListener { name ->
            viewmodel.removeConstant(name)
        }
        binding.ruleConstantsPanel.setOnAddNewConstantChipClickListener {
            viewmodel.createNewDefaultConstant()
        }

        viewmodel.canRedo
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { can ->
                val panel = binding.ruleSnapshotControlPanel
                if (can) panel.showRedoButton() else panel.hideRedoButton()

                backCallback.isEnabled = can || viewmodel.canUndo.value
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewmodel.canUndo
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { can ->
                val panel = binding.ruleSnapshotControlPanel
                if (can) panel.showUndoButton() else panel.hideUndoButton()

                backCallback.isEnabled = can || viewmodel.canRedo.value
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewmodel.rule
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { rule ->
                binding.ruleView.update(rule)
                binding.ruleConstantsPanel.update(rule?.constants)
            }.filterNotNull().onEach { rule ->
                val status = if (rule.nodeCount >= MAX_NODES_LIMIT) RuleStatus.LimitReached()
                else if (rule.isValid) RuleStatus.Valid()
                else RuleStatus.Invalid()

                viewmodel.setStatus(status)
                binding.ruleStatusPanel.setCurrNodeCount(rule.nodeCount, MAX_NODES_LIMIT)
                binding.ruleContextPanel.setRuleName(rule.name)
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewmodel.status
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { status ->
                binding.ruleStatusPanel.setState(status)
            }.launchIn(viewLifecycleOwner.lifecycleScope)


        return binding.root
    }

    override fun onDestroyView() {
        _binding = null
        lastToast = null
        super.onDestroyView()
    }

    private fun isWithinNodeLimit(): Boolean {
        val nodeCount = viewmodel.rule.value?.nodeCount ?: return true
        return nodeCount < MAX_NODES_LIMIT
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun RuleViewClickEvent.Modification.handle() {
        val nodeType = viewmodel.getNodeType(nodeId)

        when (val event = this) {

            is RuleViewClickEvent.Edit -> {
                binding.ruleView.focusOn(event.nodeId)
                val nodeBounds = binding.ruleView.getNodeScreenBounds(event.nodeId)
                openRuleNodeContextDialog(
                    nodeId = nodeId,
                    expression = viewmodel.getNodeExpression(nodeId),
                    nodeType = nodeType,
                    actionNodeOp = viewmodel.getActionNodeOp(nodeId),
                    bounds = nodeBounds
                )
            }

            is RuleViewClickEvent.Delete -> {
                viewmodel.remove(event.nodeId)
                if (nodeType is RuleNodeType.Condition) {
                    notifyUser(R.string.else_branch_was_pruned)
                }
            }

            is RuleViewClickEvent.SwapBranches -> {
                viewmodel.swapBranches(event.nodeId)
            }

        }
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun RuleViewClickEvent.Expansion.handle() {
        if (!isWithinNodeLimit()) {
            viewmodel.setStatus(RuleStatus.LimitReached())
            return
        }

        when (this) {

            is RuleViewClickEvent.AddNodeLeft -> {
                openNodeTypeSelectorDialog { nodeType -> viewmodel.insertFront(nodeId, nodeType) }
            }

            is RuleViewClickEvent.RootAddNodeRight -> {
                openNodeTypeSelectorDialog { nodeType -> viewmodel.setRoot(nodeType) }
            }

            is RuleViewClickEvent.ConditionNodeThenBranchAddNodeRight -> {
                openNodeTypeSelectorDialog { nodeType -> viewmodel.insertLeft(nodeId, nodeType) }
            }

            is RuleViewClickEvent.ConditionNodeElseBranchAddNodeRight -> {
                openNodeTypeSelectorDialog { nodeType -> viewmodel.insertRight(nodeId, nodeType) }
            }

            is RuleViewClickEvent.AddNodeRight -> {
                openNodeTypeSelectorDialog { nodeType -> viewmodel.insertLeft(nodeId, nodeType) }
            }

        }
    }

    private fun showApplyChangesDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.unsaved_changes_dialog_title)
            .setMessage(R.string.unsaved_changes_dialog_content)
            .setNeutralButton(R.string.cancel) { _, _ -> }
            .setNegativeButton(R.string.discard) { _, _ ->
                viewmodel.discardChanges()
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
            .setPositiveButton(R.string.apply) { _, _ ->
                viewmodel.applyChanges()
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
            .show()
    }

    private fun notifyUser(@StringRes id: Int) {
        val message = resources.getString(id)
        lastToast = Toast.makeText(requireContext(), message, Toast.LENGTH_LONG)
        lastToast?.show()
    }

    private fun cancelLastToast() {
        lastToast?.cancel()
        lastToast = null
    }

    private fun openEditRuleNameDialog() {
        val dialog = EditRuleNameDialogFragment()
        dialog.show(childFragmentManager, EditRuleNameDialogFragment.TAG)
    }

    private fun openCellStateColorTableDialog() {
        val dialog = CellStateColorPickerDialog()
        dialog.show(childFragmentManager, CellStateColorPickerDialog.TAG)
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun openRuleNodeContextDialog(
        nodeId: Uuid,
        nodeType: RuleNodeType,
        expression: String,
        actionNodeOp: ActionOp?,
        bounds: RuleView.NodeScreenBounds
    ) {
        binding.spotlightOverlay.visibility = View.VISIBLE
        binding.spotlightOverlay.setTarget(
            screenPoints = bounds.points,
            cornerRadius = bounds.cornerRadius
        )

        nodeContextDialogViewModel.setNodeId(nodeId)
        nodeContextDialogViewModel.setNodeType(nodeType)
        nodeContextDialogViewModel.setExpression(expression)
        nodeContextDialogViewModel.setActionNodeOp(actionNodeOp)

        val dialog = RuleNodeContextDialog()
        dialog.onDismissCallback = {
            binding.spotlightOverlay.visibility = View.GONE
        }
        dialog.show(childFragmentManager, RuleNodeContextDialog.TAG)
    }

    private fun openConstantContextDialog(
        constantName: String,
        constantValue: Int,
        chipBounds: RuleConstantsPanel.ChipScreenBounds
    ) {

        binding.spotlightOverlay.visibility = View.VISIBLE
        binding.spotlightOverlay.setTarget(
            left = chipBounds.left,
            top = chipBounds.top,
            right = chipBounds.right,
            bottom = chipBounds.bottom,
            cornerRadius = chipBounds.cornerRadius
        )

        constantContextDialogViewModel.setName(constantName)
        constantContextDialogViewModel.setValue(constantValue)

        val dialog = ConstantContextDialog()
        dialog.onDismissCallback = {
            binding.spotlightOverlay.visibility = View.GONE
        }
        dialog.show(childFragmentManager, ConstantContextDialog.TAG)
    }

    private fun openNodeTypeSelectorDialog(
        onDismissCallback: ((RuleNodeType) -> Unit)? = null
    ) {
        val dialog = NodeTypeSelectorDialogFragment()
        dialog.onDismissCallback = onDismissCallback
        dialog.show(childFragmentManager, NodeTypeSelectorDialogFragment.TAG)
    }

}