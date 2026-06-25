package com.calmperson.rule_registry.rule_view_fragment.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleAssembler
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.rule_registry.rule_manager.api.RuleManager
import com.calmperson.rule_registry.rule_view.RuleViewClickEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class RuleViewFragmentViewModel @Inject constructor(
    private val ruleAssembler: RuleAssembler,
    private val ruleManager: RuleManager
) : ViewModel() {

    companion object {
        const val MAX_NODES_LIMIT = 100
    }

    val snapshotHolder = RuleSnapshotHolder(viewModelScope)

    val rule: StateFlow<Rule?>
        get() = snapshotHolder.state

    private var _ruleViewClickEvent: MutableStateFlow<RuleViewClickEvent?> = MutableStateFlow(null)
    val ruleViewClickEvent: StateFlow<RuleViewClickEvent?>
        get() = _ruleViewClickEvent

    init {
        snapshotHolder.state.onEach(ruleAssembler::set).launchIn(viewModelScope)
    }

    fun captureEvent(event: RuleViewClickEvent?) {
        _ruleViewClickEvent.value = event
    }

    fun setRule(ruleId: Long) {
        val rule = ruleManager.get(ruleId) ?: throw IllegalStateException()
        ruleAssembler.set(rule)
        snapshotHolder.clear()
        snapshotHolder.updateState(rule)
    }

    fun setRoot(type: RuleNodeType, value: List<UByte>, attachOldRootToLeft: Boolean) {
        ruleAssembler.setRoot(type, value, attachOldRootToLeft)
        commitChanges()
    }

    fun insertFront(targetId: Long, type: RuleNodeType, value: List<UByte>, attachExistingToLeft: Boolean) {
        ruleAssembler.insertFront(targetId, type, value, attachExistingToLeft)
        commitChanges()
    }

    fun insertLeft(targetId: Long, type: RuleNodeType, value: List<UByte>, shiftExistingToLeft: Boolean) {
        ruleAssembler.insertLeft(targetId, type, value, shiftExistingToLeft)
        commitChanges()
    }

    fun insertRight(targetId: Long, type: RuleNodeType, value: List<UByte>, shiftExistingToLeft: Boolean) {
        ruleAssembler.insertRight(targetId, type, value, shiftExistingToLeft)
        commitChanges()
    }

    fun replaceWith(targetId: Long, type: RuleNodeType, value: List<UByte>, keepLeftSubtree: Boolean) {
        ruleAssembler.replace(targetId, type, value, keepLeftSubtree)
        commitChanges()
    }

    fun remove(targetId: Long, keepLeftSubtree: Boolean) {
        ruleAssembler.remove(targetId, keepLeftSubtree)
        commitChanges()
    }

    fun swapBranches(targetId: Long) {
        ruleAssembler.swapBranches(targetId)
        commitChanges()
    }

    private fun commitChanges() {
        val rule = ruleAssembler.assemble("")
        snapshotHolder.updateState(rule)
        ruleManager.put(rule)
    }


}