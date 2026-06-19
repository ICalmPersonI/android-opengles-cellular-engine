package com.calmperson.rule_registry.rule_view_fragment.impl

import androidx.lifecycle.ViewModel
import com.calmperson.rule.Rule
import com.calmperson.rule.RuleNodeType
import com.calmperson.rule.assembler.RuleAssembler
import com.calmperson.rule.builder.RuleBuilder
import com.calmperson.rule_registry.rule_manager.api.RuleManager
import com.calmperson.rule_registry.rule_view.RuleViewClickEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Stack
import javax.inject.Inject

@HiltViewModel
class RuleViewFragmentViewModel @Inject constructor(
    private val ruleManager: RuleManager
) : ViewModel() {


    private val ruleAssembler = RuleAssembler(RuleBuilder.withSelf().build(""))

    private val _snapshots: Stack<Rule> = Stack()
    val snapshots: List<Rule>
        get() = _snapshots

    private val _rule: MutableStateFlow<Rule?> = MutableStateFlow(ruleAssembler.assemble(""))
    val rule: StateFlow<Rule?>
        get() = _rule

    private var _ruleViewClickEvent: MutableStateFlow<RuleViewClickEvent?> = MutableStateFlow(null)
    val ruleViewClickEvent: StateFlow<RuleViewClickEvent?>
        get() = _ruleViewClickEvent

    fun captureEvent(event: RuleViewClickEvent?) {
        _ruleViewClickEvent.value = event
    }

    fun setRule(ruleId: Long) {
        val rule = ruleManager.get(ruleId)
        ruleAssembler.set(rule)
        _rule.value = rule
        _snapshots.clear()
    }

    fun setRoot(type: RuleNodeType, value: List<UByte>) {
        saveSnapshot()
        ruleAssembler.setRoot(type, value)
        _rule.value = ruleAssembler.assemble("")
    }

    fun insertFront(targetId: Long, type: RuleNodeType, value: List<UByte>) {
        saveSnapshot()
        ruleAssembler.insertFront(targetId, type, value)
        _rule.value = ruleAssembler.assemble("")
    }

    fun insertLeft(targetId: Long, type: RuleNodeType, value: List<UByte>) {
        saveSnapshot()
        ruleAssembler.insertLeft(targetId, type, value)
        _rule.value = ruleAssembler.assemble("")
    }

    fun insertRight(targetId: Long, type: RuleNodeType, value: List<UByte>) {
        saveSnapshot()
        ruleAssembler.insertRight(targetId, type, value)
        _rule.value = ruleAssembler.assemble("")
    }

    fun replaceWith(targetId: Long, type: RuleNodeType, value: List<UByte>) {
        saveSnapshot()
        ruleAssembler.replace(targetId, type, value)
        _rule.value = ruleAssembler.assemble("")
    }

    fun remove(targetId: Long) {
        saveSnapshot()
        ruleAssembler.remove(targetId)
        _rule.value = ruleAssembler.assemble("")
    }

    fun restoreLastSnapshot() {
        if (_snapshots.isEmpty()) return

        val rule = _snapshots.pop()
        ruleAssembler.set(rule)
        _rule.value = ruleAssembler.assemble("")
    }

    private fun saveSnapshot() {
        val rule = ruleAssembler.assemble("")
        _snapshots.push(rule)
    }


}