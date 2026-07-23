package com.calmperson.rule_registry.rule_list_fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.rule_registry.rule_list_fragment.create_rule_dialog.CreateRuleDialogFragment
import com.calmperson.rule_registry.rule_list_fragment.databinding.RuleListFragmentBinding
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import com.calmperson.rule_registry.rule_view_fragment.api.RuleViewFragmentLauncher
import dagger.hilt.android.AndroidEntryPoint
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

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewmodel.rules
                    .onEach { list -> adapter.submitList(list) }
                    .catch { Log.e(TAG, "", it) }
                    .launchIn(this)
            }
        }

        binding.ruleList.adapter = adapter

        binding.createNewRuleFab.setOnClickListener {
            val dialog = CreateRuleDialogFragment()
            dialog.show(parentFragmentManager, TAG)
        }

        return binding.root
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }


}