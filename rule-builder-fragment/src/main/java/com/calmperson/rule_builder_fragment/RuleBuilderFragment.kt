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
import com.calmperson.rule.Returns
import com.calmperson.rule.WithSelf
import com.calmperson.rule_builder_fragment.databinding.RuleBuilderFragmentBinding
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

        binding?.ruleTreeView?.setOnAddNodeLeftClickListener { nodeId -> viewmodel.addBefore(nodeId, Returns(Random.nextInt(0, 255).toByte())) }
        binding?.ruleTreeView?.setOnAddNodeRightClickListener { nodeId -> viewmodel.addAfter(nodeId, And(Random.nextInt(0, 255).toByte())) }
        binding?.ruleTreeView?.setOnEditNodeClickListener { nodeId -> viewmodel.replaceWith(nodeId, WithSelf()) }
        binding?.ruleTreeView?.setOnDeleteNodeClickListener { nodeId -> viewmodel.remove(nodeId) }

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