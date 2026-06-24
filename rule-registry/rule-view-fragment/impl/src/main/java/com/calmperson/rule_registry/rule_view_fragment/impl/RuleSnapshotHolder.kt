package com.calmperson.rule_registry.rule_view_fragment.impl

import com.calmperson.cellular_engine.rule.api.Rule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class RuleSnapshotHolder(viewmodelScope: CoroutineScope, private val maxHistorySize: Int = 30) {
    private val past = mutableListOf<Rule>()
    private val future = mutableListOf<Rule>()

    private val _state = MutableStateFlow<Rule?>(null)
    val state: StateFlow<Rule?> = _state.asStateFlow()

    val canUndo: StateFlow<Boolean> = _state.map { past.isNotEmpty() }
        .stateIn(viewmodelScope, SharingStarted.Eagerly, false)

    val canRedo: StateFlow<Boolean> = _state.map { future.isNotEmpty() }
        .stateIn(viewmodelScope, SharingStarted.Eagerly, false)

    fun updateState(newState: Rule) {
        _state.value?.let(past::add)
        if (past.size > maxHistorySize) {
            past.removeAt(0)
        }
        future.clear()
        _state.value = newState
    }

    fun undo() {
        if (past.isNotEmpty()) {
            val previous = past.removeAt(past.lastIndex)
            _state.value?.let(future::add)
            _state.value = previous
        }
    }

    fun redo() {
        if (future.isNotEmpty()) {
            val next = future.removeAt(future.lastIndex)
            _state.value?.let(past::add)
            _state.value = next
        }
    }

    fun clear() {
        past.clear()
        future.clear()
        _state.value = null
    }
}