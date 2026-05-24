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
import com.calmperson.rule.CountNeighbors
import com.calmperson.rule.IsIn
import com.calmperson.rule.Returns
import com.calmperson.rule.WithSelf
import com.calmperson.rule.Xor
import com.calmperson.rule_builder_fragment.databinding.RuleBuilderFragmentBinding
import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeViewClickEvent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.random.Random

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

        binding?.ruleTreeView?.setOnClickListener { event ->
            when (event) {

                is RuleTreeViewClickEvent.AddLeft -> {
                    viewmodel.insertFront(event.domainId.value, Returns(Random.nextInt(0, 255).toByte()))
                }

                is RuleTreeViewClickEvent.RootAddRight -> {
                    viewmodel.setRoot(Xor(Random.nextInt(0, 255).toByte()))
                }

                is RuleTreeViewClickEvent.ActionNodeAddRight -> {
                    viewmodel.insertLeft(event.domainId.value, IsIn(byteArrayOf(1, 2, 3, 4)))
                }

                is RuleTreeViewClickEvent.ConditionNodeThenBranchAddRight -> {
                    viewmodel.insertLeft(event.domainId.value, CountNeighbors())
                }

                is RuleTreeViewClickEvent.ConditionNodeElseBranchAddRight -> {
                    viewmodel.insertRight(event.domainId.value, IsIn(byteArrayOf(1, 2, 3, 4)))
                }

                is RuleTreeViewClickEvent.Delete -> {
                    viewmodel.remove(event.domainId.value)
                }

                is RuleTreeViewClickEvent.Edit -> {
                    viewmodel.replaceWith(event.domainId.value, WithSelf())
                }

            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewmodel.rule.onEach { rule ->
                    binding?.ruleTreeView?.update(rule)
                }.launchIn(this)
            }
        }

        return binding?.root
    }
}