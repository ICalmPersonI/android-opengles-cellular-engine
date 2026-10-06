package com.calmperson.rule_registry.rule_view_fragment.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellular_engine.rule.api.RuleFactory
import com.calmperson.cellular_engine.rule.api.color_scheme.ColorScheme
import com.calmperson.cellular_engine.rule.api.color_scheme.ColorSchemeFactory
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompilationResult
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompiler
import com.calmperson.cellular_engine.rule.compiler.api.RuleSuggestion
import com.calmperson.cellular_engine.rule.compiler.api.RuleTokenSuggester
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@HiltViewModel
class RuleViewFragmentViewModel @Inject constructor(
    private val ruleManager: RuleRepository,
    private val ruleFactory: RuleFactory,
    private val ruleCompiler: RuleCompiler,
    private val ruleTokenSuggester: RuleTokenSuggester,
    private val colorSchemeFactory: ColorSchemeFactory
) : ViewModel() {

    private var id: Uuid = Uuid.random()
    private val _name: MutableStateFlow<String> = MutableStateFlow("")
    val name: StateFlow<String>
        get() = _name

    private val snapshotHolder = RuleSnapshotHolder(viewModelScope)

    val current: StateFlow<RuleSnapshot?>
        get() = snapshotHolder.current
    val canUndo: StateFlow<Boolean>
        get() = snapshotHolder.canUndo
    val canRedo: StateFlow<Boolean>
        get() = snapshotHolder.canRedo

    fun undo() = snapshotHolder.undo()
    fun redo() = snapshotHolder.redo()

    fun setName(name: String) {
        _name.value = name
    }

    @OptIn(ExperimentalUuidApi::class)
    suspend fun setRule(ruleId: Uuid) {
        val rule = withContext(Dispatchers.IO) { ruleManager.get(ruleId) } ?: throw IllegalStateException()

        snapshotHolder.clear()
        snapshotHolder.update(
            RuleSnapshot(
                compilationResult = ruleCompiler.compile(rule.source),
                selectionStart = 0,
                selectionEnd = 0
            )
        )

        id = ruleId
        _name.value = rule.name
    }

    fun compile(source: CharSequence?, selectionStart: Int, selectionEnd: Int) {
        source?.let { src ->
            snapshotHolder.update(
                RuleSnapshot(
                    compilationResult = ruleCompiler.compile(src),
                    selectionStart = selectionStart,
                    selectionEnd = selectionEnd
                )
            )
        }
    }

    fun syncCursorSelection(selectionStart: Int, selectionEnd: Int) {
        val current = snapshotHolder.current.value
        current?.selectionStart = selectionStart
        current?.selectionEnd = selectionEnd
    }

    fun createColorScheme(): ColorScheme? {
        val result = snapshotHolder.current.value?.compilationResult
        return when (result) {
            is RuleCompilationResult.Success -> colorSchemeFactory.of(
                struct = result.definition.struct,
                definition = result.definition.colorScheme
            )
            else -> null
        }
    }

    fun suggestTokensAt(source: CharSequence?, caretOffset: Int): RuleSuggestion? {
        return source?.let { src -> ruleTokenSuggester.suggestTokensAt(src, caretOffset) }
    }

    fun applyChanges() {
        val result = snapshotHolder.current.value?.compilationResult

        if (result != null) {
            viewModelScope.launch(Dispatchers.IO) {

                val rule = when (result) {
                    is RuleCompilationResult.Success -> ruleFactory.createCommited(
                        id = id,
                        name = _name.value,
                        source = result.source,
                        ruleDefinition = result.definition
                    )
                    is RuleCompilationResult.Failure -> ruleFactory.createDraft(
                        id = id,
                        name = _name.value,
                        source = result.source
                    )
                }

                ruleManager.put(rule)
            }
        }
        snapshotHolder.clear()
    }

    fun discardChanges() {
        snapshotHolder.clear()
    }

}

