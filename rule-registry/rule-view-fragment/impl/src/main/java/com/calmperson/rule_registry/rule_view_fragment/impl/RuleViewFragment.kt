package com.calmperson.rule_registry.rule_view_fragment.impl

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.StringRes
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
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import com.calmperson.resources.R
import java.util.UUID

@AndroidEntryPoint
class RuleViewFragment : Fragment() {

    private val viewmodel: RuleViewFragmentViewModel by viewModels()

    private var _binding: RuleViewFragmentBinding? = null
    private val binding: RuleViewFragmentBinding
        get() = _binding ?: throw IllegalStateException()

    private var lastToast: Toast? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = RuleViewFragmentBinding.inflate(inflater, container, false)

        arguments?.getString(RULE_ID)?.let { stringUUID ->
            val uuid = UUID.fromString(stringUUID)
            viewmodel.setRule(uuid)
        } ?: throw IllegalStateException()

        binding.ruleView.setOnClickListener { event ->
            cancelLastToast()
            when (event) {
                is RuleViewClickEvent.Structural -> event.handle()
                is RuleViewClickEvent.Mutation -> {
                    if (event.isWithinNodeLimit()) {
                        viewmodel.captureEvent(event)
                    } else {
                        viewmodel.setStatus(RuleStatus.LimitReached())
                    }
                }
            }
        }

        binding.nodeSelector.setOnConfirmButtonClickListener { type, value ->
            viewmodel.ruleViewClickEvent.value?.handle(type, value)
            viewmodel.captureEvent(null)
        }
        binding.nodeSelector.setOnHideBottomSheetListener {
            viewmodel.captureEvent(null)
        }

        binding.ruleSnapshotControlPanel.setOnUndoClickListener {
            cancelLastToast()
            viewmodel.undo()
        }
        binding.ruleSnapshotControlPanel.setOnRedoClickListener {
            cancelLastToast()
            viewmodel.redo()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.canRedo.onEach {
                    val panel = binding.ruleSnapshotControlPanel
                    if (it) panel.showRedoButton() else panel.hideRedoButton()
                }.launchIn(this)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.canUndo.onEach {
                    val panel = binding.ruleSnapshotControlPanel
                    if (it) panel.showUndoButton() else panel.hideUndoButton()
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
                    val status = if (rule.nodeCount >= MAX_NODES_LIMIT) RuleStatus.LimitReached()
                    else if (rule.isValid) RuleStatus.Valid()
                    else RuleStatus.Invalid()

                    viewmodel.setStatus(status)
                    binding.ruleStatusPanel.setCurrNodeCount(rule.nodeCount, MAX_NODES_LIMIT)
                }.launchIn(this)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.status.onEach { status ->
                    binding.ruleStatusPanel.setState(status)
                }.launchIn(this)
            }
        }

        return binding.root
    }

    override fun onDestroyView() {
        _binding = null
        lastToast = null
        super.onDestroyView()
    }

    private fun RuleViewClickEvent.Mutation.isWithinNodeLimit(): Boolean {
        val nodeCount = viewmodel.rule.value?.nodeCount ?: return true
        return when (this) {
            is RuleViewClickEvent.AddLeft -> nodeCount < MAX_NODES_LIMIT
            is RuleViewClickEvent.RootAddRight -> nodeCount < MAX_NODES_LIMIT
            is RuleViewClickEvent.ActionNodeAddRight -> nodeCount < MAX_NODES_LIMIT
            is RuleViewClickEvent.ConditionNodeThenBranchAddRight -> nodeCount < MAX_NODES_LIMIT
            is RuleViewClickEvent.ConditionNodeElseBranchAddRight -> nodeCount < MAX_NODES_LIMIT
            is RuleViewClickEvent.Replace -> true
        }
    }

    private fun RuleViewClickEvent.Structural.handle() {
        when (val event = this) {

            is RuleViewClickEvent.Delete -> {
                val nodeType = viewmodel.rule.value?.getNodeType(event.nodeId) ?: throw NullPointerException()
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

    private fun RuleViewClickEvent.Mutation.handle(newNodeType: RuleNodeType, value: List<UByte>) {
        when (val event = this) {

            is RuleViewClickEvent.AddLeft -> {
                viewmodel.insertFront(event.nodeId, newNodeType, value)
            }

            is RuleViewClickEvent.RootAddRight -> {
                viewmodel.setRoot(newNodeType, value)
            }

            is RuleViewClickEvent.ActionNodeAddRight -> {
                viewmodel.insertLeft(event.nodeId, newNodeType, value)
            }

            is RuleViewClickEvent.ConditionNodeThenBranchAddRight -> {
                viewmodel.insertLeft(event.nodeId, newNodeType, value)
            }

            is RuleViewClickEvent.ConditionNodeElseBranchAddRight -> {
                viewmodel.insertRight(event.nodeId, newNodeType, value)
            }

            is RuleViewClickEvent.Replace -> {
                val oldNodeType = viewmodel.rule.value?.getNodeType(event.nodeId) ?: throw NullPointerException()
                viewmodel.replaceWith(event.nodeId, newNodeType, value)
                if (oldNodeType is RuleNodeType.Condition && newNodeType !is RuleNodeType.Condition) {
                    notifyUser(R.string.else_branch_was_pruned)
                }
            }

        }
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

}