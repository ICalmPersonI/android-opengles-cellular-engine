package com.calmperson.rule_registry.rule_registry_fragmnet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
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
import com.calmperson.rule_registry.rule_view.RuleViewClickEvent
import com.calmperson.rule_registry.rule_registry_fragmnet.databinding.RuleRegistryFragmentBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.random.Random

@AndroidEntryPoint
class RuleRegistryFragment : Fragment() {

    private val viewmodel: RuleRegistryFragmentViewModel by viewModels()

    private var binding: RuleRegistryFragmentBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = RuleRegistryFragmentBinding.inflate(inflater, container, false)

        binding?.ruleView?.setOnClickListener { event ->
            when (event) {

                is RuleViewClickEvent.AddLeft -> {
                    viewmodel.insertFront(event.id, Returns(arg = Random.nextInt(0, 255).toUByte()))
                }

                is RuleViewClickEvent.RootAddRight -> {
                    viewmodel.setRoot(Xor(arg =Random.nextInt(0, 255).toUByte()))
                }

                is RuleViewClickEvent.ActionNodeAddRight -> {
                    viewmodel.insertLeft(event.id, IsIn(args = listOf(1u, 2u, 3u, 4u)))
                }

                is RuleViewClickEvent.ConditionNodeThenBranchAddRight -> {
                    viewmodel.insertLeft(event.id, CountNeighbors())
                }

                is RuleViewClickEvent.ConditionNodeElseBranchAddRight -> {
                    viewmodel.insertRight(event.id, IsIn(args = listOf(1u, 2u, 3u, 4u)))
                }

                is RuleViewClickEvent.Delete -> {
                    viewmodel.remove(event.id)
                }

                is RuleViewClickEvent.Edit -> {
                    viewmodel.replaceWith(event.id, WithSelf())
                }

            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewmodel.rule.onEach { rule ->
                    binding?.ruleView?.update(rule)
                }.launchIn(this)
            }
        }

        val onBackPressedDispatcher = requireActivity().onBackPressedDispatcher
        val backCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    viewmodel.snapshots.isNotEmpty() -> {
                        viewmodel.restoreLastSnapshot()
                    }

                    else -> {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                        isEnabled = true
                    }
                }
            }
        }
        onBackPressedDispatcher.addCallback(this, backCallback)

        return binding?.root
    }
}