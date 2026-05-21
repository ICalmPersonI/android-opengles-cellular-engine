package com.calmperson.rule_builder_fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.rule.And
import com.calmperson.rule.ConditionNode
import com.calmperson.rule.CountNeighbors
import com.calmperson.rule.Equals
import com.calmperson.rule.Not
import com.calmperson.rule.Or
import com.calmperson.rule.PlusSelf
import com.calmperson.rule.Returns
import com.calmperson.rule.SumNeighbors
import com.calmperson.rule.WithSelf
import com.calmperson.rule.Xor
import com.calmperson.rule.assembler.RuleAssembler
import com.calmperson.rule_builder_fragment.databinding.RuleBuilderFragmentBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RuleBuilderFragment : Fragment() {

    private val viewmodel: RuleBuilderFragmentViewModel by viewModels()

    private var binding: RuleBuilderFragmentBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = RuleBuilderFragmentBinding.inflate(inflater, container, false)

        /*
        binding?.ruleTreeView?.setOnAddNodeLeftClickListener { nodeId -> viewmodel.addBefore(nodeId, Returns(0)) }
        binding?.ruleTreeView?.setOnAddNodeRightClickListener { nodeId -> viewmodel.addAfter(nodeId, SumNeighbors()) }
        binding?.ruleTreeView?.setOnEditNodeClickListener { nodeId -> viewmodel.replaceWith(nodeId, WithSelf()) }
        binding?.ruleTreeView?.setOnDeleteNodeClickListener { nodeId -> viewmodel.remove(nodeId) }

         */

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewmodel.rule.onEach { rule ->
                    binding?.ruleTreeView?.update(rule)
                }.launchIn(this)
            }
        }

        var counter = 0
        val assembler = RuleAssembler()
        val nodes = arrayOf(And(2), Or(10), Equals(2.toByte()), Not(), And(2), Xor(2), PlusSelf())
        binding?.changeTreeButton?.setOnClickListener {
            if (counter++ % 2 == 0) {
                assembler.reset()
                for (node in nodes.slice(0..<nodes.size - 1)) {
                    assembler.add(node)
                    if (node is ConditionNode) {
                        assembler.addToElseBranch(node.id, CountNeighbors())
                    }
                }
                binding?.ruleTreeView?.update(
                    assembler.assemble("Name")
                )
            } else {
                assembler.add(nodes[nodes.size - 1])
                assembler.removeConditionNode(nodes[2].id, true)
                assembler.remove(nodes[4].id)
                binding?.ruleTreeView?.update(
                    assembler.assemble("Name")
                )
            }
        }

        return binding?.root
    }
}