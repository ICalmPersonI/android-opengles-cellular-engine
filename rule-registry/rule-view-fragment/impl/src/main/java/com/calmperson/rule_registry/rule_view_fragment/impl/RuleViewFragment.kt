package com.calmperson.rule_registry.rule_view_fragment.impl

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
import com.calmperson.rule_registry.rule_view.RuleViewClickEvent
import com.calmperson.rule_registry.rule_view_fragment.api.RuleViewFragmentLauncher.Companion.RULE_ID
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleViewFragmentBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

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

                is RuleViewClickEvent.AddLeft -> {

                }

                is RuleViewClickEvent.RootAddRight -> {

                }

                is RuleViewClickEvent.ActionNodeAddRight -> {

                }

                is RuleViewClickEvent.ConditionNodeThenBranchAddRight -> {

                }

                is RuleViewClickEvent.ConditionNodeElseBranchAddRight -> {

                }

                is RuleViewClickEvent.Delete -> {

                }

                is RuleViewClickEvent.Edit -> {

                }

            }

            viewmodel.selectNode(event.id)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.rule.collectLatest { rule ->
                    binding.ruleView.update(rule)
                }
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

        binding.nodeSelector.setOnHideBottomSheetListener { viewmodel.selectNode(null) }
        binding.nodeSelector.setOnConfirmButtonClickListener { klass -> }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.selectedNode.onEach {
                    binding.nodeSelector.hide()
                }.filterNotNull().onEach { _ ->
                    binding.nodeSelector.show()
                }.launchIn(this)
            }
        }

        return binding.root
    }


    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

}