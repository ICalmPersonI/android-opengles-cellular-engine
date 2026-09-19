package com.calmperson.rule_registry.rule_view_fragment.impl

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompilationResult
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleViewFragmentBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view_fragment.api.RuleViewFragmentLauncher
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.color_scheme_view.ColorSchemeViewDialog
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.edit_name.EditRuleNameDialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@AndroidEntryPoint
class RuleViewFragment : Fragment() {

    private val viewmodel: RuleViewFragmentViewModel by viewModels()

    private var _binding: RuleViewFragmentBinding? = null
    private val binding: RuleViewFragmentBinding
        get() = _binding ?: throw IllegalStateException()

    private var ruleEditorJob: Job? = null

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

        binding.topAppBar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                com.calmperson.rule_registry.rule_view_fragment.impl.R.id.undo -> {
                    viewmodel.undo()
                    true
                }
                com.calmperson.rule_registry.rule_view_fragment.impl.R.id.redo -> {
                    viewmodel.redo()
                    true
                }
                com.calmperson.rule_registry.rule_view_fragment.impl.R.id.edit_name -> {
                    openEditRuleNameDialog()
                    true
                }
                com.calmperson.rule_registry.rule_view_fragment.impl.R.id.open_color_scheme_view_button -> {
                    openCellStateColorTableDialog()
                    true
                }
                com.calmperson.rule_registry.rule_view_fragment.impl.R.id.info -> {
                    true
                }
                else -> false
            }
        }

        binding.ruleEditorPanel.setOnEditorSelectionChangeListener { selectionStart, selectionEnd ->
            if (ruleEditorJob?.isActive == true) return@setOnEditorSelectionChangeListener
            viewmodel.syncCursorSelection(selectionStart, selectionEnd)
        }

        binding.ruleEditorPanel.doAfterEditorTextChanged { text, selectionStart, selectionEnd ->
            ruleEditorJob?.cancel()
            if (text.contentEquals(viewmodel.current.value?.compilationResult?.source)) return@doAfterEditorTextChanged

            ruleEditorJob = viewLifecycleOwner.lifecycleScope.launch(Dispatchers.Default) {
                delay(400L)
                viewmodel.compile(text, selectionStart, selectionEnd)
            }
        }

        viewmodel.name
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { name ->
                binding.topAppBar.title = name
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewmodel.canRedo
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { can ->
                val button = binding.topAppBar.menu.findItem(com.calmperson.rule_registry.rule_view_fragment.impl.R.id.redo)
                if (can) {
                    button.isEnabled = true
                    button.icon?.alpha = 255
                } else {
                    button.isEnabled = false
                    button.icon?.alpha = 120
                }

                backCallback.isEnabled = can || viewmodel.canUndo.value
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewmodel.canUndo
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { can ->
                val button = binding.topAppBar.menu.findItem(com.calmperson.rule_registry.rule_view_fragment.impl.R.id.undo)
                if (can) {
                    button.isEnabled = true
                    button.icon?.alpha = 255
                } else {
                    button.isEnabled = false
                    button.icon?.alpha = 120
                }

                backCallback.isEnabled = can || viewmodel.canRedo.value
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewmodel.current
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .filterNotNull()
            .onEach { snapshot ->
                val result = snapshot.compilationResult
                val tokens = result.tokens
                val source = result.source
                val selectionStart = snapshot.selectionStart
                val selectionEnd = snapshot.selectionEnd
                val diagnostic = when (result) {
                    is RuleCompilationResult.Failure -> result.diagnostic
                    is RuleCompilationResult.Success -> emptyList()
                }
                binding.ruleEditorPanel.update(source, selectionStart, selectionEnd, tokens, diagnostic)

                val button = binding.topAppBar.menu.findItem(com.calmperson.rule_registry.rule_view_fragment.impl.R.id.open_color_scheme_view_button)
                when (result) {
                    is RuleCompilationResult.Failure -> {
                        button.isEnabled = false
                        button.icon?.alpha = 120
                    }
                    is RuleCompilationResult.Success -> {
                        button.isEnabled = true
                        button.icon?.alpha = 255
                    }
                }

                when (result) {
                    is RuleCompilationResult.Failure -> binding.ruleEditorPanel.showErrorLog()
                    is RuleCompilationResult.Success -> binding.ruleEditorPanel.hideErrorLog()
                }
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        return binding.root
    }

    override fun onDestroyView() {
        _binding = null

        ruleEditorJob?.cancel()
        ruleEditorJob = null

        super.onDestroyView()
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

    private fun openCellStateColorTableDialog() {
        val dialog = ColorSchemeViewDialog()
        dialog.show(childFragmentManager, ColorSchemeViewDialog.TAG)
    }

    private fun openEditRuleNameDialog() {
        val dialog = EditRuleNameDialogFragment()
        dialog.show(childFragmentManager, EditRuleNameDialogFragment.TAG)
    }

}