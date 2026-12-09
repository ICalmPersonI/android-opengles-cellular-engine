package com.calmperson.rule_registry.rule_list_fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.rule_registry.rule_list_fragment.databinding.RuleListFragmentBinding
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import com.calmperson.rule_registry.rule_view_fragment.api.RuleViewFragmentLauncher
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi

@AndroidEntryPoint
class RuleListFragment : Fragment() {

    companion object {
        private val TAG = RuleListFragment::class.simpleName
    }

    @Inject
    lateinit var ruleViewFragmentLauncher: RuleViewFragmentLauncher

    private val viewmodel: RuleListFragmentViewModel by viewModels()

    private var _binding: RuleListFragmentBinding? = null
    private val binding: RuleListFragmentBinding
        get() = _binding ?: throw IllegalStateException()

    @OptIn(ExperimentalUuidApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = RuleListFragmentBinding.inflate(inflater, container, false)

        val adapter = RuleListRecyclerViewAdapter { ruleId ->
            ruleViewFragmentLauncher.launch(requireActivity(), ruleId)
        }

        viewmodel.rules
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { list ->
                adapter.submitList(list) {
                    binding.ruleList.scrollToPosition(0)
                }
            }
            .launchIn(viewLifecycleOwner.lifecycleScope)

        binding.ruleList.adapter = adapter

        binding.createNewRuleFab.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                createNewRule()
            }
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private suspend fun createNewRule() {
        var ruleNumber = 0
        while (true) {
            val name = resources.getString(com.calmperson.resources.R.string.new_rule, ruleNumber++)
            if (viewmodel.rules.value.none { rule -> rule.name == name }) {
                viewmodel.createNewRule(name)
                break
            }
        }
    }


}