package com.calmperson.rule_registry.rule_view_fragment.impl

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.view.doOnLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.slidingpanelayout.widget.SlidingPaneLayout
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompilationResult
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleViewFragmentBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view_fragment.api.RuleViewFragmentLauncher
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.edit_name.EditRuleNameDialogFragment
import com.calmperson.rule_registry.rule_view_fragment.impl.panel.color_picker.ColorPickerDialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.noties.markwon.Markwon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import java.io.InputStream
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@AndroidEntryPoint
class RuleViewFragment : Fragment() {

    private val viewmodel: RuleViewFragmentViewModel by viewModels()

    private var _binding: RuleViewFragmentBinding? = null
    private val binding: RuleViewFragmentBinding
        get() = _binding ?: throw IllegalStateException()

    private val backCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            if (binding.slidingPaneLayout.isSlideable && binding.slidingPaneLayout.isOpen) {
                binding.slidingPaneLayout.closePane()
            } else {
                showApplyChangesDialog()
            }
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
                isMenuButtonEnabled(
                    id = com.calmperson.rule_registry.rule_view_fragment.impl.R.id.delete,
                    isEnabled = viewmodel.isDeletable
                )
            }
        } ?: throw IllegalStateException()

        binding.topAppBar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.slidingPaneLayout.doOnLayout {
            isMenuButtonEnabled(
                id = com.calmperson.rule_registry.rule_view_fragment.impl.R.id.open_documentation,
                isEnabled = binding.slidingPaneLayout.isSlideable
            )
        }

        setupTopAppBar()
        setupSlidingPaneLayout()
        setupRuleEditor()
        setupSuggestionPanel()
        setupDocumentationPage()

        viewmodel.name
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { name ->
                binding.topAppBar.title = name
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewmodel.canRedo
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { can ->
                isMenuButtonEnabled(
                    id = com.calmperson.rule_registry.rule_view_fragment.impl.R.id.redo,
                    isEnabled = can
                )
                backCallback.isEnabled = can || viewmodel.canUndo.value
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewmodel.canUndo
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { can ->
                isMenuButtonEnabled(
                    id = com.calmperson.rule_registry.rule_view_fragment.impl.R.id.undo,
                    isEnabled = can
                )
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

                when (result) {
                    is RuleCompilationResult.Failure -> binding.ruleEditorPanel.showErrorLog()
                    is RuleCompilationResult.Success -> binding.ruleEditorPanel.hideErrorLog()
                }
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        return binding.root
    }

    private fun setupSlidingPaneLayout() {
        binding.slidingPaneLayout.addPanelSlideListener(object : SlidingPaneLayout.PanelSlideListener {
            override fun onPanelOpened(panel: View) {
                backCallback.isEnabled = binding.slidingPaneLayout.isSlideable
            }

            override fun onPanelClosed(panel: View) {
                backCallback.isEnabled = viewmodel.canUndo.value || viewmodel.canRedo.value
            }

            override fun onPanelSlide(panel: View, slideOffset: Float) {}
        })
    }

    private fun setupTopAppBar() {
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
                com.calmperson.rule_registry.rule_view_fragment.impl.R.id.open_documentation -> {
                    binding.slidingPaneLayout.openPane()
                    true
                }
                com.calmperson.rule_registry.rule_view_fragment.impl.R.id.delete -> {
                    openDeleteRuleDialog()
                    true
                }
                else -> false
            }
        }
    }

    private var ruleEditorJob: Job? = null

    private fun setupRuleEditor() {
        binding.ruleEditorPanel.setOnEditorSelectionChangeListener { selectionStart, selectionEnd ->
            val text = binding.ruleEditorPanel.editorText.toString()
            val suggestion = viewmodel.suggestTokensAt(
                source = text,
                caretOffset = selectionStart
            )
            binding.suggestionPanel.update(suggestion, binding.editorContainer)

            if (ruleEditorJob?.isActive == true) return@setOnEditorSelectionChangeListener
            viewmodel.syncCursorSelection(selectionStart, selectionEnd)
        }

        binding.ruleEditorPanel.doAfterEditorTextChanged { text, selectionStart, selectionEnd ->
            ruleEditorJob?.cancel()
            if (text.contentEquals(viewmodel.current.value?.compilationResult?.source)) return@doAfterEditorTextChanged

            ruleEditorJob = viewLifecycleOwner.lifecycleScope.launch(Dispatchers.Default) {
                delay(400L.milliseconds)
                viewmodel.compile(text, selectionStart, selectionEnd)
            }
        }
    }

    private fun setupSuggestionPanel() {
        binding.suggestionPanel.setOnItemClickListener { text ->
            binding.ruleEditorPanel.insertTextAtCursor(text)
        }

        binding.suggestionPanel.setOnEnterColorSuggestionClick {
            openColorPickerDialog()
        }

        childFragmentManager.setFragmentResultListener(ColorPickerDialogFragment.TAG, viewLifecycleOwner) { _, bundle ->
            val argbInt = bundle.getInt(ColorPickerDialogFragment.Args.ARGB_COLOR)
            val hexString = String.format("#%08X", argbInt)
            binding.ruleEditorPanel.insertTextAtCursor(hexString)
        }
    }

    private fun setupDocumentationPage() {
        val inputStream: InputStream = resources.openRawResource(R.raw.rule_editor_documentation)
        val markwon = Markwon.create(requireContext())
        val text = inputStream.bufferedReader().use { it.readText() }
        markwon.setMarkdown(binding.content, text)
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

    private fun openEditRuleNameDialog() {
        val dialog = EditRuleNameDialogFragment()
        dialog.show(childFragmentManager, EditRuleNameDialogFragment.TAG)
    }

    private fun openColorPickerDialog() {
        val dialog = ColorPickerDialogFragment()
        dialog.show(childFragmentManager, ColorPickerDialogFragment.TAG)
    }

    private fun openDeleteRuleDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_rule_dialog_title)
            .setMessage(R.string.delete_rule_dialog_content)
            .setNeutralButton(R.string.cancel) { _, _ -> }
            .setNegativeButton(R.string.discard) { _, _ -> }
            .setPositiveButton(R.string.apply) { _, _ ->
                viewmodel.deleteRule()
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
            .show()
    }

    override fun onDestroyView() {
        _binding = null

        ruleEditorJob?.cancel()
        ruleEditorJob = null

        super.onDestroyView()
    }

    private fun isMenuButtonEnabled(id: Int, isEnabled: Boolean) {
        val button = binding.topAppBar.menu.findItem(id)
        if (isEnabled) {
            button.isEnabled = true
            button.icon?.alpha = 255
        } else {
            button.isEnabled = false
            button.icon?.alpha = 120
        }
    }

}